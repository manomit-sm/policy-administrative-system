package com.ipas.backend.controller;

import com.ipas.backend.dto.request.PolicyRequest;
import com.ipas.backend.dto.request.UpdatePolicyRequest;
import com.ipas.backend.dto.response.PolicyDetails;
import com.ipas.backend.dto.response.PolicyDocumentDetails;
import com.ipas.backend.dto.response.PolicyResponse;
import com.ipas.backend.service.PolicyService;
import com.ipas.backend.util.UtilIPas;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/policy")
@RequiredArgsConstructor
@Tag(name = "Policy", description = "CRUD APIs for managing policies")
@SecurityRequirement(name = "bearerAuth")
public class PolicyController {

    private final PolicyService policyService;

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Create a new policy",
            description = "Creates a new policy for the authenticated Cognito user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Policy created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PolicyResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    public ResponseEntity<?> create(
            @Parameter(description = "Policy details", required = true)
            @Valid @RequestPart("policy") PolicyRequest policyRequest,

            @Parameter(description = "List of files to upload", required = true)
            @ArraySchema(schema = @Schema(type = "string", format = "binary"))
            @RequestPart(value = "files") List<MultipartFile> files,

            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        var created = policyService.create(policyRequest, files);
        return ResponseEntity.created(URI.create("/api/policy/" + created.id())).body(created);
    }

    @PutMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Update a new policy",
            description = "Update a new policy for the authenticated Cognito user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Policy updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PolicyResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    public ResponseEntity<?> update(
            @Parameter(description = "Policy details", required = true)
            @Valid @RequestPart("policy") UpdatePolicyRequest updatePolicyRequest,

            @Parameter(description = "List of files to upload")
            @ArraySchema(schema = @Schema(type = "string", format = "binary"))
            @RequestPart(value = "files", required = false) List<MultipartFile> files,

            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        var created = policyService.update(updatePolicyRequest, files);
        return ResponseEntity.created(URI.create("/api/policy/" + created.id())).body(created);
    }

    @Operation(
            summary = "List all policies",
            description = "Fetches a list of all available policies.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "List of policies retrieved successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = PolicyResponse.class)))
            }
    )
    @GetMapping("/list")
    public ResponseEntity<?> list() {
        List<PolicyResponse> policyResponses = policyService.list();
        return ResponseEntity.ok(policyResponses);
    }

    @Operation(
            summary = "List all policy documents",
            description = "Fetches all documents across all policies.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "List of policy documents retrieved successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = PolicyDocumentDetails.class)))
            }
    )
    @GetMapping("/list/document")
    public ResponseEntity<?> listDocuments() {
        List<PolicyDocumentDetails> policyDocumentDetails = policyService.listDocuments();
        return ResponseEntity.ok(policyDocumentDetails);
    }

    @Operation(
            summary = "Get policy documents by policy ID",
            description = "Fetches all documents associated with a given policy ID.",
            parameters = {
                    @Parameter(name = "id", description = "Policy ID", required = true)
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Documents retrieved successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = PolicyDocumentDetails.class))),
                    @ApiResponse(responseCode = "404", description = "Policy not found")
            }
    )
    @GetMapping("/document/{id}")
    public ResponseEntity<?> getDocumentsById(@PathVariable String id) {
        List<PolicyDocumentDetails> policyDocumentDetails = policyService.getDocumentsById(id);
        return ResponseEntity.ok(policyDocumentDetails);
    }

    @Operation(
            summary = "Get policy by ID",
            description = "Fetches a policy and its details by ID.",
            parameters = {
                    @Parameter(name = "id", description = "Policy ID", required = true)
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Policy retrieved successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = PolicyDetails.class))),
                    @ApiResponse(responseCode = "404", description = "Policy not found")
            }
    )
    @GetMapping("{id}")
    public ResponseEntity<?> getPolicyById(@PathVariable String id) {
        PolicyDetails policyDetails = policyService.find(id);
        return ResponseEntity.ok(policyDetails);
    }

    @Operation(
            summary = "Delete a policy document",
            description = "Deletes a specific policy document belonging to a policy.",
            parameters = {
                    @Parameter(name = "policy_document_id", description = "Policy Document ID", required = true),
                    @Parameter(name = "policy_id", description = "Policy ID", required = true)
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Policy document deleted successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = String.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "404", description = "Policy or document not found")
            }
    )
    @DeleteMapping("/delete/document")
    public ResponseEntity<?> deletePolicyDocument(
            @RequestParam("policy_document_id") String policyDocumentId,
            @RequestParam("policy_id") String policyId
    ) {
        if (UtilIPas.isNotNullOrEmpty(policyDocumentId) && UtilIPas.isNotNullOrEmpty(policyId)) {
            String documentDeleteResponse = policyService.deleteDocument(policyId, policyDocumentId);
            return ResponseEntity.ok(documentDeleteResponse);
        } else {
            throw new IllegalArgumentException("Policy id and PolicyDocument id must be not null nor empty");
        }
    }

    @Operation(
            summary = "List of Members by policy ID",
            description = "Fetches all the members by  policy ID.",
            parameters = {
                    @Parameter(name = "id", description = "Policy ID", required = true)
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Members retrieved successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = PolicyDetails.class))),
                    @ApiResponse(responseCode = "404", description = "Policy not found")
            }
    )
    @GetMapping("{id}/members")
    public ResponseEntity<?> getMembersByPolicyId(@PathVariable String id) {
        var members = policyService.getMembersListByPolicyId(id);
        return ResponseEntity.ok(members);
    }

}
