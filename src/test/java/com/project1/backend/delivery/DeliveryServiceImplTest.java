package com.project1.backend.delivery;

import com.project1.backend.Delivery.Delivery;
import com.project1.backend.Delivery.DeliveryItem;
import com.project1.backend.Delivery.DeliveryItemRepository;
import com.project1.backend.Delivery.DeliveryRepository;
import com.project1.backend.Delivery.DeliveryServiceImpl;
import com.project1.backend.Delivery.dto.DeliveryItemRequest;
import com.project1.backend.Delivery.dto.DeliveryRequest;
import com.project1.backend.Delivery.dto.DeliveryResponse;
import com.project1.backend.Delivery.mapper.DeliveryMapper;
import com.project1.backend.Inventory.Inventory;
import com.project1.backend.Inventory.InventoryRepository;
import com.project1.backend.Inventory.Status;
import com.project1.backend.Product.ProductVariantRepository;
import com.project1.backend.Product.entity.ProductVariant;
import com.project1.backend.exception.ResourceNotFoundException;
import com.project1.backend.supplier.Supplier;
import com.project1.backend.supplier.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeliveryServiceImplTest {

    @Mock
    private DeliveryRepository deliveryRepository;
    @Mock
    private DeliveryItemRepository deliveryItemRepository;
    @Mock
    private SupplierRepository supplierRepository;
    @Mock
    private ProductVariantRepository productVariantRepository;
    @Mock
    private InventoryRepository inventoryRepository;
    @Mock
    private DeliveryMapper deliveryMapper;

    @InjectMocks
    private DeliveryServiceImpl deliveryService;

    private Supplier supplier;
    private DeliveryRequest deliveryRequest;
    private DeliveryResponse dto;
    private List<ProductVariant> variants;

    @BeforeEach
    void setUp() {
        supplier = Supplier.builder()
                .id(1L)
                .name("test_supplier")
                .build();

        variants = List.of(variant(1L), variant(2L), variant(3L));

        deliveryRequest = DeliveryRequest.builder()
                .supplierId(1L)
                .items(List.of(item(1L, 10), item(2L, 20), item(3L, 30)))
                .build();

        dto = DeliveryResponse.builder().build();
    }

    private ProductVariant variant(Long id) {
        ProductVariant variant = ProductVariant.builder()
                .id(id)
                .build();

        variant.setInventory(Inventory.builder()
                .id(id)
                .productVariant(variant)
                .stock(0)
                .status(Status.OUT_OF_STOCK)
                .build());

        return variant;
    }

    private DeliveryItemRequest item(Long variantId, int qty) {
        return DeliveryItemRequest.builder()
                .productVariantId(variantId)
                .price(BigDecimal.valueOf(199))
                .qty(qty)
                .build();
    }

    @Test
    void createDelivery_shouldCreateNewDelivery() {
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(deliveryRepository.save(any(Delivery.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        for (ProductVariant variant : variants) {
            when(productVariantRepository.findById(variant.getId()))
                    .thenReturn(Optional.of(variant));
            when(inventoryRepository.findByProductVariantId(variant.getId()))
                    .thenReturn(Optional.of(variant.getInventory()));
        }

        when(deliveryMapper.toDto(any(Delivery.class))).thenReturn(dto);

        DeliveryResponse response = deliveryService.createDelivery(deliveryRequest);

        assertSame(dto, response);

        // inventory
        assertEquals(10, variants.get(0).getInventory().getStock());
        assertEquals(20, variants.get(1).getInventory().getStock());
        assertEquals(30, variants.get(2).getInventory().getStock());

        for (ProductVariant variant : variants) {
            assertEquals(Status.AVAILABLE, variant.getInventory().getStatus());
            verify(inventoryRepository).save(variant.getInventory());
        }


        verify(deliveryItemRepository, times(3)).save(any(DeliveryItem.class));

    }
    @Test
    void getAllDelivery_shouldReturnAllDeliveries() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 12, 1);
        Pageable pageable = PageRequest.of(0, 10);

        Delivery first = Delivery.builder().id(1L).supplier(supplier).build();
        Delivery second = Delivery.builder().id(2L).supplier(supplier).build();
        DeliveryResponse firstDto = DeliveryResponse.builder().build();
        DeliveryResponse secondDto = DeliveryResponse.builder().build();

        when(deliveryRepository.findAll(
                ArgumentMatchers.<Specification<Delivery>>any(), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(first, second), pageable, 2));
        when(deliveryMapper.toDto(first)).thenReturn(firstDto);
        when(deliveryMapper.toDto(second)).thenReturn(secondDto);

        Page<DeliveryResponse> result = deliveryService.getAllDelivery(from, to, pageable);

        assertEquals(2, result.getTotalElements());
        assertSame(firstDto, result.getContent().get(0));
        assertSame(secondDto, result.getContent().get(1));
    }

    @Test
    void getDelivery_shouldReturnDeliveryIfExists() {
        Delivery delivery = Delivery.builder().id(1L).supplier(supplier).build();

        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));
        when(deliveryMapper.toDto(delivery)).thenReturn(dto);

        DeliveryResponse response = deliveryService.getDelivery(1L);

        assertSame(dto, response);
    }

    @Test
    void getDelivery_shouldThrowWhenNotFound() {
        when(deliveryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,() ->
                        deliveryService.getDelivery(999L)
        );

        verifyNoInteractions(deliveryMapper);
    }
}