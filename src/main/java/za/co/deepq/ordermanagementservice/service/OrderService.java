package za.co.deepq.ordermanagementservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.deepq.ordermanagementservice.dto.CreateOrderRequest;
import za.co.deepq.ordermanagementservice.dto.OrderItemRequest;
import za.co.deepq.ordermanagementservice.exception.ResourceNotFoundException;
import za.co.deepq.ordermanagementservice.model.Order;
import za.co.deepq.ordermanagementservice.model.OrderItem;
import za.co.deepq.ordermanagementservice.model.Product;
import za.co.deepq.ordermanagementservice.repository.OrderRepository;
import za.co.deepq.ordermanagementservice.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        log.info("Creating order with {} items", request.items().size());

        Order order = new Order();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.items()) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id: " + itemRequest.productId()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.quantity());
            orderItem.setUnitPrice(product.getPrice());

            order.getItems().add(orderItem);

            totalPrice = totalPrice.add(
                    product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity()))
            );
        }

        order.setTotalPrice(totalPrice);
        Order saved = orderRepository.save(order);
        log.info("Order created with id: {}, total: {}", saved.getId(), saved.getTotalPrice());
        return saved;
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        log.info("Fetching order with id: {}", id);
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        log.info("Fetching all orders");
        return orderRepository.findAll();
    }
}