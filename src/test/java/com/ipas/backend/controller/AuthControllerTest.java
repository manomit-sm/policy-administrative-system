package com.ipas.backend.controller;

import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipas.backend.dto.request.ConfirmSignup;
import com.ipas.backend.dto.request.SignIn;
import com.ipas.backend.dto.request.SignUp;
import com.ipas.backend.dto.response.AuthResponse;
import com.ipas.backend.dto.response.ConfirmationResponse;
import com.ipas.backend.dto.response.SignupResponse;
import com.ipas.backend.exception.ExceptionGlobalHandler;
import com.ipas.backend.service.implementation.CognitoAuthServiceImplementation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.result.StatusResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BindingResult;

@ContextConfiguration(classes = {AuthController.class, ExceptionGlobalHandler.class})
@DisabledInAotMode
@ExtendWith(SpringExtension.class)
class AuthControllerTest {
    @Autowired
    private AuthController authController;

    @MockitoBean
    private CognitoAuthServiceImplementation cognitoAuthServiceImplementation;

    @Autowired
    private ExceptionGlobalHandler exceptionGlobalHandler;

    /**
     * Test {@link AuthController#signup(SignUp, BindingResult)}.
     *
     * <ul>
     *   <li>Then status four hundred.
     * </ul>
     *
     * <p>Method under test: {@link AuthController#signup(SignUp, BindingResult)}
     */
    @Test
    @DisplayName("Test signup(SignUp, BindingResult); then status four hundred")
    @Tag("MaintainedByDiffblue")
    void testSignup_thenStatusFourHundred() throws Exception {
        // Arrange
        when(cognitoAuthServiceImplementation.signup(Mockito.<SignUp>any()))
                .thenReturn(new SignupResponse(true, "User Sub"));
        MockHttpServletRequestBuilder contentTypeResult =
                MockMvcRequestBuilders.post("/auth/signup").contentType(MediaType.APPLICATION_JSON);

        ObjectMapper objectMapper = new ObjectMapper();
        MockHttpServletRequestBuilder requestBuilder =
                contentTypeResult.content(
                        objectMapper.writeValueAsString(new SignUp("", "iloveyou", "jane.doe@example.org", "+15551234567")));

        // Act and Assert
        MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(exceptionGlobalHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().is(400))
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[\"Name can't be empty\"]"));
    }

    /**
     * Test {@link AuthController#signup(SignUp, BindingResult)}.
     *
     * <ul>
     *   <li>Then status {@link StatusResultMatchers#isOk()}.
     * </ul>
     *
     * <p>Method under test: {@link AuthController#signup(SignUp, BindingResult)}
     */
    @Test
    @DisplayName("Test signup(SignUp, BindingResult); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testSignup_thenStatusIsOk() throws Exception {
        // Arrange
        when(cognitoAuthServiceImplementation.signup(Mockito.<SignUp>any()))
                .thenReturn(new SignupResponse(true, "User Sub"));
        MockHttpServletRequestBuilder contentTypeResult =
                MockMvcRequestBuilders.post("/auth/signup").contentType(MediaType.APPLICATION_JSON);

        ObjectMapper objectMapper = new ObjectMapper();
        MockHttpServletRequestBuilder requestBuilder =
                contentTypeResult.content(
                        objectMapper.writeValueAsString(
                                new SignUp("Name", "iloveyou", "jane.doe@example.org", "+15551234567")));

        // Act and Assert
        MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(exceptionGlobalHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(
                        MockMvcResultMatchers.content()
                                .string("{\"user_confirmed\":true,\"user_sub\":\"User Sub\"}"));
    }

    /**
     * Test {@link AuthController#confirmSignup(ConfirmSignup, BindingResult)}.
     *
     * <ul>
     *   <li>Then status four hundred.
     * </ul>
     *
     * <p>Method under test: {@link AuthController#confirmSignup(ConfirmSignup, BindingResult)}
     */
    @Test
    @DisplayName("Test confirmSignup(ConfirmSignup, BindingResult); then status four hundred")
    @Tag("MaintainedByDiffblue")
    void testConfirmSignup_thenStatusFourHundred() throws Exception {
        // Arrange
        when(cognitoAuthServiceImplementation.confirmSignup(Mockito.<ConfirmSignup>any()))
                .thenReturn(new ConfirmationResponse(true, "Status Text", 1));
        MockHttpServletRequestBuilder contentTypeResult =
                MockMvcRequestBuilders.post("/auth/confirm").contentType(MediaType.APPLICATION_JSON);

        ObjectMapper objectMapper = new ObjectMapper();
        MockHttpServletRequestBuilder requestBuilder =
                contentTypeResult.content(
                        objectMapper.writeValueAsString(new ConfirmSignup("U.U.U", "Confirmation Code")));

        // Act and Assert
        MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(exceptionGlobalHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().is(400))
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[\"Invalid email format\"]"));
    }

    /**
     * Test {@link AuthController#confirmSignup(ConfirmSignup, BindingResult)}.
     *
     * <ul>
     *   <li>Then status {@link StatusResultMatchers#isOk()}.
     * </ul>
     *
     * <p>Method under test: {@link AuthController#confirmSignup(ConfirmSignup, BindingResult)}
     */
    @Test
    @DisplayName("Test confirmSignup(ConfirmSignup, BindingResult); then status isOk()")
    void testConfirmSignup_thenStatusIsOk() throws Exception {
        // Arrange
        when(cognitoAuthServiceImplementation.confirmSignup(Mockito.<ConfirmSignup>any()))
                .thenReturn(new ConfirmationResponse(true, "Status Text", 1));
        MockHttpServletRequestBuilder contentTypeResult =
                MockMvcRequestBuilders.post("/auth/confirm").contentType(MediaType.APPLICATION_JSON);
        ObjectMapper objectMapper = new ObjectMapper();
        MockHttpServletRequestBuilder requestBuilder =
                contentTypeResult.content(
                        objectMapper.writeValueAsString(
                                new ConfirmSignup("jane.doe@example.org", "Confirmation Code")));

        // Act and Assert
        MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(exceptionGlobalHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(
                        MockMvcResultMatchers.content()
                                .string(
                                        "{\"is_successful\":true,\"status_text\":\"Status Text\",\"status_code\":1}"));
    }

    /**
     * Test {@link AuthController#signin(SignIn, BindingResult)}.
     *
     * <ul>
     *   <li>Then status four hundred.
     * </ul>
     *
     * <p>Method under test: {@link AuthController#signin(SignIn, BindingResult)}
     */
    @Test
    @DisplayName("Test signin(SignIn, BindingResult); then status four hundred")
    @Tag("MaintainedByDiffblue")
    void testSignin_thenStatusFourHundred() throws Exception {
        // Arrange
        when(cognitoAuthServiceImplementation.signin(Mockito.<SignIn>any()))
                .thenReturn(new AuthResponse("ABC123", "ABC123", "ABC123", 1));
        MockHttpServletRequestBuilder contentTypeResult =
                MockMvcRequestBuilders.post("/auth/signin").contentType(MediaType.APPLICATION_JSON);

        ObjectMapper objectMapper = new ObjectMapper();
        MockHttpServletRequestBuilder requestBuilder =
                contentTypeResult.content(objectMapper.writeValueAsString(new SignIn("U.U.U", "iloveyou")));

        // Act and Assert
        MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(exceptionGlobalHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().is(400))
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[\"Must be valid email\"]"));
    }

    /**
     * Test {@link AuthController#signin(SignIn, BindingResult)}.
     *
     * <ul>
     *   <li>Then status {@link StatusResultMatchers#isOk()}.
     * </ul>
     *
     * <p>Method under test: {@link AuthController#signin(SignIn, BindingResult)}
     */
    @Test
    @DisplayName("Test signin(SignIn, BindingResult); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testSignin_thenStatusIsOk() throws Exception {
        // Arrange
        when(cognitoAuthServiceImplementation.signin(Mockito.<SignIn>any()))
                .thenReturn(new AuthResponse("ABC123", "ABC123", "ABC123", 1));
        MockHttpServletRequestBuilder contentTypeResult =
                MockMvcRequestBuilders.post("/auth/signin").contentType(MediaType.APPLICATION_JSON);

        ObjectMapper objectMapper = new ObjectMapper();
        MockHttpServletRequestBuilder requestBuilder =
                contentTypeResult.content(
                        objectMapper.writeValueAsString(new SignIn("jane.doe@example.org", "iloveyou")));

        // Act and Assert
        MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(exceptionGlobalHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(
                        MockMvcResultMatchers.content()
                                .string(
                                        "{\"access_token\":\"ABC123\",\"id_token\":\"ABC123\",\"refresh_token\":\"ABC123\",\"expires_in\":1}"));
    }
}
