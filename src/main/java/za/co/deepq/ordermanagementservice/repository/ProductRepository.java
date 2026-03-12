package za.co.deepq.ordermanagementservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.deepq.ordermanagementservice.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}