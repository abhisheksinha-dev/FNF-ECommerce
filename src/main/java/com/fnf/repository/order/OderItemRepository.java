package com.fnf.repository.order;

import com.fnf.entity.order.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OderItemRepository extends JpaRepository<OrderItem, UUID> {
}
