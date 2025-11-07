package com.ipas.backend.controller;


import com.ipas.backend.dto.request.InvoiceRequest;
import com.ipas.backend.dto.request.ReceiptRequest;
import com.ipas.backend.dto.response.InvoiceResponse;
import com.ipas.backend.dto.response.ReceiptResponse;
import com.ipas.backend.service.InvoiceService;
import com.ipas.backend.service.ReceiptService;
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
@RequestMapping("/api/receipt")
@RequiredArgsConstructor
@Tag(name = "Receipt", description = "CRUD APIs for Receipt")
public class ReceiptController {

    private final ReceiptService service;

    @Operation(
            summary = "Create a new receipt for an invoice",
            description = "Create a new receipt for an invoice for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Receipt created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReceiptResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @PostMapping("/create")
    public ResponseEntity<?> create(
            @Parameter(description = "Invoice details", required = true)
            @Valid @RequestBody ReceiptRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        ReceiptResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/receipt/" + created.getId())).body(created);
    }

    @Operation(
            summary = "Get Receipt by ID",
            description = "Fetches the details of a specific receipt for an invoice by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Receipt found",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReceiptResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Receipt not found")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID of the Receipt", required = true)
            @PathVariable String id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(
            summary = "List all receipts",
            description = "Retrieves all receipts for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReceiptResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping("/list")
    public ResponseEntity<?> listAll() {
        List<ReceiptResponse> list = service.listAll();
        return ResponseEntity.ok(list);
    }

    @PutMapping("/update/{id}")
    @Operation(
            summary = "Update a receipt",
            description = "Update a receipt for an invoice for the authenticated Cognito user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Receipt updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReceiptResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    public ResponseEntity<?> update(
            @PathVariable String id,
            @Parameter(description = "Receipt details", required = true)
            @Valid @RequestBody ReceiptRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        var updated = service.update(id, request);
        return ResponseEntity.ok(updated);
    }
    @Operation(
            summary = "Delete a receipt",
            description = "Deletes a receipt by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "204", description = "Receipt deleted successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Receipt not found")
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
