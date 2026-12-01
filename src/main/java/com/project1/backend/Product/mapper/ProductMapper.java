package com.project1.backend.Product.mapper;

import com.project1.backend.Product.Product;
import com.project1.backend.Product.ProductHelper.Helper;
import com.project1.backend.Product.dto.ProductRequest;
import com.project1.backend.Product.dto.ProductResponse;
import com.project1.backend.category.Category;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductMapper {
    private final Helper helper;

    public ProductResponse toDto(Product product){
        return ProductResponse.builder()
                .id(product.getId())
                .code(product.getCode())
                .name(product.getName())
                .brand(product.getBrand())
                .categoryId(product.getId())
                .categoryName(product.getCategory().getSubName())
                .sellingPrice(product.getSellingPrice())
                .productImage(product.getProductImage())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .createdBy(product.getCreatedBy())
                .updatedBy(product.getUpdatedBy())
                .build();
    }

    public Product toEntity(ProductRequest request, Category category){
        return Product.builder()
                .code(helper.generateProductCode(category))
                .name(request.getName())
                .brand(request.getBrand())
                .sellingPrice(request.getSellingPrice())
                .category(category)
                .productImage(request.getImageFile())
                .build();

    }
}
