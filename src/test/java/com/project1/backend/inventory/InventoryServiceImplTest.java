package com.project1.backend.Inventory;

import com.project1.backend.Inventory.dto.InventoryResponse;
import com.project1.backend.Inventory.mapper.InventoryMapper;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InventoryServiceImplTest {

    @Mock
    private InventoryRepository inventoryRepository;
    @Mock
    private InventoryMapper inventoryMapper;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    @Test
    void getAllInventory_shouldReturnAllInventory() {
        Pageable pageable = PageRequest.of(0, 10);
        Inventory first = Inventory.builder().id(1L).stock(10).build();
        Inventory second = Inventory.builder().id(2L).stock(0).build();
        InventoryResponse firstDto = InventoryResponse.builder().build();
        InventoryResponse secondDto = InventoryResponse.builder().build();

        when(inventoryRepository.findAll(
                ArgumentMatchers.<Specification<Inventory>>any(), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(first, second), pageable, 2));
        when(inventoryMapper.toDto(first)).thenReturn(firstDto);
        when(inventoryMapper.toDto(second)).thenReturn(secondDto);

        Page<InventoryResponse> result =
                inventoryService.getAllInventory(null,null, pageable);

        assertEquals(2, result.getTotalElements());
        assertSame(firstDto, result.getContent().get(0));
        assertSame(secondDto, result.getContent().get(1));
    }
}