package com.ashutoshmanorkar.OrderService.service;

import com.ashutoshmanorkar.OrderService.dto.CreateOrderRequest;
import com.ashutoshmanorkar.OrderService.entity.OrderEntity;

import java.util.List;

public interface OrderService {
    OrderEntity createOrder(CreateOrderRequest req, String username);
    OrderEntity getOrderById(Long id);
    List<OrderEntity> getOrdersForUser(String userId, int limit, int page);
}
