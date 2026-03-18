package com.yoyo.studyroom.util;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 天气工具类 - 支持和风天气API / 内置模拟天气
 */
@Slf4j
@Component
public class WeatherUtil {

    @Value("${weather.api-key}")
    private String apiKey;

    @Value("${weather.base-url}")
    private String baseUrl;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private static final String WEATHER_CACHE_KEY = "weather:";

    /**
     * 获取实时天气（自动判断：有API Key用真实API，否则用模拟数据）
     */
    public Map<String, Object> getCurrentWeather(Double longitude, Double latitude) {
        String location = longitude + "," + latitude;
        String cacheKey = WEATHER_CACHE_KEY + location;

        // 1. 先从Redis缓存获取
        try {
            String cached = stringRedisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                log.debug("从缓存获取天气: {}", cacheKey);
                return JSONUtil.toBean(cached, Map.class);
            }
        } catch (Exception e) {
            log.warn("Redis缓存读取失败: {}", e.getMessage());
        }

        // 2. 判断是否配置了真实API Key
        if (apiKey != null && !apiKey.isBlank() && !apiKey.startsWith("YOUR_")) {
            Map<String, Object> realWeather = fetchRealWeather(location);
            if (realWeather != null) {
                cacheWeather(cacheKey, realWeather);
                return realWeather;
            }
        }

