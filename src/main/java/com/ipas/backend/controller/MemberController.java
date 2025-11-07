package com.ipas.backend.controller;

import com.ipas.backend.dto.request.MemberRequest;
import com.ipas.backend.dto.response.GroupResponse;
import com.ipas.backend.dto.response.MemberDetailResponse;
import com.ipas.backend.service.MemberService;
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
@RequestMapping("/api/member")
@RequiredArgsConstructor
@Tag(name = "Member", description = "CRUD APIs for managing Member and Dependents")
@SecurityRequirement(name = "bearerAuth")
public class MemberController {

    private final MemberService memberService;

    @PostMapping("/create")
    @Operation(
            summary = "Create a new member and dependents",
            description = "Create a new member and dependents for the authenticated Cognito user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Member created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MemberDetailResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    public ResponseEntity<?> create(
            @Parameter(description = "Member details", required = true)
            @Valid @RequestBody MemberRequest memberRequest,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        var created = memberService.create(memberRequest);
        return ResponseEntity.created(URI.create("/api/member/" + created.id())).body(created);
    }

    @PutMapping("/update")
    @Operation(
            summary = "Update a new member and dependents",
            description = "Update a new member and dependents for the authenticated Cognito user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Member updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MemberDetailResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    public ResponseEntity<?> update(
            @Parameter(description = "Member details", required = true)
            @Valid @RequestBody MemberRequest memberRequest,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(ValidationErrorMapper.fromBindingErrors(result));
        }
        var updated = memberService.update(memberRequest);
        return ResponseEntity.ok(updated);
    }

    @Operation(
            summary = "List all member",
            description = "Retrieves all member for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MemberDetailResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping("/list")
    public ResponseEntity<?> listAll() {
        List<MemberDetailResponse> list = memberService.list();
        return ResponseEntity.ok(list);
    }

    @Operation(
            summary = "Get member and dependents by member id",
            description = "Retrieve member and dependents by id for the authenticated Cognito user.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Member retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MemberDetailResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable String id) {
        MemberDetailResponse memberDetailResponse = memberService.getById(id);
        return ResponseEntity.ok(memberDetailResponse);
    }

    @Operation(
            summary = "Delete member and dependents",
            description = "Deletes a member by its ID.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(responseCode = "204", description = "member deleted successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @ApiResponse(responseCode = "404", description = "Member not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID of the Member to delete", required = true)
            @PathVariable String id
    ) {
        memberService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
