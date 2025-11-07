package com.ipas.backend.controller;

import com.ipas.backend.annotations.ValidPhoto;
import com.ipas.backend.dto.request.AgentRequest;
import com.ipas.backend.dto.response.AgentResponse;
import com.ipas.backend.service.AgentService;
import com.ipas.backend.util.ValidationErrorMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
@RequestMapping("/api/agent")
@RequiredArgsConstructor
@Tag(name = "Agent", description = "CRUD APIs for agent")
@Validated
public class AgentController {

    private final AgentService service;

    @Operation(
            summary = "Create a new agent",
            description = "Creates a new agent for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Agent created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AgentResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> create(
            @Parameter(description = "Agent details to create", required = true)
            @Valid @RequestPart("agent") AgentRequest request,
            @Parameter(description = "Agent photo to upload", required = true)
            @RequestPart("photo")
            @ValidPhoto(required = true, maxSize = 2 * 1024 * 1024, allowedExtensions = {"jpg", "png"})
            MultipartFile photo,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        AgentResponse created = service.create(request, photo);
        return ResponseEntity.created(URI.create("/api/agent/" + created.id())).body(created);
    }

    @Operation(
            summary = "Get agent by ID",
            description = "Fetches the details of a specific agent by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Benefit found",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AgentResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Agent not found")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID of the Agent", required = true)
            @PathVariable String id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(
            summary = "List all agent",
            description = "Retrieves all agent for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AgentResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping
    public ResponseEntity<?> listAll() {
        List<AgentResponse> list = service.list();
        return ResponseEntity.ok(list);
    }

    @Operation(
            summary = "Update Agent",
            description = "Updates an existing Agent by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Agent updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AgentResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Agent not found")
            }
    )
    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> update(
            @PathVariable String id,
            @Parameter(description = "Agent details to update", required = true)
            @Valid @RequestPart("agent") AgentRequest request,
            @Parameter(description = "Agent photo to upload")
            @RequestPart("photo")
            @ValidPhoto(maxSize = 2 * 1024 * 1024, allowedExtensions = {"jpg", "png"})
            MultipartFile photo,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        return ResponseEntity.ok(service.update(id, request, photo));
    }

    @Operation(
            summary = "Delete agent",
            description = "Deletes a agent by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "204", description = "Agent deleted successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Agent not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID of the agent to delete", required = true)
            @PathVariable String id
    ) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
