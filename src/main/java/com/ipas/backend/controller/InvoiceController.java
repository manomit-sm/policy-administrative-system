package com.ipas.backend.controller;


import com.ipas.backend.dto.request.InvoiceRequest;
import com.ipas.backend.dto.response.InvoiceResponse;
import com.ipas.backend.service.InvoiceService;
import com.ipas.backend.util.ValidationErrorMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/invoice")
@RequiredArgsConstructor
@Tag(name = "Invoice", description = "CRUD APIs for Invoice")
public class InvoiceController {

    private final InvoiceService service;

    @Operation(
            summary = "Create a new invoice for a payment",
            description = "Create a new invoice for a payment for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Invoice created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = InvoiceResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @PostMapping("/create")
    public ResponseEntity<?> create(
            @Parameter(description = "Invoice details", required = true)
            @Valid @RequestBody InvoiceRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        InvoiceResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/invoice/" + created.getId())).body(created);
    }

    @Operation(
            summary = "Get Invoice by ID",
            description = "Fetches the details of a specific invoice for a payment by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Invoice found",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = InvoiceResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Invoice not found")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID of the Invoice", required = true)
            @PathVariable String id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(
            summary = "List all invoices",
            description = "Retrieves all invoices for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = InvoiceResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping("/list")
    public ResponseEntity<?> listAll() {
        List<InvoiceResponse> list = service.listAll();
        return ResponseEntity.ok(list);
    }

    @PutMapping("/update/{id}")
    @Operation(
            summary = "Update an invoice",
            description = "Update a invoice for a payment for the authenticated Cognito user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Invoice updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = InvoiceResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    public ResponseEntity<?> update(
            @PathVariable String id,
            @Parameter(description = "Invoice details", required = true)
            @Valid @RequestBody InvoiceRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        var updated = service.update(id, request);
        return ResponseEntity.ok(updated);
    }
    @Operation(
            summary = "Delete a invoice",
            description = "Deletes a invoice by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "204", description = "Invoice deleted successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Invoice not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID of the receipt to delete", required = true)
            @PathVariable String id
    ) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
