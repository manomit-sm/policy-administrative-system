package com.ipas.backend.controller;

import com.ipas.backend.dto.request.ConfirmSignup;
import com.ipas.backend.dto.request.SignIn;
import com.ipas.backend.dto.request.SignUp;
import com.ipas.backend.dto.response.AuthResponse;
import com.ipas.backend.dto.response.ConfirmationResponse;
import com.ipas.backend.dto.response.SignupResponse;
import com.ipas.backend.service.CognitoAuthService;
import com.ipas.backend.service.implementation.CognitoAuthServiceImplementation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "AWS Cognito authentication APIs")
public class AuthController {

    private final CognitoAuthService authService;

    public AuthController(CognitoAuthServiceImplementation authService) {
        this.authService = authService;
    }

    @Operation(summary = "Register a new user")
    @ApiResponse(responseCode = "200", description = "Signup successful",
            content = @Content(schema = @Schema(implementation = SignupResponse.class)))
    @ApiResponse(responseCode = "400", description = "Validation errors",
            content = @Content(array = @ArraySchema(schema = @Schema(type = "string"))))
    @PostMapping("/signup")
    public ResponseEntity<?> signup(
            @Valid @RequestBody SignUp request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .collect(Collectors.toList());
            return ResponseEntity.badRequest().body(errors);
        }
        SignupResponse signupResponse = authService.signup(request);
        return ResponseEntity.ok(signupResponse);
    }

    @Operation(summary = "Confirm a newly registered user")
    @ApiResponse(responseCode = "200", description = "Signup confirmed successfully",
            content = @Content(schema = @Schema(implementation = ConfirmationResponse.class)))
    @ApiResponse(responseCode = "400", description = "Validation errors",
            content = @Content(array = @ArraySchema(schema = @Schema(type = "string"))))
    @PostMapping("/confirm")
    public ResponseEntity<?> confirmSignup(@Valid @RequestBody ConfirmSignup request, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .collect(Collectors.toList());
            return ResponseEntity.badRequest().body(errors);
        }
        ConfirmationResponse confirmationResponse = authService.confirmSignup(request);
        return ResponseEntity.ok(confirmationResponse);
    }

    @Operation(summary = "Authenticate user and get tokens")
    @ApiResponse(responseCode = "200", description = "User authenticated",
            content = @Content(schema = @Schema(implementation = AuthResponse.class)))
    @ApiResponse(responseCode = "400", description = "Validation errors",
            content = @Content(array = @ArraySchema(schema = @Schema(type = "string"))))
    @PostMapping("/signin")
    public ResponseEntity<?> signin(
            @Valid @RequestBody SignIn request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .collect(Collectors.toList());
            return ResponseEntity.badRequest().body(errors);
        }
        AuthResponse authResponse = authService.signin(request);
        return ResponseEntity.ok(authResponse);
    }
}

