package com.fnf.repository.order;

import com.fnf.entity.order.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OderItemRepository extends JpaRepository<OrderItem, UUID> {
}
