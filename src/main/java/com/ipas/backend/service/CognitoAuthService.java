package com.ipas.backend.service;

import com.ipas.backend.dto.request.ConfirmSignup;
import com.ipas.backend.dto.request.SignIn;
import com.ipas.backend.dto.request.SignUp;
import com.ipas.backend.dto.response.AuthResponse;
import com.ipas.backend.dto.response.ConfirmationResponse;
import com.ipas.backend.dto.response.SignupResponse;

public interface CognitoAuthService {

    SignupResponse signup(SignUp request);

    ConfirmationResponse confirmSignup(ConfirmSignup request);

    AuthResponse signin(SignIn request);
}
