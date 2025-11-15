package com.ashutoshmanorkar.OrderService.controller;

import com.ashutoshmanorkar.OrderService.dto.CreateOrderRequest;
import com.ashutoshmanorkar.OrderService.entity.OrderEntity;
import com.ashutoshmanorkar.OrderService.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // -------------------------------------------------------
    // POST /orders → Create an order
    // -------------------------------------------------------
    @PostMapping
    public ResponseEntity<OrderEntity> createOrder(
            @RequestBody CreateOrderRequest req,
            Authentication auth
    ) {
        String username = auth.getName();
        OrderEntity created = orderService.createOrder(req, username);
        return ResponseEntity.ok(created);
    }

    // -------------------------------------------------------
    // GET /orders/{id} → fetch with caching
    // USER can fetch only their own order
    // ADMIN can fetch any order
    // -------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<OrderEntity> getOrderById(
            @PathVariable Long id,
            Authentication auth
    ) {
        boolean isAdmin = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_ADMIN"));

        String username = auth.getName();

        OrderEntity order = orderService.getOrderById(id);

        // If USER → allow only their own order
        if (!isAdmin && !order.getUserId().equals(username)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(order);
    }

    // -------------------------------------------------------
    // GET /orders?userId=&limit=&page= → paginated fetch
    // USER can fetch only their own orders
    // ADMIN can fetch any user's orders
    // -------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<OrderEntity>> getOrders(
            @RequestParam(required = false) String userId,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "0") int page,
            Authentication auth
    ) {
        boolean isAdmin = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_ADMIN"));

        String currentUser = auth.getName();

        // USER must always see only their own userId
        if (!isAdmin) {
            userId = currentUser;
        }

        List<OrderEntity> list = orderService.getOrdersForUser(userId, limit, page);
        return ResponseEntity.ok(list);
    }
}
