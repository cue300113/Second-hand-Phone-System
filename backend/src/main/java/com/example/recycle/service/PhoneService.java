package com.example.recycle.service;

import com.example.recycle.model.Phone;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PhoneService {
    private final Map<Long, Phone> phoneMap = new ConcurrentHashMap<>();

    public PhoneService() {
        add(new Phone(1L, "Apple", "iPhone 13", 2021, "128GB", "Blue", 2600, "A15, dual camera"));
        add(new Phone(2L, "Huawei", "Mate 40 Pro", 2020, "256GB", "Black", 2200, "Kirin 9000"));
        add(new Phone(3L, "Xiaomi", "Xiaomi 13", 2022, "256GB", "White", 2400, "Leica camera"));
        add(new Phone(4L, "OPPO", "Find X5", 2022, "256GB", "Purple", 2000, "Snapdragon 8 Gen 1"));
    }

    private void add(Phone phone) {
        phoneMap.put(phone.id(), phone);
    }

    public List<Phone> listPhones() {
        return phoneMap.values().stream().sorted((a, b) -> Long.compare(a.id(), b.id())).toList();
    }

    public Optional<Phone> getById(Long phoneId) {
        return Optional.ofNullable(phoneMap.get(phoneId));
    }
}
