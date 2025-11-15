package com.ashutoshmanorkar.OrderService.service;

import com.ashutoshmanorkar.OrderService.dto.CreateOrderRequest;
import com.ashutoshmanorkar.OrderService.entity.OrderEntity;
import com.ashutoshmanorkar.OrderService.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepo;
    private final CacheManager cacheManager;

    // For fallback TTL cache (only when using in-memory cache manager)
    private final Map<Long, CacheEntry> localCache = new ConcurrentHashMap<>();
    private final long ttlMillis = 120 * 1000; // 2 minutes TTL

    public OrderServiceImpl(OrderRepository orderRepo,
                            CacheManager cacheManager) {
        this.orderRepo = orderRepo;
        this.cacheManager = cacheManager;
    }

    // -------------------------------
    // CREATE ORDER
    // -------------------------------
    @Override
    @Transactional
    public OrderEntity createOrder(CreateOrderRequest req, String username) {
        OrderEntity entity = new OrderEntity();
        entity.setUserId(username);
        entity.setProductName(req.getProductName());
        entity.setQuantity(req.getQuantity());
        entity.setCreatedAt(Instant.now());

        OrderEntity saved = orderRepo.save(entity);

        // Simulate Kafka event
        log.info("EVENT: OrderCreated {{orderId: {}}}", saved.getId());

        return saved;
    }

    // -------------------------------
    // GET ORDER BY ID (with cache)
    // -------------------------------
    @Override
    public OrderEntity getOrderById(Long id) {

        Cache springCache = cacheManager.getCache("ordersById");

        // -------------------------------
        // REDIS / SPRING CACHE MODE
        // -------------------------------
        if (!(springCache instanceof org.springframework.cache.concurrent.ConcurrentMapCache)) {

            log.info("[Cache CHECK - REDIS] Looking for order {} in Redis cache...", id);

            OrderEntity cached = springCache.get(id, OrderEntity.class);
            if (cached != null) {
                log.info("[Cache HIT - REDIS] Found order {} in Redis cache", id);
                return cached;
            }

            log.info("[Cache MISS - REDIS] Order {} not found in Redis. Fetching from DB...", id);

            OrderEntity order = orderRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            springCache.put(id, order);
            log.info("[Cache PUT - REDIS] Stored order {} in Redis cache", id);

            return order;
        }

        // -------------------------------
        // FALLBACK: IN-MEMORY TTL CACHE
        // -------------------------------
        log.info("[Cache CHECK - LOCAL] Checking local in-memory cache for order {}...", id);

        CacheEntry entry = localCache.get(id);
        if (entry != null && !entry.isExpired(ttlMillis)) {
            log.info("[Cache HIT - LOCAL] Found order {} in local cache", id);
            return entry.value;
        }

        log.info("[Cache MISS - LOCAL] Order {} not found locally or expired. Fetching from DB...", id);

        OrderEntity order = orderRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        localCache.put(id, new CacheEntry(order));
        log.info("[Cache PUT - LOCAL] Stored order {} in local cache with TTL {} ms", id, ttlMillis);

        return order;
    }

    // -------------------------------
    // GET ORDERS FOR A USER (pagination)
    // -------------------------------
    @Override
    public List<OrderEntity> getOrdersForUser(String userId, int limit, int page) {

        int offset = page * limit;

        return orderRepo.findOrdersForUser(userId, limit, offset);
    }

    // -------------------------------
    // INTERNAL CACHE ENTRY CLASS
    // -------------------------------
    private static class CacheEntry {
        private final OrderEntity value;
        private final long timestamp;

        CacheEntry(OrderEntity value) {
            this.value = value;
            this.timestamp = System.currentTimeMillis();
        }

        boolean isExpired(long ttlMs) {
            return (System.currentTimeMillis() - timestamp) > ttlMs;
        }
    }
}
