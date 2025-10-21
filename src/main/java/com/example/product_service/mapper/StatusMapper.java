package com.example.product_service.mapper;


import com.example.product_service.model.OrderStatus;

import java.util.HashMap;
import java.util.Map;

public class StatusMapper {
    private static final Map<String, OrderStatus> map = new HashMap<>();

    static {
        map.put("ARRIVED", OrderStatus.DELIVERED);
        map.put("WAITING_DISPATCH", OrderStatus.ONGOING);
        map.put("ONGOING", OrderStatus.ONGOING);
        map.put("CANCELLED", OrderStatus.CANCELED);
    }

    public static OrderStatus mapFromOrderStatus(String deliveryStatus) {
        OrderStatus status = map.get(deliveryStatus);
        if (status == null)
            throw new IllegalArgumentException("Unknown OrderStatus: " + deliveryStatus);
        return status;
    }
}
