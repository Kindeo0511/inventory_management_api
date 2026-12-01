package com.project1.backend.product;

import com.project1.backend.Inventory.Inventory;
import com.project1.backend.Inventory.Status;
import com.project1.backend.Product.Product;
import com.project1.backend.Product.ProductHelper.Helper;
import com.project1.backend.Product.ProductRepository;
import com.project1.backend.Product.ProductService;
import com.project1.backend.Product.ProductServiceImpl;
import com.project1.backend.Product.dto.ProductRequest;
import com.project1.backend.Product.dto.ProductResponse;
import com.project1.backend.Product.mapper.ProductMapper;
import com.project1.backend.category.Category;
import com.project1.backend.category.CategoryRepository;
import com.project1.backend.category.dto.CategoryRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    private Category category;
    private Product product;
    private ProductRequest request;
    private ProductResponse dto;
    private List<Product> productList;


    @BeforeEach
    void setUp(){

        category = Category.builder()
                .id(1L)
                .name("Clothes")
                .subName("Shirt")
                .build();

         request = ProductRequest.builder()
                 .name("T-Shirt")
                 .brand("Bench")
                 .sellingPrice(BigDecimal.valueOf(199))
                 .categoryId(1L)
                 .imageFile("test_image")
                 .build();


         product = Product.builder()
                 .id(1L)
                 .code("T-0001")
                 .name("T-Shirt")
                 .brand("Bench")
                 .sellingPrice(BigDecimal.valueOf(199))
                 .category(category)
                 .productImage("test.jpg")
                 .version(0L)
                 .build();


        dto = ProductResponse.builder()
                .id(1L)
                .code("T-0001")
                .name("T-Shirt")
                .brand("Bench")
                .categoryName("Clothes")
                .sellingPrice(BigDecimal.valueOf(199))
                .categoryId(1L)
                .build();

         productList = List.of(
                 Product.builder()
                         .id(1L)
                         .code("T-0001")
                         .name("Polo Shirt")
                         .brand("Bench")
                         .sellingPrice(BigDecimal.valueOf(499))
                         .category(category)
                         .productImage("test.jpg")
                         .version(0L)
                         .build(),

                 Product.builder()
                         .id(2L)
                         .code("T-0002")
                         .name("V-Neck")
                         .brand("Bench")
                         .sellingPrice(BigDecimal.valueOf(299))
                         .category(category)
                         .productImage("test.jpg")
                         .version(0L)
                         .build()
         );

    }

    @Test
    void getAllProduct_shouldReturnAllProduct(){

        Pageable pageable = PageRequest.of(0,10);

        ProductResponse dto1 = ProductResponse.builder()
                .id(1L)
                .name("Polo Shirt")
                .brand("Bench")
                .categoryName("Clothes")
                .sellingPrice(BigDecimal.valueOf(499))
                .categoryId(1L)
                .build();

        ProductResponse dto2 = ProductResponse.builder()
                .id(2L)
                .name("V-Neck")
                .brand("Bench")
                .categoryName("Clothes")
                .sellingPrice(BigDecimal.valueOf(299))
                .categoryId(1L)
                .build();

        Page<Product> page = new PageImpl<>(productList,pageable,2);

        when(productRepository.findAll(ArgumentMatchers.<Specification<Product>>any(),eq(pageable)))
                .thenReturn(page);
        when(productMapper.toDto(productList.getFirst())).thenReturn(dto1);
        when(productMapper.toDto(productList.getLast())).thenReturn(dto2);

        Page<ProductResponse> response = productService.getAllProducts(null,null,pageable);


        assertNotNull(response);
        assertEquals("Polo Shirt",response.getContent().getFirst().getName());
        assertEquals("Clothes",response.getContent().getFirst().getCategoryName());
        assertEquals(BigDecimal.valueOf(499),response.getContent().getFirst().getSellingPrice());

        assertEquals("V-Neck",response.getContent().getLast().getName());
        assertEquals("Clothes",response.getContent().getLast().getCategoryName());
        assertEquals(BigDecimal.valueOf(299),response.getContent().getLast().getSellingPrice());

        verify(productRepository,times(1)).findAll(ArgumentMatchers.<Specification<Product>>any(),eq(pageable));
    }

    @Test
    void createProduct_shouldSaveAndReturnProduct(){
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productMapper.toEntity(request,category)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toDto(product)).thenReturn(dto);

        ProductResponse response = productService.createProduct(request);

        assertNotNull(response);
        assertEquals(1L,response.getId());
        assertEquals("T-0001",response.getCode());
        assertEquals("T-Shirt",response.getName());
        assertEquals("Bench",response.getBrand());
        assertEquals(1L,response.getCategoryId());
        verify(productRepository,times(1)).save(product);


    }

    @Test
    void updateProduct_shouldUpdateAndReturnProduct(){

        ProductRequest productRequest = ProductRequest.builder()
                .name("Polo Shirt")
                .brand("Test")
                .sellingPrice(BigDecimal.valueOf(299))
                .categoryId(1L)
                .imageFile("polo_shirt_img")
                .version(0L)
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toDto(product)).thenReturn(dto);

        ProductResponse response = productService.updateProduct(productRequest,1L);

        assertNotNull(response);
        assertEquals("Polo Shirt", product.getName());
        assertEquals(BigDecimal.valueOf(299), product.getSellingPrice());
        assertEquals("polo_shirt_img", product.getProductImage());
        verify(productRepository).save(product);
    }

    @Test
    void deleteProductById_shouldDeleteProduct(){
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        assertTrue(product.isDeleted());
        verify(productRepository).save(product);
    }

}
