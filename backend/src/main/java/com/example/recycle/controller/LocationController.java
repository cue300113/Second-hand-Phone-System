package com.example.recycle.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * 定位服务控制器
 * 使用高德地图 API 进行逆地理编码（国内可用，免费额度 30 万次/天）
 */
@RestController
@RequestMapping("/api/location")
public class LocationController {

    private static final Logger log = LoggerFactory.getLogger(LocationController.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String amapApiKey;

    public LocationController(
            @Value("${amap.api-key:}") String amapApiKey
    ) {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
        this.amapApiKey = amapApiKey;
    }

    @GetMapping("/reverse")
    public Map<String, String> reverseGeocode(
            @RequestParam double lat,
            @RequestParam double lng
    ) {
        if (amapApiKey.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "未配置高德 API Key，请参考 docs/deepseek-api-guide.md 配置"
            );
        }

        try {
            // 高德逆地理编码 API：https://lbs.amap.com/api/webservice/guide/api/georegeo
            String url = String.format(
                    "https://restapi.amap.com/v3/geocode/regeo?key=%s&location=%f,%f&extensions=base",
                    amapApiKey, lng, lat
            );
            log.info("高德逆地理编码: lat={}, lng={}", lat, lng);

            String json = restTemplate.getForObject(url, String.class);
            if (json == null) {
                throw new Exception("高德返回空响应");
            }

            JsonNode root = objectMapper.readTree(json);
            int status = root.get("status").asInt(0);
            if (status != 1) {
                String info = root.has("info") ? root.get("info").asText() : "未知错误";
                throw new Exception("高德返回错误: " + info);
            }

            JsonNode regeo = root.get("regeocode");
            if (regeo == null) {
                throw new Exception("高德返回缺少 regeocode 字段");
            }

            JsonNode addrComp = regeo.get("addressComponent");
            if (addrComp == null) {
                throw new Exception("高德返回缺少 addressComponent 字段");
            }

            // 提取省份和城市（高德返回的字段名就是 province 和 city）
            String province = addrComp.has("province") ? addrComp.get("province").asText() : "";
            String city = addrComp.has("city") ? addrComp.get("city").asText() : "";

            // 直辖市（北京/上海/天津/重庆）city 可能为空，用 province 代替
            if (city.isEmpty() && !province.isEmpty()) {
                city = province;
            }

            String display = (province + " " + city).replaceAll("\\s+", " ").trim();
            if (display.isEmpty()) {
                // 最后兜底：用 formatted_address
                display = regeo.has("formatted_address")
                        ? regeo.get("formatted_address").asText()
                        : "未知位置";
            }

            log.info("逆地理成功: {}", display);
            return Map.of(
                    "province", province,
                    "city", city,
                    "display", display
            );

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("逆地理编码失败: {}", e.getMessage());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "逆地理编码失败：" + e.getMessage()
            );
        }
    }
}