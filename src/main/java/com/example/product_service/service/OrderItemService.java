package com.example.product_service.service;

import com.example.product_service.exception.ObjectNotFoundException;
import com.example.product_service.model.Order;
import com.example.product_service.model.OrderItem;
import com.example.product_service.model.Product;
import com.example.product_service.repository.OrderItemRepository;
import com.example.product_service.repository.OrderRepository;
import com.example.product_service.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class OrderItemService {
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderItem saveOrderItem(OrderItem orderItem) {
        checkIfIsValid(orderItem);

        return orderItemRepository.save(orderItem);
    }

    @Transactional
    public void deleteOrderItemById(Long id){
        getOrderItemById(id);
        orderItemRepository.deleteById(id);
    }

    public OrderItem getOrderItemById(Long id) {
        return orderItemRepository.findById(id).orElseThrow(() -> new ObjectNotFoundException("OrderItem with id %s was not found".format(id.toString())));
    }

    public List<OrderItem> getOrderItemsByProduct(Product product) {
        return orderItemRepository.findByProduct(product);
    }

    public List<OrderItem> getOrderItemByOrder(Long id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new ObjectNotFoundException("Order with id %s was not found".format(id.toString())));
        return orderItemRepository.findByOrder(order);
    }

    private void checkIfIsValid(OrderItem orderItem){
        Long orderId=orderItem.getOrder().getId();
        Long productId=orderItem.getProduct().getId();

        orderRepository.findById(orderId).orElseThrow(
                ()-> new ObjectNotFoundException("Order with id %s was not found".format(orderId.toString()))
        );
        productRepository.findById(productId).orElseThrow(
                ()-> new ObjectNotFoundException("Product with id %s was not found".format(productId.toString()))
        );
    }
}
