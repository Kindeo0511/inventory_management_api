package com.project1.backend.Product.controller;

import com.project1.backend.Product.ProductVariantService;
import com.project1.backend.Product.dto.ProductVariantRequest;
import com.project1.backend.Product.dto.ProductVariantResponse;
import com.project1.backend.payload.ApiResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;



@Tag(name = "Manages Product Variants")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/product-variant")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class ProductVariantController {

    private final ProductVariantService productVariantService;

    @Operation(
            summary = "Get product variants",
            description = "Retrieves all product variants"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved list of product variants",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ApiResponseData.class)
            )

    )
    @GetMapping
    public ResponseEntity<ApiResponseData<Page<ProductVariantResponse>>> getAllProductVariants(
            @RequestParam(required = false) String sku,
            @RequestParam(required = false) String productName,
            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC)Pageable pageable
            ){
        Page<ProductVariantResponse> productVariants = productVariantService.getAllProductVariants(sku,productName,pageable);

        ApiResponseData<Page<ProductVariantResponse>>  response = new ApiResponseData<>(
                true,
                LocalDateTime.now(),
                HttpStatus.OK.value(),
                "Product variants fetched successfully",
                productVariants
        );

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Create product variant",
            description = "Create new product variant"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Product variant created successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class)
                    )

            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input data provided",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class)
                    )

            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Product variant with this color already exists",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class))
            ),

            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class))
            )
    })
    @PostMapping
    public ResponseEntity<ApiResponseData<ProductVariantResponse>> createProductVariant(
            @Valid
            @RequestBody
            ProductVariantRequest request){
        ProductVariantResponse savedVariant = productVariantService.createProductVariant(request);

        ApiResponseData<ProductVariantResponse> response = new ApiResponseData<>(
                true,
                LocalDateTime.now(),
                HttpStatus.CREATED.value(),
                "Product variant created successfully",
                savedVariant
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
            summary = "Update product variant",
            description = "Update a product variant using product variant id"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Product variant updated successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class)
                    )

            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input data provided",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class)
                    )

            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Product variant with this color already exists",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class))
            ),

            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class))
            )
    })
    @PutMapping("{id}")
    public ResponseEntity<ApiResponseData<ProductVariantResponse>> updateProductVariant(
            @Valid
            @RequestBody
            ProductVariantRequest request,
            @PathVariable Long id){

        ProductVariantResponse updatedVariant = productVariantService.updateProductVariant(request,id);

        ApiResponseData<ProductVariantResponse> response = new ApiResponseData<>(
                true,
                LocalDateTime.now(),
                HttpStatus.OK.value(),
                "Product variant updated successfully",
                updatedVariant
        );

        return ResponseEntity.ok(response);

    }

    @Operation(
            summary = "Get product variant by id",
            description = "Retrieves a product variant using the product variant id"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully fetched product variant",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input data provided",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product variant not found with the given id",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class)
                    )
            ),
    })
    @GetMapping("{id}")
    public ResponseEntity<ApiResponseData<ProductVariantResponse>> getProductVariantById(@PathVariable Long id){

        ProductVariantResponse variant = productVariantService.getProductVariantById(id);

        ApiResponseData<ProductVariantResponse> response = new ApiResponseData<>(
                true,
                LocalDateTime.now(),
                HttpStatus.OK.value(),
                "Product variant fetched successfully",
                variant
        );

        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Delete product variant by id",
            description = "Delete product variant using product variant id"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully deleted product variant",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product variant not found with the given id",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseData.class)
                    )
            ),
    })
    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponseData<ProductVariantResponse>> deleteProductVariantById(@PathVariable Long id){
        productVariantService.deleteProductVariantById(id);
        ApiResponseData<ProductVariantResponse> response = new ApiResponseData<>(
                true,
                LocalDateTime.now(),
                HttpStatus.OK.value(),
                "Product variant deleted successfully",
                null
        );

        return ResponseEntity.ok(response);
    }



}
