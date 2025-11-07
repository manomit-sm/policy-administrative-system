package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.ConfirmSignup;
import com.ipas.backend.dto.request.SignIn;
import com.ipas.backend.dto.request.SignUp;
import com.ipas.backend.dto.response.AuthResponse;
import com.ipas.backend.dto.response.ConfirmationResponse;
import com.ipas.backend.dto.response.SignupResponse;
import com.ipas.backend.service.CognitoAuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;

import java.util.Map;

@Service
public class CognitoAuthServiceImplementation implements CognitoAuthService {

    private final String userPoolId;
    private final String clientId;
    private final CognitoIdentityProviderClient cognitoClient;

    public CognitoAuthServiceImplementation(
            @Value("${aws.cognito.user-pool-id}") String userPoolId,
            @Value("${aws.cognito.app-client-id}") String clientId,
            CognitoIdentityProviderClient cognitoClient) {
        this.userPoolId = userPoolId;
        this.clientId = clientId;
        this.cognitoClient = cognitoClient;
    }

    @Override
    public SignupResponse signup(SignUp request) {
        SignUpRequest signUpRequest = SignUpRequest.builder()
                .clientId(clientId)
                .username(request.email())
                .password(request.password())
                .userAttributes(
                        AttributeType.builder().name("name").value(request.name()).build(),
                        AttributeType.builder().name("email").value(request.email()).build(),
                        AttributeType.builder().name("phone_number").value(request.phoneNumber()).build()
                )
                .build();

        var signupResponse = cognitoClient.signUp(signUpRequest);
        return new SignupResponse(signupResponse.userConfirmed(), signupResponse.userSub());
    }

    @Override
    public ConfirmationResponse confirmSignup(ConfirmSignup request) {
        ConfirmSignUpRequest confirmRequest = ConfirmSignUpRequest.builder()
                .clientId(clientId)
                .username(request.email())
                .confirmationCode(request.confirmationCode())
                .build();

        var response = cognitoClient.confirmSignUp(confirmRequest);
        return new ConfirmationResponse(
                response.sdkHttpResponse().isSuccessful(),
                response.sdkHttpResponse().statusText().orElse("Email confirmed"),
                response.sdkHttpResponse().statusCode()
        );
    }

    @Override
    public AuthResponse signin(SignIn request) {
        AdminInitiateAuthRequest authRequest = AdminInitiateAuthRequest.builder()
                .userPoolId(userPoolId)
                .clientId(clientId)
                .authFlow(AuthFlowType.ADMIN_USER_PASSWORD_AUTH)
                .authParameters(
                        Map.of(
                                "USERNAME", request.email(),
                                "PASSWORD", request.password()
                        )
                )
                .build();

        AdminInitiateAuthResponse response = cognitoClient.adminInitiateAuth(authRequest);
        AuthenticationResultType result = response.authenticationResult();

        return new AuthResponse(
                result.accessToken(),
                result.idToken(),
                result.refreshToken(),
                result.expiresIn()
        );
    }
}
