package com.project1.backend.order;

import com.project1.backend.Inventory.Inventory;
import com.project1.backend.Inventory.InventoryRepository;
import com.project1.backend.Inventory.Status;
import com.project1.backend.Product.Product;
import com.project1.backend.Product.ProductVariantRepository;
import com.project1.backend.Product.entity.ProductVariant;
import com.project1.backend.exception.BadRequestException;
import com.project1.backend.exception.ResourceNotFoundException;
import com.project1.backend.order.dto.OrderItemRequest;
import com.project1.backend.order.dto.OrderRequest;
import com.project1.backend.order.dto.OrderResponse;
import com.project1.backend.order.helper.OrderHelper;
import com.project1.backend.order.mapper.OrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private InventoryRepository inventoryRepository;
    @Mock
    private ProductVariantRepository productVariantRepository;
    @Mock
    private OrderHelper orderHelper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private ProductVariant productVariant;
    private Inventory inventory;
    private OrderResponse dto;

    @BeforeEach
    void setUp() {
        Product product = Product.builder()
                .id(1L)
                .name("Polo Shirt")
                .build();

        productVariant = ProductVariant.builder()
                .id(1L)
                .product(product)
                .build();

        inventory = Inventory.builder()
                .id(1L)
                .productVariant(productVariant)
                .stock(10)
                .status(Status.AVAILABLE)
                .build();

        dto = OrderResponse.builder().build();
    }

    private OrderRequest orderOf(int qty) {
        return OrderRequest.builder()
                .orderItems(List.of(OrderItemRequest.builder()
                        .productVariantId(1L)
                        .qty(qty)
                        .amount(BigDecimal.valueOf(299))
                        .build()))
                .build();
    }

    private void stubVariantAndInventory() {
        when(productVariantRepository.findById(1L)).thenReturn(Optional.of(productVariant));
        when(inventoryRepository.findByProductVariantId(1L)).thenReturn(Optional.of(inventory));
    }

    private void stubOrderSaveAndMapping() {
        when(orderHelper.generateOrderNumber()).thenReturn("ORD-001");
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(orderMapper.toDto(any(Order.class))).thenReturn(dto);
    }

    @Test
    void addOrder_shouldCreateOrderAndReduceStock() {
        stubOrderSaveAndMapping();
        stubVariantAndInventory();

        OrderResponse response = orderService.addOrder(orderOf(2));

        assertNotNull(response);
        assertSame(dto, response);
        assertEquals(8, inventory.getStock());
        assertEquals(Status.AVAILABLE, inventory.getStatus());
        verify(inventoryRepository).save(inventory);
        verify(orderRepository).save(argThat(order ->
                "ORD-001".equals(order.getOrderNumber())));
        verify(orderItemRepository).save(argThat(item ->
                item.getTotalAmount().compareTo(BigDecimal.valueOf(598)) == 0));
    }

    @Test
    void addOrder_shouldMarkUnavailableWhenStockReachesZero() {
        stubOrderSaveAndMapping();
        stubVariantAndInventory();

        orderService.addOrder(orderOf(10));

        assertEquals(0, inventory.getStock());
        assertEquals(Status.UNAVAILABLE, inventory.getStatus());
    }

    @Test
    void addOrder_shouldThrowWhenStockIsInsufficient() {
        stubVariantAndInventory();

        assertThrows(BadRequestException.class,
                () -> orderService.addOrder(orderOf(11)));

        assertEquals(10, inventory.getStock());
        verify(inventoryRepository, never()).save(any());
        verifyNoInteractions(orderItemRepository);
    }

    @Test
    void addOrder_shouldThrowWhenProductVariantNotFound() {
        when(productVariantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.addOrder(orderOf(2)));

        verifyNoInteractions(inventoryRepository, orderItemRepository);
    }

    @Test
    void addOrder_shouldThrowWhenInventoryNotFound() {
        when(productVariantRepository.findById(1L)).thenReturn(Optional.of(productVariant));
        when(inventoryRepository.findByProductVariantId(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.addOrder(orderOf(2)));

        verifyNoInteractions(orderItemRepository);
    }

    @Test
    void getAllOrders_shouldReturnAllOrders() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Order> orders = List.of(
                Order.builder().orderNumber("ORD-001").build(),
                Order.builder().orderNumber("ORD-002").build()
        );


        when(orderRepository.findAll(
                ArgumentMatchers.<Specification<Order>>any(), eq(pageable)))
                .thenReturn(new PageImpl<>(orders, pageable, 2));
        when(orderMapper.toDto(orders.getFirst())).thenReturn(dto);
        when(orderMapper.toDto(orders.getLast())).thenReturn(dto);

        Page<OrderResponse> result = orderService.getAllOrders("Test", pageable);

        assertEquals(2, result.getTotalElements());
        assertSame(dto, result.getContent().getFirst());
        assertSame(dto, result.getContent().getLast());
    }
}