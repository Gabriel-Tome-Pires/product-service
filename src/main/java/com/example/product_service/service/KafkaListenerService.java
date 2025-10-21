package com.example.product_service.service;

import com.example.product_service.mapper.StatusMapper;
import com.example.product_service.model.Order;
import com.example.product_service.model.OrderStatus;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.TopicPartition;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@AllArgsConstructor
public class KafkaListenerService {
    private final OrderService orderService;

    @KafkaListener(topics = "update-delivery", groupId = "order-processed")
    private void consumeUpdateDeliveryStatus(String deliveryJson) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> deliveryMap = mapper.readValue(deliveryJson, Map.class);
            Number orderIdNumber=(Number)deliveryMap.get("orderId");
            Long orderId=orderIdNumber.longValue();

            String status=(String)deliveryMap.get("status");

            Order order=orderService.getById(orderId);
            OrderStatus orderStatus= StatusMapper.mapFromOrderStatus(status);
            order.setOrderStatus(orderStatus);

            Order updated=orderService.update(order, orderId);
            System.out.println("Order updated successfully: " + updated.getId()+" status: "+updated.getOrderStatus());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
