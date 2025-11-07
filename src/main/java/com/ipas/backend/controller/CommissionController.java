package com.ipas.backend.controller;


import com.ipas.backend.dto.request.CommissionRequest;
import com.ipas.backend.dto.request.GroupRequest;
import com.ipas.backend.dto.response.CommissionResponse;
import com.ipas.backend.dto.response.GroupResponse;
import com.ipas.backend.service.CommissionService;
import com.ipas.backend.service.GroupService;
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
@RequestMapping("/api/commission")
@RequiredArgsConstructor
@Tag(name = "Commission", description = "CRUD APIs for managing commissions for agent")
public class CommissionController {

    private final CommissionService service;

    @Operation(
            summary = "Create a new commission for agent",
            description = "Creates a new commission for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Commission created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CommissionResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @PostMapping("/create")
    public ResponseEntity<?> create(
            @Parameter(description = "Commission details to create", required = true)
            @Valid @RequestBody CommissionRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        CommissionResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/commission/" + created.id())).body(created);
    }

    @Operation(
            summary = "Get commission by ID",
            description = "Fetches the details of a specific commission and associate agent by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Commission found",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CommissionResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Commission not found")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID of the Commission", required = true)
            @PathVariable String id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(
            summary = "List all commission and associate agent",
            description = "Retrieves all commissions for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CommissionResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping
    public ResponseEntity<?> listAll() {
        List<CommissionResponse> list = service.list();
        return ResponseEntity.ok(list);
    }

    @Operation(
            summary = "Update Commission",
            description = "Updates an existing commission by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Commission updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CommissionResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Commission not found")
            }
    )
    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID of the commission to update", required = true)
            @PathVariable String id,
            @Parameter(description = "Updated commission details", required = true)
            @Valid @RequestBody CommissionRequest request,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        return ResponseEntity.ok(service.update(id, request));
    }

    @Operation(
            summary = "Delete commission",
            description = "Deletes a commission by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "204", description = "Commission deleted successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Commission not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID of the commission to delete", required = true)
            @PathVariable String id
    ) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
