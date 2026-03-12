package za.co.deepq.ordermanagementservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.deepq.ordermanagementservice.model.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}