package com.ipas.backend.controller;

import com.ipas.backend.dto.request.ProductTypeRequest;
import com.ipas.backend.dto.response.ProductTypeResponse;
import com.ipas.backend.service.ProductTypeService;
import com.ipas.backend.util.ValidationErrorMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/product-types")
@RequiredArgsConstructor
@Tag(name = "Product Types", description = "CRUD APIs for managing product types")
public class ProductTypeController {

    private final ProductTypeService service;

    @Operation(
            summary = "Create a new product type",
            description = "Creates a new product type for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Product type created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductTypeResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @PostMapping
    public ResponseEntity<?> create(
            @Parameter(description = "Product type details to create", required = true)
            @Valid @RequestBody ProductTypeRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        ProductTypeResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/product-types/" + created.getId())).body(created);
    }

    @Operation(
            summary = "Get product type by ID",
            description = "Fetches the details of a specific product type by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Product type found",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductTypeResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Product type not found")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID of the product type", required = true)
            @PathVariable String id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(
            summary = "List all product types",
            description = "Retrieves all product types for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductTypeResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping
    public ResponseEntity<?> listAll() {
        List<ProductTypeResponse> list = service.listAll();
        return ResponseEntity.ok(list);
    }

    @Operation(
            summary = "Update product type",
            description = "Updates an existing product type by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Product type updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductTypeResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Product type not found")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID of the product type to update", required = true)
            @PathVariable String id,
            @Parameter(description = "Updated product type details", required = true)
            @Valid @RequestBody ProductTypeRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        return ResponseEntity.ok(service.update(id, request));
    }

    @Operation(
            summary = "Delete product type",
            description = "Deletes a product type by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "204", description = "Product type deleted successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Product type not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID of the product type to delete", required = true)
            @PathVariable String id
    ) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
