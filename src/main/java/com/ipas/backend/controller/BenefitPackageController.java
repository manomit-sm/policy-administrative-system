package com.ipas.backend.controller;

import com.ipas.backend.dto.request.BenefitPackageRequest;
import com.ipas.backend.dto.request.BenefitRequest;
import com.ipas.backend.dto.response.BenefitPackageResponse;
import com.ipas.backend.dto.response.BenefitResponse;
import com.ipas.backend.service.BenefitPackageService;
import com.ipas.backend.service.BenefitService;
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
@RequestMapping("/api/benefit-package")
@RequiredArgsConstructor
@Tag(name = "Benefit Package", description = "CRUD APIs for managing benefit packages")
public class BenefitPackageController {

    private final BenefitPackageService service;

    @Operation(
            summary = "Create a new benefit package",
            description = "Creates a new benefit for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Benefit created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = BenefitPackageResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @PostMapping
    public ResponseEntity<?> create(
            @Parameter(description = "Benefit Package details to create", required = true)
            @Valid @RequestBody BenefitPackageRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        BenefitPackageResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/benefit-package/" + created.getId())).body(created);
    }

    @Operation(
            summary = "Get benefit by ID",
            description = "Fetches the details of a specific benefit package by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Benefit package found",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = BenefitPackageResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Benefit Package not found")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID of the Benefit Package", required = true)
            @PathVariable String id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(
            summary = "List all benefit package",
            description = "Retrieves all benefit package for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = BenefitPackageResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping
    public ResponseEntity<?> listAll() {
        List<BenefitPackageResponse> list = service.listAll();
        return ResponseEntity.ok(list);
    }

    @Operation(
            summary = "Update Benefit Package",
            description = "Updates an existing Benefit Package by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Benefit Package updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = BenefitPackageResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Benefit Package not found")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID of the benefit package to update", required = true)
            @PathVariable String id,
            @Parameter(description = "Updated benefit details", required = true)
            @Valid @RequestBody BenefitPackageRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        return ResponseEntity.ok(service.update(id, request));
    }

    @Operation(
            summary = "Delete benefit package",
            description = "Deletes a benefit package by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "204", description = "Benefit Package deleted successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Benefit Package not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID of the benefit package to delete", required = true)
            @PathVariable String id
    ) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
