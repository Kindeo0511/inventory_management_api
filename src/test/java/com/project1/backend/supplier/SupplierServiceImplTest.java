package com.project1.backend.supplier;
import com.project1.backend.exception.DuplicateResourceException;
import com.project1.backend.exception.ResourceNotFoundException;
import com.project1.backend.supplier.dto.SupplierRequest;
import com.project1.backend.supplier.dto.SupplierResponse;
import com.project1.backend.supplier.mapper.SupplierMapper;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class SupplierServiceImplTest {

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private SupplierMapper supplierMapper;

    @InjectMocks
    private SupplierServiceImpl supplierService;

    private Supplier supplier;
    private SupplierRequest request;
    private SupplierResponse dto;

    private List<Supplier> supplierList = new ArrayList<>();

    @BeforeEach
    void setUp(){
        request = SupplierRequest.builder()
                .name("test_supplier")
                .address("taguig")
                .contactNumber("09412384612")
                .build();

        supplier = Supplier.builder()
                .id(1L)
                .name("test_supplier")
                .address("taguig")
                .contactNumber("09412384612")
                .isDeleted(false)
                .version(0L)
                .build();

        dto = SupplierResponse.builder()
                .id(1L)
                .name("test_supplier")
                .address("taguig")
                .contactNumber("09412384612")
                .isDeleted(false)
                .build();


        supplierList = List.of(
                Supplier.builder()
                        .name("test_one")
                        .address("makati")
                        .contactNumber("09312412321")
                        .build(),

                Supplier.builder()
                        .name("test_two")
                        .address("Pasig")
                        .contactNumber("09312412322")
                        .build(),
                supplier
        );

    }

    @Test
    void createSupplier_shouldSaveAndReturnSupplier(){

        when(supplierMapper.toEntity(request)).thenReturn(supplier);
        when(supplierRepository.save(supplier)).thenReturn(supplier);
        when(supplierMapper.toDto(supplier)).thenReturn(dto);

        SupplierResponse response = supplierService.createSupplier(request);

        assertNotNull(response);
        assertEquals(1L,response.getId());
        assertEquals("test_supplier",response.getName());
        assertFalse(response.isDeleted());
        verify(supplierRepository,times(1)).existsByName("test_supplier");
        verify(supplierRepository,times(1)).save(supplier);

    }

    @Test
    void createSupplier_shouldThrowExceptionWhenSupplierAlreadyExists(){
        SupplierRequest requestDto = SupplierRequest.builder()
                .name("test_supplier")
                .address("taguig")
                .contactNumber("09412384612")
                .build();
        when(supplierRepository.existsByName("test_supplier")).thenReturn(true);


        assertThrows(
                DuplicateResourceException.class, () ->
                        supplierService.createSupplier(requestDto)
        );


        verify(supplierRepository,never()).save(any());
    }

    @Test
    void updateSupplier_shouldUpdateAndReturnSupplier(){


        SupplierRequest requestDto = SupplierRequest.builder()
                .name("Kindeo")
                .address("Q.C")
                .contactNumber("12345678910")
                .version(0L)
                .build();


        SupplierResponse updatedDto = SupplierResponse.builder()
                .id(1L)
                .name("Kindeo")
                .address("Q.C")
                .contactNumber("12345678910")
                .isDeleted(false)
                .build();

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(supplierRepository.save(supplier)).thenReturn(supplier);
        when(supplierMapper.toDto(supplier)).thenReturn(updatedDto);

        SupplierResponse response = supplierService.updateSupplier(requestDto,1L);

        assertNotNull(response);
        assertEquals(1L,response.getId());
        assertEquals("Kindeo",response.getName());
        verify(supplierRepository,times(1)).save(supplier);

    }

    @Test
    void updateSupplier_shouldThrowExceptionWhenSupplierAndIdAlreadyExists(){


        SupplierRequest requestDto = SupplierRequest.builder()
                .name("test_supplier")
                .version(0L)
                .build();

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(supplierRepository.existsByNameAndIdNot("test_supplier",1L)).thenReturn(true);


        assertThrows(
                DuplicateResourceException.class, () ->
                        supplierService.updateSupplier(requestDto,1L)
        );


        verify(supplierRepository, never()).save(any());
    }

    @Test
    void updateSupplier_shouldThrowExceptionWhenSupplierAlreadyExists(){
        when(supplierRepository.findById(999L)).thenReturn(Optional.empty());


        assertThrows(
                ResourceNotFoundException.class, () ->
                        supplierService.getSupplier(999L)
        );

        verify(supplierRepository, never()).save(any());
    }

    @Test
    void deleteSupplier_shouldDeleteSupplier(){

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));

        supplierService.deleteSupplier(1L);

        assertTrue(supplier.isDeleted());
        verify(supplierRepository,times(1)).save(supplier);

    }
    @Test
    void deleteSupplierById_shouldThrowExceptionWhenSupplierNotFound(){

        when(supplierRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class, () ->
                        supplierService.deleteSupplier(1L)
        );

        verify(supplierRepository, never()).deleteById(any());
    }


    @Test
    void getSupplierById_shouldReturnSupplierIfExists(){

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(supplierMapper.toDto(supplier)).thenReturn(dto);

        SupplierResponse responseDto = supplierService.getSupplier(1L);

        assertNotNull(responseDto);
        assertEquals(1L,responseDto.getId());
        assertEquals("test_supplier",responseDto.getName());
        verify(supplierRepository,times(1)).findById(1L);
    }
    @Test
    void shouldThrowExceptionWhenSupplierNotFound(){


        when(supplierRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,() ->
                        supplierService.getSupplier(999L)
        );
    }

    @Test
    void getAllSupplier_shouldReturnAllSupplier() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Supplier> page = new PageImpl<>(supplierList, pageable, supplierList.size());

        SupplierResponse first = SupplierResponse.builder()
                .id(1L)
                .name("test_one")
                .build();
        SupplierResponse second = SupplierResponse.builder()
                .id(2L)
                .name("test_two")
                .build();

        SupplierResponse three = SupplierResponse.builder()
                .id(3L)
                .name("test_three")
                .build();

        when(supplierRepository.findAll(ArgumentMatchers.<Specification<Supplier>>any(), eq(pageable)))
                .thenReturn(page);
        when(supplierMapper.toDto(supplierList.get(0))).thenReturn(first);
        when(supplierMapper.toDto(supplierList.get(1))).thenReturn(second);
        when(supplierMapper.toDto(supplierList.get(2))).thenReturn(three);

        Page<SupplierResponse> result = supplierService.getAllSuppliers(null, pageable);

        assertEquals(3, result.getTotalElements());
        assertEquals(3, result.getContent().size());
        assertEquals("test_one", result.getContent().get(0).getName());
        assertEquals("test_two", result.getContent().get(1).getName());
        assertEquals("test_three", result.getContent().get(2).getName());
        verify(supplierRepository).findAll(ArgumentMatchers.<Specification<Supplier>>any(), eq(pageable));
    }

}
