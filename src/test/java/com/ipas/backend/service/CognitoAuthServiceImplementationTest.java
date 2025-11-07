package com.ipas.backend.service;

import com.ipas.backend.dto.request.ConfirmSignup;
import com.ipas.backend.dto.request.SignIn;
import com.ipas.backend.dto.request.SignUp;
import com.ipas.backend.dto.response.AuthResponse;
import com.ipas.backend.dto.response.ConfirmationResponse;
import com.ipas.backend.dto.response.SignupResponse;
import com.ipas.backend.exception.ConfirmSignUpException;
import com.ipas.backend.exception.SignUpException;
import com.ipas.backend.service.implementation.CognitoAuthServiceImplementation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import software.amazon.awssdk.http.SdkHttpResponse;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClientBuilder;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CognitoAuthServiceImplementationTest {

    private CognitoAuthServiceImplementation service;
    private CognitoIdentityProviderClient mockClient;
    private CognitoIdentityProviderClientBuilder mockBuilder;
    private final String USER_POOL_ID = "testUserPool";
    private final String CLIENT_ID = "testClientId";
    private final String REGION = "us-east-1";


    @BeforeEach
    void setUp() {

        mockClient = mock(CognitoIdentityProviderClient.class);
        mockBuilder = mock(CognitoIdentityProviderClientBuilder.class);
        service = new CognitoAuthServiceImplementation(USER_POOL_ID, CLIENT_ID, mockClient);
        when(mockBuilder.region(any(Region.class))).thenReturn(mockBuilder);
        when(mockBuilder.build()).thenReturn(mockClient);
    }

    @Test
    void testSignup_Success() {
        try (MockedStatic<CognitoIdentityProviderClient> mockedStatic = Mockito.mockStatic(CognitoIdentityProviderClient.class)) {
            mockedStatic.when(CognitoIdentityProviderClient::builder).thenReturn(mockBuilder);

            SignUpResponse mockResponse = SignUpResponse.builder()
                    .userConfirmed(true)
                    .userSub("abc123")
                    .build();

            when(mockClient.signUp(any(SignUpRequest.class))).thenReturn(mockResponse);

            SignUp request = new SignUp("test@example.com", "password", "Test User", "+15551234567");
            SignupResponse response = service.signup(request);

            assertTrue(response.userConfirmed());
            assertEquals("abc123", response.userSub());

            verify(mockClient).signUp(any(SignUpRequest.class));
        }
    }

    @Test
    void testSignup_Failure_ThrowsException() {
        try (MockedStatic<CognitoIdentityProviderClient> mockedStatic = Mockito.mockStatic(CognitoIdentityProviderClient.class)) {
            mockedStatic.when(CognitoIdentityProviderClient::builder).thenReturn(mockBuilder);

            when(mockClient.signUp(any(SignUpRequest.class)))
                    .thenThrow(new SignUpException("Signup failed"));

            SignUp request = new SignUp("test@example.com", "password", "Test User", "+15551234567");

            assertThrows(SignUpException.class, () -> service.signup(request));
        }
    }

    @Test
    void testConfirmSignup_Success() {
        try (MockedStatic<CognitoIdentityProviderClient> mockedStatic = Mockito.mockStatic(CognitoIdentityProviderClient.class)) {
            mockedStatic.when(CognitoIdentityProviderClient::builder).thenReturn(mockBuilder);

            SdkHttpResponse sdkHttpResponse = SdkHttpResponse.builder()
                    .statusCode(200)
                    .statusText("OK")
                    .build();

            var mockResponse = ConfirmSignUpResponse.builder()
                    .sdkHttpResponse(sdkHttpResponse)
                    .build();

            when(mockClient.confirmSignUp(any(ConfirmSignUpRequest.class))).thenReturn((ConfirmSignUpResponse) mockResponse);

            ConfirmSignup request = new ConfirmSignup("test@example.com", "123456");
            ConfirmationResponse response = service.confirmSignup(request);

            assertTrue(response.isSuccessful());
            assertEquals("OK", response.statusText());
            assertEquals(200, response.statusCode());
        }
    }

    @Test
    void testConfirmSignup_Failure_ThrowsException() {
        try (MockedStatic<CognitoIdentityProviderClient> mockedStatic = Mockito.mockStatic(CognitoIdentityProviderClient.class)) {
            mockedStatic.when(CognitoIdentityProviderClient::builder).thenReturn(mockBuilder);

            when(mockClient.confirmSignUp(any(ConfirmSignUpRequest.class)))
                    .thenThrow(new ConfirmSignUpException("Confirm failed"));

            ConfirmSignup request = new ConfirmSignup("test@example.com", "123456");

            assertThrows(ConfirmSignUpException.class, () -> service.confirmSignup(request));
        }
    }

    @Test
    void testSignin_Success() {
        try (MockedStatic<CognitoIdentityProviderClient> mockedStatic = Mockito.mockStatic(CognitoIdentityProviderClient.class)) {
            mockedStatic.when(CognitoIdentityProviderClient::builder).thenReturn(mockBuilder);

            AuthenticationResultType authResult = AuthenticationResultType.builder()
                    .accessToken("access-token")
                    .idToken("id-token")
                    .refreshToken("refresh-token")
                    .expiresIn(3600)
                    .build();

            AdminInitiateAuthResponse mockResponse = AdminInitiateAuthResponse.builder()
                    .authenticationResult(authResult)
                    .build();

            when(mockClient.adminInitiateAuth(any(AdminInitiateAuthRequest.class))).thenReturn(mockResponse);

            SignIn request = new SignIn("test@example.com", "password");
            AuthResponse response = service.signin(request);

            assertEquals("access-token", response.accessToken());
            assertEquals("id-token", response.idToken());
            assertEquals("refresh-token", response.refreshToken());
            assertEquals(3600, response.expiresIn());
        }
    }

    @Test
    void testSignin_Failure_ThrowsException() {
        try (MockedStatic<CognitoIdentityProviderClient> mockedStatic = Mockito.mockStatic(CognitoIdentityProviderClient.class)) {
            mockedStatic.when(CognitoIdentityProviderClient::builder).thenReturn(mockBuilder);

            when(mockClient.adminInitiateAuth(any(AdminInitiateAuthRequest.class)))
                    .thenThrow(NotAuthorizedException.builder().message("Invalid credentials").build());

            SignIn request = new SignIn("test@example.com", "wrongpass");

            assertThrows(NotAuthorizedException.class, () -> service.signin(request));
        }
    }
}

