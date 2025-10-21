package com.example.product_service.service;
import com.example.product_service.exception.ObjectCannotBeDeleted;
import com.example.product_service.exception.ObjectNotFoundException;
import com.example.product_service.model.Order;
import com.example.product_service.model.OrderStatus;
import com.example.product_service.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

    @Service
    @AllArgsConstructor
    public class OrderService {
        private final OrderRepository orderRepository;
        private final KafkaService kafkaService;

        @Transactional
        public Order save(Order order){
            if(order.getCreatedAt() == null){
                order.setCreatedAt(LocalDateTime.now());
            }
            Order savedOrder=orderRepository.save(order);
            kafkaService.sendMessageOrderCreated(savedOrder);
            return savedOrder;
        }

        @Transactional
        public void delete(Long id){
            Order order=getById(id);
            if(order.getOrderStatus().equals(OrderStatus.PAID) ||
                    order.getOrderStatus().equals(OrderStatus.DELIVERED) ||
                    order.getOrderStatus().equals(OrderStatus.CANCELED) ){
                throw new ObjectCannotBeDeleted(
                        "You cannot delete a order with the status: %s".format(order.getOrderStatus().name()));
            }
            orderRepository.deleteById(id);
        }

        @Transactional
        public Order update(Order order, Long id) {
            Order existingOrder=getById(id);

            if((existingOrder.getOrderStatus().equals(OrderStatus.DELIVERED) ||
                    existingOrder.getOrderStatus().equals(OrderStatus.CANCELED) )){
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "You cannot update this order. Order Status: %s".format(existingOrder.getOrderStatus().name()));
            }

            if (order.getOrderStatus() != null) {
                existingOrder.setOrderStatus(order.getOrderStatus());
                if(existingOrder.getOrderStatus().equals(OrderStatus.PAID)){
                    kafkaService.sendMessageOrderPaid(existingOrder);
                }
            }

            if(order.getId()!=null){
                existingOrder.setUserId(order.getUserId());
            }

            return orderRepository.save(existingOrder);
        }

        public Order getById(Long id){
            return orderRepository.findById(id).orElseThrow(
                    ()-> new ObjectNotFoundException("Order with id $s was not found".format(id.toString())));
        }

        public List<Order> getAll(){
            return orderRepository.findAll();
        }

        public List<Order> getByUserId(Long id){
            return orderRepository.findByUserId(id);
        }

        public List<Order> getByDate(LocalDateTime date){
            return orderRepository.findByCreatedAt(date);
        }

        public List<Order> getByBeforeDate(LocalDateTime date){
            return orderRepository.findByCreatedAtBefore(date);
        }

        public List<Order> getByAfterDate(LocalDateTime date){
            return orderRepository.findByCreatedAtAfter(date);
        }

        public List<Order> getByStatus(OrderStatus orderStatus){
            return orderRepository.findByOrderStatus(orderStatus);
        }

    }
