package za.co.deepq.ordermanagementservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.deepq.ordermanagementservice.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}