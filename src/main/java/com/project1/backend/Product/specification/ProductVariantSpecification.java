package com.project1.backend.Product.specification;

import com.project1.backend.Product.Product;
import com.project1.backend.Product.entity.ProductVariant;
import org.springframework.data.jpa.domain.Specification;

public class ProductVariantSpecification {

    public static Specification<ProductVariant> hasProductName(String name){
        return ((root, query, criteriaBuilder) -> {
            if(name == null || name.isBlank()){
                return null;
            }

            return criteriaBuilder.equal(criteriaBuilder.lower(root.join("product").get("name")),name.toLowerCase());
        });
    }


    public static Specification<ProductVariant> hasSku(String sku){

        return (root, query, cb) -> {
            if(sku == null || sku.isBlank()){
                return null;
            }
            return cb.equal(cb.lower(root.get("sku")),sku.toLowerCase());
        };

    }


}
