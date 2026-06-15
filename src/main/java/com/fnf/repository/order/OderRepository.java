package com.fnf.repository.order;

import com.fnf.entity.order.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OderRepository extends JpaRepository<Order, UUID> {
}
