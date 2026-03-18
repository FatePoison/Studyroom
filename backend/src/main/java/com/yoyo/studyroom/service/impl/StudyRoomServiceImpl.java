package com.yoyo.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoyo.studyroom.dto.*;
import com.yoyo.studyroom.entity.RoomSchedule;
import com.yoyo.studyroom.entity.StudyRoom;
import com.yoyo.studyroom.entity.UserPreference;
import com.yoyo.studyroom.exception.BusinessException;
import com.yoyo.studyroom.mapper.CheckInMapper;
import com.yoyo.studyroom.mapper.RoomScheduleMapper;
import com.yoyo.studyroom.mapper.StudyRoomMapper;
import com.yoyo.studyroom.mapper.UserPreferenceMapper;
import com.yoyo.studyroom.service.StudyRoomService;
import com.yoyo.studyroom.util.DistanceUtil;
import com.yoyo.studyroom.util.WeatherUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudyRoomServiceImpl implements StudyRoomService {

    private final StudyRoomMapper studyRoomMapper;
    private final RoomScheduleMapper roomScheduleMapper;
    private final UserPreferenceMapper userPreferenceMapper;
    private final CheckInMapper checkInMapper;
    private final WeatherUtil weatherUtil;
    private final StringRedisTemplate stringRedisTemplate;

    // 推荐算法权重（晴天默认）
    private static final double W_DISTANCE = 0.30;   // 距离
    private static final double W_FACILITY = 0.25;   // 设施匹配
    private static final double W_OCCUPANCY = 0.25;  // 空闲率
    private static final double W_POPULARITY = 0.20;  // 人气热度

    // 每天总节次
    private static final int TOTAL_SECTIONS = 12;

    @Override
    public List<StudyRoom> getAllRooms() {
        LambdaQueryWrapper<StudyRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyRoom::getStatus, 1)
               .orderByAsc(StudyRoom::getBuilding)
               .orderByAsc(StudyRoom::getRoomName);
        return studyRoomMapper.selectList(wrapper);
    }

    @Override
    public StudyRoom getRoomDetail(Long roomId) {
        StudyRoom room = studyRoomMapper.selectById(roomId);
        if (room == null) {
            throw new BusinessException("自习室不存在");
        }
        return room;
    }

    @Override
    public List<StudyRoom> getAvailableRooms(RoomQueryDTO queryDTO) {
        return studyRoomMapper.selectAvailableRooms(
                queryDTO.getDayOfWeek(),
                queryDTO.getSection(),
                queryDTO.getWeek(),
                queryDTO.getCampus()
        );
    }

    @Override
    public RecommendResultVO recommendRooms(Long userId, RecommendRequest request) {
        RecommendResultVO result = new RecommendResultVO();

        // 1. 获取用户偏好
        LambdaQueryWrapper<UserPreference> prefWrapper = new LambdaQueryWrapper<>();
        prefWrapper.eq(UserPreference::getUserId, userId);
        UserPreference preference = userPreferenceMapper.selectOne(prefWrapper);
        if (preference == null) {
            preference = new UserPreference();
            preference.setPreferQuiet(true);
            preference.setPreferAc(false);
            preference.setPreferPower(true);
            preference.setMaxDistance(1000);
        }

        // 2. 获取当前时段空闲教室
        List<StudyRoom> availableRooms = studyRoomMapper.selectAvailableRooms(
                request.getDayOfWeek(), request.getSection(), request.getWeek(), null);

        if (availableRooms.isEmpty()) {
            result.setRooms(Collections.emptyList());
            return result;
        }

        // 3. 获取天气信息（核心改进：始终获取天气）
        Map<String, Object> weather;
        if (request.getLongitude() != null && request.getLatitude() != null) {
            weather = weatherUtil.getCurrentWeather(request.getLongitude(), request.getLatitude());
        } else {
            // 即使没有定位，也使用默认坐标获取天气（使用学校坐标）
            weather = weatherUtil.getCurrentWeather(120.343, 30.310);
        }
        boolean badWeather = weatherUtil.isBadWeather(weather);
        String weatherAdvice = weatherUtil.getWeatherAdvice(weather);

        // 设置天气信息到结果
        result.setWeather(weather);
        result.setWeatherAdvice(weatherAdvice);
        result.setBadWeather(badWeather);

        // 4. 解析天气参数
        List<RoomRecommendVO> recommendations = new ArrayList<>();
        String weatherText = (String) weather.getOrDefault("text", "晴");
        String tempStr = (String) weather.getOrDefault("temp", "20");
        int temp = 20;
        try { temp = Integer.parseInt(tempStr); } catch (Exception ignored) {}

        // 5. 根据天气动态调整权重
        //    核心思路：恶劣天气/高温 → 距离权重大幅提高，其他降低
        double wDist = W_DISTANCE;
        double wFacility = W_FACILITY;
        double wOccupancy = W_OCCUPANCY;
        double wPopularity = W_POPULARITY;

        if (weatherText.contains("暴雨") || weatherText.contains("大雨") || weatherText.contains("暴雪")) {
            wDist = 0.55; wFacility = 0.15; wOccupancy = 0.15; wPopularity = 0.15;
        } else if (weatherText.contains("雷阵雨") || weatherText.contains("中雨") || weatherText.contains("雪")) {
            wDist = 0.45; wFacility = 0.20; wOccupancy = 0.20; wPopularity = 0.15;
        } else if (weatherText.contains("小雨") || weatherText.contains("阵雨") || weatherText.contains("雾")) {
            wDist = 0.40; wFacility = 0.20; wOccupancy = 0.20; wPopularity = 0.20;
        } else if (temp >= 35) {
            // 高温天气：距离和设施（空调）都重要
            wDist = 0.35; wFacility = 0.30; wOccupancy = 0.20; wPopularity = 0.15;
        } else if (temp <= 0) {
            wDist = 0.35; wFacility = 0.30; wOccupancy = 0.20; wPopularity = 0.15;
        }

        // 用户坐标（没有定位时使用校区中心）
        double userLat = request.getLatitude() != null ? request.getLatitude() : 30.310;
        double userLng = request.getLongitude() != null ? request.getLongitude() : 120.343;
        boolean hasLocation = request.getLatitude() != null;

        // 6. 获取各教室历史签到热度
        List<Map<String, Object>> usageStats = checkInMapper.selectRoomUsageStats();
        Map<Long, Integer> roomCheckinCounts = new HashMap<>();
        int maxCheckins = 0;
        for (Map<String, Object> stat : usageStats) {
            Long rid = ((Number) stat.get("room_id")).longValue();
            int cnt = ((Number) stat.get("total_checkins")).intValue();
            roomCheckinCounts.put(rid, cnt);
            if (cnt > maxCheckins) maxCheckins = cnt;
        }
        // 如果所有教室都没有签到数据，设置最小值为1，避免除零
        if (maxCheckins == 0) maxCheckins = 1;

        // 7. 计算每个教室的推荐评分
        for (StudyRoom room : availableRooms) {
            RoomRecommendVO vo = new RoomRecommendVO();
            BeanUtils.copyProperties(room, vo);
            vo.setRoomId(room.getId());

            // --- 距离分 ---
            double distance = 0;
            double distanceScore;
            if (room.getLatitude() != null && room.getLongitude() != null) {
                distance = DistanceUtil.calculateDistance(userLat, userLng, room.getLatitude(), room.getLongitude());
                vo.setDistance(Math.round(distance * 10.0) / 10.0);
                // 距离越近分越高，超过最大距离则为0
                distanceScore = Math.max(0, 100 - (distance / preference.getMaxDistance()) * 100);
            } else {
                distanceScore = 50.0; // 无坐标的教室给中等分
            }

            // 恶劣天气额外加成：近距离教室额外加分
            if (badWeather && distance > 0) {
                if (distance < 200) distanceScore = Math.min(100, distanceScore + 20);
                else if (distance < 400) distanceScore = Math.min(100, distanceScore + 10);
                else if (distance > 800) distanceScore = Math.max(0, distanceScore - 15);
            }

            // --- 设施匹配分 ---
            double facilityScore = calculateFacilityScore(room, preference);
            // 高温天气：有空调额外加分，无空调扣分
            if (temp >= 33) {
                if (Boolean.TRUE.equals(room.getHasAc())) facilityScore = Math.min(100, facilityScore + 20);
                else facilityScore = Math.max(0, facilityScore - 20);
            }
            // 低温天气：有空调加分
            if (temp <= 5 && Boolean.TRUE.equals(room.getHasAc())) {
                facilityScore = Math.min(100, facilityScore + 15);
            }

            // --- 空闲率分 ---
            double occupancyScore = calculateOccupancyScore(room.getId(), request.getDayOfWeek(), request.getWeek());

            // --- 人气热度分 ---
            // 使用平滑处理：避免0次签到的教室得0分，给一个基础分
            // 公式：(checkins + 1) / (maxCheckins + 1) * 100
            // 这样0次签到的教室也能得到基础分，有签到的教室分数更高
            int checkins = roomCheckinCounts.getOrDefault(room.getId(), 0);
            double popularityScore = (double) (checkins + 1) / (maxCheckins + 1) * 100;
            // 限制在合理范围：最低30分（给新教室基础分），最高100分
            popularityScore = Math.max(30.0, Math.min(100.0, popularityScore));

            // --- 天气影响说明 ---
            String weatherEffect = getWeatherEffectForRoom(weatherText, temp, distance, room);
            vo.setWeatherEffect(weatherEffect);

            // --- 综合评分 ---
            double totalScore = wDist * distanceScore + wFacility * facilityScore
                    + wOccupancy * occupancyScore + wPopularity * popularityScore;

            vo.setScore(Math.round(totalScore * 10.0) / 10.0);
            vo.setTimeScore(Math.round(popularityScore * 10.0) / 10.0);  // 复用字段：改为人气分
            vo.setDistanceScore(Math.round(distanceScore * 10.0) / 10.0);
            vo.setWeatherScore(0.0); // 天气不再单独评分，而是影响距离和设施的权重
            vo.setFacilityScore(Math.round(facilityScore * 10.0) / 10.0);
            vo.setOccupancyScore(Math.round(occupancyScore * 10.0) / 10.0);
            vo.setScoreDetail(String.format("距离:%.0f(×%.0f%%) 设施:%.0f(×%.0f%%) 空闲:%.0f(×%.0f%%) 人气:%.0f(×%.0f%%)",
                    distanceScore, wDist*100, facilityScore, wFacility*100,
                    occupancyScore, wOccupancy*100, popularityScore, wPopularity*100));
            vo.setOccupancyRate(Math.round((1 - occupancyScore / 100.0) * 1000.0) / 1000.0);

            recommendations.add(vo);
        }

        // 5. 按偏好筛选，分为「符合偏好」和「其他」两组
        final int maxDist = preference.getMaxDistance();
        final UserPreference pref = preference;

        List<RoomRecommendVO> matched = new ArrayList<>();
        List<RoomRecommendVO> others = new ArrayList<>();

        for (RoomRecommendVO vo : recommendations) {
            boolean fits = true;

            // 距离筛选：超过最大步行距离的不符合
            if (vo.getDistance() != null && vo.getDistance() > maxDist) {
                fits = false;
            }

            // 设施筛选：用户要求的设施必须有
            if (Boolean.TRUE.equals(pref.getPreferQuiet()) && !Boolean.TRUE.equals(vo.getHasQuietZone())) {
                fits = false;
            }
            if (Boolean.TRUE.equals(pref.getPreferAc()) && !Boolean.TRUE.equals(vo.getHasAc())) {
                fits = false;
            }
            if (Boolean.TRUE.equals(pref.getPreferPower()) && !Boolean.TRUE.equals(vo.getHasPower())) {
                fits = false;
            }

            if (fits) {
                matched.add(vo);
            } else {
                others.add(vo);
            }
        }

        // 各组内按评分排序
        matched.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        others.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        result.setRooms(matched);
        result.setOtherRooms(others);

        // 生成偏好摘要
        List<String> prefItems = new ArrayList<>();
        prefItems.add("步行≤" + maxDist + "m");
        if (Boolean.TRUE.equals(pref.getPreferQuiet())) prefItems.add("安静区");
        if (Boolean.TRUE.equals(pref.getPreferAc())) prefItems.add("空调");
        if (Boolean.TRUE.equals(pref.getPreferPower())) prefItems.add("插座");
        result.setPreferenceSummary(String.join(" · ", prefItems));

        return result;
    }

    /**
     * 根据天气计算教室的天气适配分
     */
    private double calculateWeatherScore(String weatherText, int temp, double distance, StudyRoom room) {
        double score = 80.0;

        // 恶劣天气：距离权重大幅增加
        if (weatherText.contains("暴雨") || weatherText.contains("大雨") || weatherText.contains("暴雪")) {
            score = distance < 200 ? 100 : (distance < 400 ? 75 : (distance < 800 ? 45 : 20));
        } else if (weatherText.contains("雷阵雨") || weatherText.contains("中雨")) {
            score = distance < 300 ? 100 : (distance < 600 ? 70 : (distance < 1000 ? 45 : 25));
        } else if (weatherText.contains("小雨") || weatherText.contains("阵雨")) {
            score = distance < 400 ? 95 : (distance < 800 ? 70 : 50);
        } else if (weatherText.contains("雪")) {
            score = distance < 300 ? 100 : (distance < 600 ? 65 : 35);
        } else if (weatherText.contains("雾")) {
            score = distance < 500 ? 90 : (distance < 1000 ? 60 : 35);
        } else if (weatherText.contains("晴")) {
            score = 90.0; // 晴天各教室都适合
        }

        // 高温天气：有空调的加分
        if (temp >= 33 && Boolean.TRUE.equals(room.getHasAc())) {
            score = Math.min(100, score + 15);
        } else if (temp >= 33 && !Boolean.TRUE.equals(room.getHasAc())) {
            score = Math.max(0, score - 15);
        }

        // 低温天气：有空调的加分
        if (temp <= 5 && Boolean.TRUE.equals(room.getHasAc())) {
            score = Math.min(100, score + 10);
        }

        return score;
    }

    /**
     * 获取天气对某个教室的具体影响说明
     */
    private String getWeatherEffectForRoom(String weatherText, int temp, double distance, StudyRoom room) {
        List<String> effects = new ArrayList<>();

        if (weatherText.contains("雨") || weatherText.contains("雪") || weatherText.contains("雾")) {
            if (distance < 300) effects.add("距离近，受天气影响小");
            else if (distance < 800) effects.add("距离适中，注意天气");
            else effects.add("距离较远，恶劣天气不建议");
        }

        if (temp >= 33) {
            if (Boolean.TRUE.equals(room.getHasAc())) effects.add("高温天气，有空调加分");
            else effects.add("高温天气，无空调扣分");
        }

        if (temp <= 5) {
            if (Boolean.TRUE.equals(room.getHasAc())) effects.add("低温天气，有空调加分");
            else effects.add("低温天气，注意保暖");
        }

        if (effects.isEmpty()) effects.add("天气适宜");
        return String.join("；", effects);
    }

    @Override
    public List<RoomSchedule> getRoomSchedule(Long roomId, Integer dayOfWeek) {
        return roomScheduleMapper.selectByRoomAndDay(roomId, dayOfWeek);
    }

    @Override
    public List<Map<String, Object>> getRoomUsageStats() {
        return checkInMapper.selectRoomUsageStats();
    }

    /**
     * 计算设施匹配分
     */
    private double calculateFacilityScore(StudyRoom room, UserPreference preference) {
        int totalPrefs = 0;
        int matchedPrefs = 0;

        if (Boolean.TRUE.equals(preference.getPreferQuiet())) {
            totalPrefs++;
            if (Boolean.TRUE.equals(room.getHasQuietZone())) matchedPrefs++;
        }
        if (Boolean.TRUE.equals(preference.getPreferAc())) {
            totalPrefs++;
            if (Boolean.TRUE.equals(room.getHasAc())) matchedPrefs++;
        }
        if (Boolean.TRUE.equals(preference.getPreferPower())) {
            totalPrefs++;
            if (Boolean.TRUE.equals(room.getHasPower())) matchedPrefs++;
        }

        if (totalPrefs == 0) return 80.0;
        return (double) matchedPrefs / totalPrefs * 100;
    }

    /**
     * 计算空闲率分
     */
    private double calculateOccupancyScore(Long roomId, Integer dayOfWeek, Integer week) {
        Integer occupiedSections = roomScheduleMapper.countOccupiedSections(roomId, dayOfWeek, week);
        if (occupiedSections == null) occupiedSections = 0;
        double occupancyRate = (double) occupiedSections / TOTAL_SECTIONS;
        return (1 - occupancyRate) * 100;
    }
}
