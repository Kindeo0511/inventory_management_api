package com.project1.backend.category;

import com.project1.backend.category.dto.CategoryRequest;
import com.project1.backend.category.dto.CategoryResponse;
import com.project1.backend.category.mapper.CategoryMapper;
import com.project1.backend.exception.DuplicateResourceException;
import com.project1.backend.exception.ResourceNotFoundException;
import com.project1.backend.supplier.dto.SupplierResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category category;
    private CategoryRequest request;
    private CategoryResponse dto;

    private List<Category> categoryList = new ArrayList<>();

    @BeforeEach
    void setUp(){
        request = CategoryRequest.builder()
                .name("Clothes")
                .subName("Shirt")
                .version(0L)
                .build();

        category = Category.builder()
                .id(1L)
                .name("Clothes")
                .subName("Shirt")
                .isDeleted(false)
                .version(0L)
                .build();

        dto  = CategoryResponse.builder()
                .id(1L)
                .name("Clothes")
                .subName("Shirt")
                .isDeleted(false)
                .build();

        categoryList = List.of(
                Category.builder()
                        .id(1L)
                        .name("Shoes")
                        .subName("Sneaker")
                        .isDeleted(false)
                        .version(0L)
                        .build(),
                Category.builder()
                        .id(2L)
                        .name("Accessories")
                        .subName("Watch")
                        .isDeleted(false)
                        .version(0L)
                        .build()
        );
    }

    @Test
    void createCategory_shouldSaveAndReturnCategory(){

        when(categoryMapper.toEntity(request)).thenReturn(category);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toDto(category)).thenReturn(dto);

        CategoryResponse response = categoryService.createCategory(request);

        assertNotNull(response);
        assertEquals(1L,response.getId());
        assertEquals("Clothes",response.getName());
        assertFalse(response.isDeleted());
        verify(categoryRepository,times(1)).existsByName("Shirt");
        verify(categoryRepository,times(1)).save(category);

    }

    @Test
    void createCategory_shouldThrowExceptionWhenCategoryAlreadyExists(){

        CategoryRequest requestDto = CategoryRequest.builder()
                .subName("Shirt")
                .build();

        when(categoryRepository.existsByName("Shirt")).thenReturn(true);


        assertThrows(
                DuplicateResourceException.class, () ->
                        categoryService.createCategory(requestDto)
        );


        verify(categoryRepository,never()).save(any());
    }

    @Test
    void updateCategory_shouldUpdateAndReturnCategory(){


        CategoryRequest requestDto = CategoryRequest.builder()
                .name("Clothes")
                .subName("Pants")
                .version(0L)
                .build();

        CategoryResponse responseDto = CategoryResponse.builder()
                .id(1L)
                .name("Clothes")
                .subName("Pants")
                .isDeleted(false)
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toDto(category)).thenReturn(responseDto);

        CategoryResponse response = categoryService.updateCategory(requestDto,1L);


        assertNotNull(response);
        assertEquals(responseDto,response);
        assertEquals("Clothes",category.getName());
        assertEquals("Pants",category.getSubName());
        verify(categoryRepository,times(1)).save(category);
    }

    @Test
    void updateCategory_shouldThrowExceptionWhenCategoryNotFound(){

        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());


        assertThrows(
                ResourceNotFoundException.class, () ->
                        categoryService.getCategory(999L)
        );

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void updateCategory_shouldThrowExceptionWhenCategoryAndIdAlreadyExists(){

        CategoryRequest request = CategoryRequest.builder()
                .name("Clothes")
                .subName("Shirt")
                .version(0L)
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsBySubNameAndIdNot("Shirt",1L)).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class, () ->
                        categoryService.updateCategory(request,1L)
        );


        verify(categoryRepository, never()).save(any());
    }

    @Test
    void getAllCategories_shouldReturnAllCategories(){


        Pageable pageable = PageRequest.of(0, 10);


        CategoryResponse dto_1 = CategoryResponse.builder()
                .id(1L)
                .name("Shoes")
                .subName("Sneaker")
                .build();


        CategoryResponse dto_2 = CategoryResponse.builder()
                .id(2L)
                .name("Accessories")
                .subName("Watch")
                .build();

        Page<Category> page = new PageImpl<>(categoryList,pageable,2);

        when(categoryRepository.findAll(ArgumentMatchers.<Specification<Category>>any(),eq(pageable)))
                .thenReturn(page);
        when(categoryMapper.toDto(categoryList.get(0))).thenReturn(dto_1);
        when(categoryMapper.toDto(categoryList.get(1))).thenReturn(dto_2);


        Page<CategoryResponse> response = categoryService.getAllCategories(null,pageable);


        assertEquals(2,response.getTotalElements());
        assertEquals(2,response.getContent().size());
        assertEquals("Sneaker",response.getContent().getFirst().getSubName());
        assertEquals("Watch",response.getContent().getLast().getSubName());
        verify(categoryRepository).findAll(ArgumentMatchers.<Specification<Category>>any(),eq(pageable));
    }

    @Test
    void getCategoryById_shouldReturnCategoryIfExists(){


        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));
        when(categoryMapper.toDto(category))
                .thenReturn(dto);

        CategoryResponse response = categoryService.getCategory(1L);

        assertEquals(1L,response.getId());
        assertEquals("Clothes",response.getName());
        assertEquals("Shirt",response.getSubName());
        verify(categoryRepository,times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenCategoryNotFound(){


        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,() ->
                        categoryService.getCategory(999L)
        );
    }
    @Test
    void deleteCategoryById_shouldDeleteCategory(){

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        categoryService.deleteCategory(1L);

        assertTrue(category.isDeleted());
        verify(categoryRepository,times(1)).save(category);


    }

    @Test
    void deleteCategoryById_shouldThrowExceptionWhenCategoryNotFound(){

        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class, () ->
                        categoryService.deleteCategory(999L)
        );

        verify(categoryRepository, never()).deleteById(any());
    }


}
