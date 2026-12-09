package com.project1.backend.Inventory;

import com.project1.backend.Product.Product;
import com.project1.backend.Product.entity.ProductVariant;
import com.project1.backend.exception.BadRequestException;
import jakarta.persistence.*;
import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;

    @OneToOne
    @JoinColumn(name = "product_variant_id")
    private ProductVariant productVariant;

    public void deduct(int qty){
        if(qty <= 0){
            throw new BadRequestException("Quantity must be greater than zero");
        }

        if(qty > stock){
            throw new BadRequestException("Insufficient stock for product: " + productName());
        }

        stock -= qty;

        if(stock == 0){
            status = Status.UNAVAILABLE;
        }
    }
    public void restock(int qty) {
        if (qty <= 0) {
            throw new BadRequestException("Quantity must be greater than zero");
        }
        stock += qty;
        status = Status.AVAILABLE;
    }

    private String productName() {
        return productVariant != null && productVariant.getProduct() != null
                ? productVariant.getProduct().getName()
                : "unknown";
    }






}
