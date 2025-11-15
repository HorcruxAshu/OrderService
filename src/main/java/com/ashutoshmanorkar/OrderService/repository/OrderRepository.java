package com.ashutoshmanorkar.OrderService.repository;

import com.ashutoshmanorkar.OrderService.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    // Requirement: Custom JPA Query
    @Query(value = "SELECT o FROM OrderEntity o WHERE o.userId = :userId ORDER BY o.createdAt DESC")
    List<OrderEntity> findByUserIdOrderByCreatedAtDesc(@Param("userId") String userId);

    // Requirement: Custom JPQL for pagination
    @Query(value = """
            SELECT o FROM OrderEntity o
            WHERE o.userId = :userId
            ORDER BY o.createdAt DESC
            """)
    List<OrderEntity> findOrdersForUser(
            @Param("userId") String userId,
            @Param("limit") int limit,
            @Param("offset") int offset
    );
}
