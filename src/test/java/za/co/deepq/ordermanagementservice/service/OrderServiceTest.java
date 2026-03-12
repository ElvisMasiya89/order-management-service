package za.co.deepq.ordermanagementservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import za.co.deepq.ordermanagementservice.dto.CreateOrderRequest;
import za.co.deepq.ordermanagementservice.dto.OrderItemRequest;
import za.co.deepq.ordermanagementservice.exception.ResourceNotFoundException;
import za.co.deepq.ordermanagementservice.model.Order;
import za.co.deepq.ordermanagementservice.model.Product;
import za.co.deepq.ordermanagementservice.repository.OrderRepository;
import za.co.deepq.ordermanagementservice.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_Success() {
        Product phone = new Product(1L, "Phone", new BigDecimal("500.00"));
        OrderItemRequest itemRequest = new OrderItemRequest(1L, 2);
        CreateOrderRequest request = new CreateOrderRequest(List.of(itemRequest));

        when(productRepository.findById(1L)).thenReturn(Optional.of(phone));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order order = orderService.createOrder(request);

        assertNotNull(order);
        assertEquals(new BigDecimal("1000.00"), order.getTotalPrice());
        assertEquals(1, order.getItems().size());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void createOrder_ProductNotFound_ThrowsException() {
        OrderItemRequest itemRequest = new OrderItemRequest(99L, 1);
        CreateOrderRequest request = new CreateOrderRequest(List.of(itemRequest));

        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.createOrder(request)
        );

        assertEquals("Product not found with id: 99", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_MultipleItems_CorrectTotalPrice() {
        Product phone = new Product(1L, "Phone", new BigDecimal("500.00"));
        Product case_ = new Product(2L, "Phone Case", new BigDecimal("25.00"));

        List<OrderItemRequest> items = List.of(
                new OrderItemRequest(1L, 2),
                new OrderItemRequest(2L, 3)
        );
        CreateOrderRequest request = new CreateOrderRequest(items);

        when(productRepository.findById(1L)).thenReturn(Optional.of(phone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(case_));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        orderService.createOrder(request);
        verify(orderRepository).save(orderCaptor.capture());

        Order savedOrder = orderCaptor.getValue();
        // (500 * 2) + (25 * 3) = 1000 + 75 = 1075
        assertEquals(new BigDecimal("1075.00"), savedOrder.getTotalPrice());
        assertEquals(2, savedOrder.getItems().size());
    }
}