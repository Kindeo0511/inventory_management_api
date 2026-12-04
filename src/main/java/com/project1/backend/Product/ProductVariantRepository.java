package com.project1.backend.Product;

import com.project1.backend.Product.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductVariantRepository extends
        JpaRepository<ProductVariant,Long>,
        JpaSpecificationExecutor<ProductVariant> {


}
