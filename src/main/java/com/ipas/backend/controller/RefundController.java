package com.ipas.backend.controller;


import com.ipas.backend.dto.request.RefundRequest;
import com.ipas.backend.dto.response.RefundResponse;
import com.ipas.backend.service.RefundService;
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
@RequestMapping("/api/refund")
@RequiredArgsConstructor
@Tag(name = "Refund", description = "CRUD APIs for Refund")
public class RefundController {

    private final RefundService service;

    @Operation(
            summary = "Create a new refund for a receipt",
            description = "Create a new refund for a receipt for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Refund created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RefundResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @PostMapping("/create")
    public ResponseEntity<?> create(
            @Parameter(description = "Refund details", required = true)
            @Valid @RequestBody RefundRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        RefundResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/receipt/" + created.getId())).body(created);
    }

    @Operation(
            summary = "Get Refund by ID",
            description = "Fetches the details of a specific Refund by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Refund found",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RefundResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Refund not found")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID of the Refund", required = true)
            @PathVariable String id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(
            summary = "List all refunds",
            description = "Retrieves all refunds for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RefundResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping("/list")
    public ResponseEntity<?> listAll() {
        List<RefundResponse> list = service.listAll();
        return ResponseEntity.ok(list);
    }

    @PutMapping("/update/{id}")
    @Operation(
            summary = "Update a refund",
            description = "Update a refund for an invoice for the authenticated Cognito user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Refund updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RefundResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    public ResponseEntity<?> update(
            @PathVariable String id,
            @Parameter(description = "Refund details", required = true)
            @Valid @RequestBody RefundRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        var updated = service.update(id, request);
        return ResponseEntity.ok(updated);
    }
    @Operation(
            summary = "Delete a refund",
            description = "Deletes a refund by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "204", description = "Refund deleted successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Refund not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID of the refund to delete", required = true)
            @PathVariable String id
    ) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
