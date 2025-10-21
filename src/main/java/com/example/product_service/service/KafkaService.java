package com.example.product_service.service;

import com.example.product_service.mapper.StatusMapper;
import com.example.product_service.model.Order;
import com.example.product_service.model.OrderStatus;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.TopicPartition;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;

@Service
@AllArgsConstructor
public class KafkaService {
    private final KafkaTemplate<String, Order> kafkaTemplateOrder;

    //@KafkaListener(topicPartitions = @TopicPartition(topic = "napoleao-order-processed", partitions = { "0" }), containerFactory = "orderKafkaListenerContainerFactory")
    @SuppressWarnings("null")
    public void sendMessageOrderPaid(Order order) {
        String key=order.getId().toString();
        System.out.println("Sending Order: " + order.getId());


        kafkaTemplateOrder.send("order-paid", key, order).whenComplete((result, ex) -> {
            if (ex != null) {
                System.err.println("Failed to send order paid: " + ex.getMessage());
            } else {
                System.out.println("Order paid sent successfully: " + order.getId());
            }
        });
    }

    @SuppressWarnings("null")
    public void sendMessageOrderCreated(Order order) {
        String key=order.getId().toString();
        System.out.println("Sending Order: " + order.getId());

        kafkaTemplateOrder.send("order-created", key, order).whenComplete((result, ex) -> {
            if (ex != null) {
                System.err.println("Failed to send order created: " + ex.getMessage());
            } else {
                System.out.println("Order created sent successfully: " + order.getId());
            }
        });
    }
}
