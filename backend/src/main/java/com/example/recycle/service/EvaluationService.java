package com.example.recycle.service;

import com.example.recycle.model.EvaluationRequest;
import com.example.recycle.model.EvaluationResult;
import com.example.recycle.model.Phone;
import org.springframework.stereotype.Service;

@Service
public class EvaluationService {

    public EvaluationResult evaluate(Phone phone, EvaluationRequest request) {
        int price = phone.basePrice();

        price = switch (request.appearance().toLowerCase()) {
            case "excellent" -> (int) (price * 1.0);
            case "good" -> (int) (price * 0.9);
            case "fair" -> (int) (price * 0.75);
            default -> (int) (price * 0.6);
        };

        price = (int) (price * (request.batteryHealth() / 100.0));

        if (request.screenDamaged()) {
            price -= 300;
        }
        if (!request.canBoot()) {
            price -= 500;
        }

        int estimated = Math.max(price, 100);
        return new EvaluationResult(phone.id(), estimated, "价格由成色、电池健康度和功能完整性综合计算");
    }
}
