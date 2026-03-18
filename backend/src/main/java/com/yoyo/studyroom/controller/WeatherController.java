package com.yoyo.studyroom.controller;

import com.yoyo.studyroom.util.Result;
import com.yoyo.studyroom.util.WeatherUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherUtil weatherUtil;

    /**
     * 获取实时天气
     */
    @GetMapping
    public Result<Map<String, Object>> getWeather(@RequestParam Double longitude,
                                                   @RequestParam Double latitude) {
        return Result.success(weatherUtil.getCurrentWeather(longitude, latitude));
    }
}