        // 3. 使用模拟天气数据
        log.info("使用模拟天气数据（未配置和风天气API Key）");
        Map<String, Object> simulated = generateSimulatedWeather();
        cacheWeather(cacheKey, simulated);
        return simulated;
    }

    /**
     * 调用和风天气真实API
     */
    private Map<String, Object> fetchRealWeather(String location) {
        try {
            String url = baseUrl + "/weather/now?location=" + location + "&key=" + apiKey;
            String response = HttpUtil.get(url, 5000);
            JSONObject json = JSONUtil.parseObj(response);

            if ("200".equals(json.getStr("code"))) {
                JSONObject now = json.getJSONObject("now");
                Map<String, Object> weather = new HashMap<>();
                weather.put("text", now.getStr("text"));
                weather.put("temp", now.getStr("temp"));
                weather.put("feelsLike", now.getStr("feelsLike"));
                weather.put("icon", now.getStr("icon"));
                weather.put("windDir", now.getStr("windDir"));
                weather.put("windScale", now.getStr("windScale"));
                weather.put("humidity", now.getStr("humidity"));
                weather.put("source", "和风天气");
                return weather;
            }
            log.warn("和风天气API返回异常: code={}", json.getStr("code"));
        } catch (Exception e) {
            log.error("调用和风天气API失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 生成模拟天气数据（基于时间和随机因子，每次运行有变化）
     */
    private Map<String, Object> generateSimulatedWeather() {
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();
        int month = now.getMonthValue();
        Random random = new Random(now.getDayOfYear()); // 同一天返回相同天气

        // 根据月份模拟基础温度
        int baseTemp;
        if (month >= 6 && month <= 8) baseTemp = 28 + random.nextInt(8);       // 夏天 28-35
        else if (month >= 12 || month <= 2) baseTemp = 2 + random.nextInt(10);  // 冬天 2-11
        else if (month >= 3 && month <= 5) baseTemp = 15 + random.nextInt(10);  // 春天 15-24
        else baseTemp = 16 + random.nextInt(10);                                 // 秋天 16-25

        // 夜间降温
        if (hour < 6 || hour > 20) baseTemp -= 3 + random.nextInt(3);

        // 模拟天气状况（带概率）
        String[] weatherTypes;
        int weatherRoll = random.nextInt(100);
        if (month >= 6 && month <= 8) {
            // 夏天：多雷阵雨
            if (weatherRoll < 35) weatherTypes = new String[]{"晴", "100"};
            else if (weatherRoll < 55) weatherTypes = new String[]{"多云", "101"};
            else if (weatherRoll < 75) weatherTypes = new String[]{"阵雨", "305"};
            else if (weatherRoll < 90) weatherTypes = new String[]{"雷阵雨", "302"};
            else weatherTypes = new String[]{"大雨", "310"};
        } else if (month >= 12 || month <= 2) {
            // 冬天：多阴天
            if (weatherRoll < 25) weatherTypes = new String[]{"晴", "100"};
            else if (weatherRoll < 50) weatherTypes = new String[]{"多云", "101"};
            else if (weatherRoll < 70) weatherTypes = new String[]{"阴", "104"};
            else if (weatherRoll < 85) weatherTypes = new String[]{"小雨", "305"};
            else if (weatherRoll < 95) weatherTypes = new String[]{"雾", "501"};
            else weatherTypes = new String[]{"小雪", "400"};
        } else {
            // 春秋
            if (weatherRoll < 40) weatherTypes = new String[]{"晴", "100"};
            else if (weatherRoll < 65) weatherTypes = new String[]{"多云", "101"};
            else if (weatherRoll < 80) weatherTypes = new String[]{"阴", "104"};
            else if (weatherRoll < 95) weatherTypes = new String[]{"小雨", "305"};
            else weatherTypes = new String[]{"中雨", "306"};
        }

        String text = weatherTypes[0];
        String icon = weatherTypes[1];

        // 体感温度
        int feelsLike = baseTemp;
        if (text.contains("雨") || text.contains("雪")) feelsLike -= 2 + random.nextInt(3);
        if (text.contains("晴") && month >= 6 && month <= 8) feelsLike += 2 + random.nextInt(3);

        // 湿度
        int humidity;
        if (text.contains("雨") || text.contains("雪")) humidity = 75 + random.nextInt(20);
        else if (text.contains("雾")) humidity = 85 + random.nextInt(15);
        else if (text.contains("晴")) humidity = 30 + random.nextInt(25);
        else humidity = 45 + random.nextInt(30);

        // 风向和风力
        String[] windDirs = {"北风", "东北风", "东风", "东南风", "南风", "西南风", "西风", "西北风"};
        String windDir = windDirs[random.nextInt(windDirs.length)];
        int windScale = text.contains("暴") ? 5 + random.nextInt(3) : 1 + random.nextInt(4);

        Map<String, Object> weather = new HashMap<>();
        weather.put("text", text);
        weather.put("temp", String.valueOf(baseTemp));
        weather.put("feelsLike", String.valueOf(feelsLike));
        weather.put("icon", icon);
        weather.put("windDir", windDir);
        weather.put("windScale", String.valueOf(windScale));
        weather.put("humidity", String.valueOf(humidity));
        weather.put("source", "模拟数据");

        return weather;
    }

    /**
     * 缓存天气数据到Redis
     */
    private void cacheWeather(String cacheKey, Map<String, Object> weather) {
        try {
            stringRedisTemplate.opsForValue().set(cacheKey, JSONUtil.toJsonStr(weather), 30, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis缓存写入失败: {}", e.getMessage());
        }
    }

    /**
     * 判断是否为恶劣天气（影响出行）
     */
    public boolean isBadWeather(Map<String, Object> weather) {
        String text = (String) weather.get("text");
        if (text == null) return false;
        return text.contains("雨") || text.contains("雪") || text.contains("暴") || text.contains("雾");
    }

    /**
     * 获取天气对推荐的影响说明
     */
    public String getWeatherAdvice(Map<String, Object> weather) {
        String text = (String) weather.get("text");
        if (text == null) return "天气数据暂无";

        if (text.contains("暴雨") || text.contains("大雨") || text.contains("暴雪"))
            return "恶劣天气，强烈建议选择最近的室内自习室";
        if (text.contains("雷阵雨") || text.contains("中雨"))
            return "降雨天气，建议优先选择近距离自习室";
        if (text.contains("小雨") || text.contains("阵雨"))
            return "有小雨，建议携带雨具，优先选择较近的自习室";
        if (text.contains("雪"))
            return "降雪天气，路面湿滑，建议选择近处自习室";
        if (text.contains("雾"))
            return "雾天能见度低，建议选择熟悉路线的近处自习室";

        String temp = (String) weather.get("temp");
        if (temp != null) {
            int t = Integer.parseInt(temp);
            if (t >= 35) return "高温天气，建议选择有空调的自习室";
            if (t <= 5) return "低温天气，建议选择有暖气/空调的室内自习室";
        }

        if (text.contains("晴")) return "天气晴好，各自习室均适合前往";
        if (text.contains("多云")) return "多云天气，适合外出自习";
        return "天气状况一般，各自习室均可选择";
    }
}
