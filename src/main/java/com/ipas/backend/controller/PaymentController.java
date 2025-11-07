package com.ipas.backend.controller;


import com.ipas.backend.dto.request.PaymentRequest;
import com.ipas.backend.dto.response.PaymentResponse;
import com.ipas.backend.service.PaymentService;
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
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Tag(name = "Payment", description = "CRUD APIs for Payment")
public class PaymentController {

    private final PaymentService service;

    @Operation(
            summary = "Create a new payment for a claim",
            description = "Create a new payment for a claim for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Payment created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @PostMapping("/create")
    public ResponseEntity<?> create(
            @Parameter(description = "Payment details", required = true)
            @Valid @RequestBody PaymentRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        PaymentResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/payment/" + created.getId())).body(created);
    }

    @Operation(
            summary = "Get Payment by ID",
            description = "Fetches the details of a specific payment for a claim by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Payment found",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Payment not found")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID of the Payment", required = true)
            @PathVariable String id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(
            summary = "List all payments",
            description = "Retrieves all payments for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping("/list")
    public ResponseEntity<?> listAll() {
        List<PaymentResponse> list = service.listAll();
        return ResponseEntity.ok(list);
    }

    @PutMapping("/update/{id}")
    @Operation(
            summary = "Update a payment",
            description = "Update a payment for a claim for the authenticated Cognito user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Payment updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    public ResponseEntity<?> update(
            @PathVariable String id,
            @Parameter(description = "Payment details", required = true)
            @Valid @RequestBody PaymentRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        var updated = service.update(id, request);
        return ResponseEntity.ok(updated);
    }
    @Operation(
            summary = "Delete a payment",
            description = "Deletes a payment by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "204", description = "Payment deleted successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Payment not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID of the payment to delete", required = true)
            @PathVariable String id
    ) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStatus(
            @Parameter(description = "ID of the Payment", required = true)
            @PathVariable String id,
            @RequestParam String status
    ) {
        return ResponseEntity.ok(service.updateStatus(id, status));
    }
}
