package com.ipas.backend.controller;

import com.ipas.backend.dto.request.ClaimsRequest;
import com.ipas.backend.dto.response.ClaimsResponse;
import com.ipas.backend.service.ClaimService;
import com.ipas.backend.util.ValidationErrorMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
@Tag(name = "Claims", description = "CRUD APIs for Claims")
@Validated
public class ClaimsController {

    private final ClaimService service;

    @Operation(
            summary = "Create a new claims",
            description = "Creates a new claims for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Claims created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClaimsResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> create(
            @Parameter(description = "Claims details", required = true)
            @Valid @RequestPart("claims") ClaimsRequest request,

            @Parameter(description = "List of supporting to upload", required = true)
            @ArraySchema(schema = @Schema(type = "string", format = "binary"))
            @RequestPart(value = "supporting_documents") List<MultipartFile> supportingDocuments,

            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        ClaimsResponse created = service.create(request, supportingDocuments);
        return ResponseEntity.created(URI.create("/api/claims/" + created.getId())).body(created);
    }

    @Operation(
            summary = "Get Claims by ID",
            description = "Fetches the details of a specific claims by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Claims found",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClaimsResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Claims not found")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID of the Claims", required = true)
            @PathVariable String id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(
            summary = "List all claims",
            description = "Retrieves all claims for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClaimsResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping("/list")
    public ResponseEntity<?> listAll() {
        List<ClaimsResponse> list = service.listAll();
        return ResponseEntity.ok(list);
    }

    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Update a claims",
            description = "Update a claims for the authenticated Cognito user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Claims updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClaimsResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    public ResponseEntity<?> update(
            @PathVariable String id,
            @Parameter(description = "Claims details", required = true)
            @Valid @RequestPart("claims") ClaimsRequest request,

            @Parameter(description = "List of supporting documents to upload")
            @ArraySchema(schema = @Schema(type = "string", format = "binary"))
            @RequestPart(value = "supporting_documents", required = false) List<MultipartFile> supportingDocuments,

            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        var updated = service.update(id, request, supportingDocuments);
        return ResponseEntity.ok(updated);
    }
    @Operation(
            summary = "Delete claims",
            description = "Deletes a claims by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "204", description = "Claims deleted successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Claims not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID of the claims to delete", required = true)
            @PathVariable String id
    ) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Update claim status",
            description = "Update claim status for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Claim status updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClaimsResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @PostMapping("/update/claims-status/{id}")
    public ResponseEntity<?> updateClaimsStatus(
            @PathVariable String id,
            @RequestParam("claim_status") String claimStatus
    ) {
        return ResponseEntity.ok(service.updateStatus(id, claimStatus));
    }

    @PostMapping(value = "/update/supporting-document/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Upload supporting documents for a claim",
            description = "Upload supporting documents for a claim for the authenticated Cognito user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Supporting documents uploaded successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClaimsResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    public ResponseEntity<?> uploadSupportingDocuments(
            @PathVariable String id,
            @Parameter(description = "List of supporting to upload", required = true)
            @ArraySchema(schema = @Schema(type = "string", format = "binary"))
            @RequestPart(value = "supporting_documents") List<MultipartFile> supportingDocuments
    ) {
        var updated = service.uploadSupportingDocument(id, supportingDocuments);
        return ResponseEntity.ok(updated);
    }

}
