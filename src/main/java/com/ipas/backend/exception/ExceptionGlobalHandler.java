package com.ipas.backend.exception;

import com.ipas.backend.util.ValidationErrorMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;


@ControllerAdvice
public class ExceptionGlobalHandler {

    // Handle AWS Cognito SignUpException
    @ExceptionHandler(SignUpException.class)
    public ResponseEntity<Object> handleSignUpException(SignUpException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Cognito Sign-up failed", ex.getMessage());
    }

    // Handle AWS Cognito ConfirmSignUpException
    @ExceptionHandler(ConfirmSignUpException.class)
    public ResponseEntity<Object> handleConfirmSignUpException(ConfirmSignUpException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Cognito email confirmation failed", ex.getMessage());
    }

    // Handle AWS Cognito NotAuthorizedException
    @ExceptionHandler(NotAuthorizedException.class)
    public ResponseEntity<Object> handleNotAuthorizedException(NotAuthorizedException ex) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Authentication failed", ex.getMessage());
    }

    // Handle AWS Cognito UserNotFoundException
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Object> handleUserNotFoundException(UserNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "User not found", ex.getMessage());
    }

    // Handle other AWS Cognito exceptions generically
    @ExceptionHandler(CognitoIdentityProviderException.class)
    public ResponseEntity<Object> handleCognitoGeneric(CognitoIdentityProviderException ex) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Cognito service error", ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<?> handleUnauthorizedException(UnauthorizedException ex) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, ex.getLocalizedMessage(), ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgumentException(IllegalArgumentException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getLocalizedMessage(), ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "duplicate key value violates unique constraint", "duplicate key value violates unique constraint");
    }

    @ExceptionHandler(PolicyNotFoundException.class)
    public ResponseEntity<?> handleDataPolicyNotFoundException(PolicyNotFoundException ex) {
            return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getLocalizedMessage(), ex.getMessage());
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<?> handleEntityNotFoundException(EntityNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getLocalizedMessage(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handlePhotoValidationExceptions(MethodArgumentNotValidException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getLocalizedMessage(), ex.getMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolationExceptionx(ConstraintViolationException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getLocalizedMessage(), ex.getMessage());
    }

    // Utility method for building consistent error responses
    private ResponseEntity<Object> buildErrorResponse(HttpStatus status, String error, String message) {
        return new ResponseEntity<>(ValidationErrorMapper.fromException(status, error, message), status);
    }
}
