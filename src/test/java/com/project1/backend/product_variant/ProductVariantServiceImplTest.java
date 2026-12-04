package com.project1.backend.product_variant;

import com.project1.backend.Inventory.Inventory;
import com.project1.backend.Inventory.Status;
import com.project1.backend.Product.*;
import com.project1.backend.Product.ProductHelper.Helper;
import com.project1.backend.Product.dto.ProductResponse;
import com.project1.backend.Product.dto.ProductVariantRequest;
import com.project1.backend.Product.dto.ProductVariantResponse;
import com.project1.backend.Product.entity.ProductVariant;
import com.project1.backend.Product.mapper.ProductVariantMapper;
import com.project1.backend.category.Category;
import com.project1.backend.category.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductVariantServiceImplTest {

    @Mock
    private ProductVariantRepository productVariantRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductVariantMapper productVariantMapper;

    @InjectMocks
    private ProductVariantServiceImpl productVariantService;

    @Mock
    private Helper helper;

    private ProductVariant productVariant;
    private Product product;
    private Category category;
    private Inventory inventory;

    private ProductVariantRequest request;
    private ProductVariantResponse dto;
    private List<ProductVariant> productVariantList = new ArrayList<>();




    @BeforeEach
    void setUp(){

        category = Category.builder()
                .id(1L)
                .name("Clothes")
                .subName("Shirt")
                .build();

        product = Product.builder()
                .id(1L)
                .code("T-0001")
                .name("Polo Shirt")
                .brand("Bench")
                .category(category)
                .sellingPrice(BigDecimal.valueOf(299))
                .productImage("test_img")
                .build();

        request = ProductVariantRequest.builder()
                .color("Black")
                .size("S")
                .productId(1L)
                .build();

        productVariant = ProductVariant.builder()
                .id(1L)
                .sku("BLK-001")
                .color("Black")
                .size("S")
                .product(product)
                .build();

        inventory = Inventory.builder()
                .id(1L)
                .productVariant(productVariant)
                .stock(0)
                .status(Status.OUT_OF_STOCK)
                .build();

        productVariant.setInventory(inventory);

        dto = ProductVariantResponse.builder()
                .id(1L)
                .sku("BLK-001")
                .productName("Polo Shirt")
                .color("Black")
                .size("S")
                .build();

        productVariantList = List.of(
                ProductVariant.builder()
                        .id(1L)
                        .sku("BLK-001")
                        .color("Black")
                        .size("S")
                        .product(product)
                        .build(),
                ProductVariant.builder()
                        .id(2L)
                        .sku("WHT-002")
                        .color("WHT")
                        .size("S")
                        .product(product)
                        .build()
        );


    }

    @Test
    void getAllProductVariant_shouldReturnAllProductVariant(){
        Pageable pageable = PageRequest.of(0,10);

        ProductVariantResponse dto_1 = ProductVariantResponse.builder()
                .id(1L)
                .sku("BLK-001")
                .productName("Polo Shirt")
                .color("Black")
                .size("S")
                .build();

        ProductVariantResponse dto_2 = ProductVariantResponse.builder()
                .id(2L)
                .sku("WHT-002")
                .productName("Polo Shirt")
                .color("White")
                .size("S")
                .build();

        Page<ProductVariant> page = new PageImpl<>(productVariantList,pageable,2);



        when(productVariantRepository.findAll(ArgumentMatchers.<Specification<ProductVariant>>any(),eq(pageable))).thenReturn(page);
        when(productVariantMapper.toDto(productVariantList.getFirst())).thenReturn(dto_1);
        when(productVariantMapper.toDto(productVariantList.getLast())).thenReturn(dto_2);

        Page<ProductVariantResponse> response = productVariantService.getAllProductVariants(null,null,pageable);

        assertNotNull(response);
        assertEquals(2,response.getTotalElements());
        assertEquals(2,response.getContent().size());

        assertEquals("BLK-001",response.getContent().getFirst().getSku());
        assertEquals("Polo Shirt",response.getContent().getFirst().getProductName());
        assertEquals("Black",response.getContent().getFirst().getColor());
        assertEquals("S",response.getContent().getFirst().getSize());

        assertEquals("WHT-002",response.getContent().getLast().getSku());
        assertEquals("Polo Shirt",response.getContent().getLast().getProductName());
        assertEquals("White",response.getContent().getLast().getColor());
        assertEquals("S",response.getContent().getLast().getSize());

        verify(productVariantRepository).findAll(ArgumentMatchers.<Specification<ProductVariant>>any(),eq(pageable));
    }

    @Test
    void createProductVariant_shouldReturnProductVariant(){
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productVariantMapper.toEntity(request)).thenReturn(productVariant);
        when(helper.generateSku(product,request)).thenReturn("BLK-001");
        when(productVariantRepository.save(productVariant)).thenReturn(productVariant);
        when(productVariantMapper.toDto(productVariant)).thenReturn(dto);

        ProductVariantResponse response = productVariantService.createProductVariant(request);

        assertNotNull(response);
        assertEquals(dto,response);
        assertEquals("BLK-001",response.getSku());
        assertEquals("Polo Shirt",response.getProductName());
        assertEquals("Black",response.getColor());
        assertEquals("S",response.getSize());

        assertNotNull(inventory);
        assertSame(productVariant,inventory.getProductVariant());
        assertEquals(0L,inventory.getStock());
        assertEquals(Status.OUT_OF_STOCK,inventory.getStatus());

        verify(productVariantRepository).save(productVariant);

    }

    @Test
    void updateProductVariant_shouldReturnProductVariant(){
        ProductVariantRequest requestDto = ProductVariantRequest.builder()
                .sku("WHT-001")
                .color("White")
                .size("M")
                .productId(1L)
                .build();

        ProductVariantResponse responseDto = ProductVariantResponse.builder()
                .id(1L)
                .sku("WHT-001")
                .productName("Polo Shirt")
                .color("White")
                .size("M")
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productVariantRepository.findById(1L)).thenReturn(Optional.of(productVariant));
        when(helper.generateSku(product,requestDto)).thenReturn("WHT-001");
        when(productVariantRepository.save(productVariant)).thenReturn(productVariant);
        when(productVariantMapper.toDto(productVariant)).thenReturn(responseDto);

        ProductVariantResponse response = productVariantService.updateProductVariant(requestDto,1L);

        assertNotNull(response);
        assertEquals(responseDto,response);
        assertEquals("WHT-001",productVariant.getSku());
        assertEquals("White",productVariant.getColor());
        assertEquals("M",productVariant.getSize());
        verify(productVariantRepository).save(productVariant);

    }


    @Test
    void deleteProductVariant_shouldDeleteProductVariant(){
        when(productVariantRepository.findById(1L)).thenReturn(Optional.of(productVariant));

        productVariantService.deleteProductVariantById(1L);

        assertTrue(productVariant.isDeleted());
        verify(productVariantRepository).save(productVariant);
    }

    @Test
    void getProductVariantById_shouldReturnProductVariant(){
        when(productVariantRepository.findById(1L)).thenReturn(Optional.of(productVariant));
        when(productVariantMapper.toDto(productVariant)).thenReturn(dto);

        ProductVariantResponse response = productVariantService.getProductVariantById(1L);

        assertNotNull(response);
        assertEquals(dto,response);

        verify(productVariantRepository).findById(1L);
    }
}
