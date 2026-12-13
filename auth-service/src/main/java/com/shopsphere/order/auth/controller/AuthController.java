package com.shopsphere.order.auth.controller;

import com.shopsphere.order.auth.dto.LoginRequest;
import com.shopsphere.order.auth.dto.LoginResponse;
import com.shopsphere.order.auth.dto.RegisterRequest;
import com.shopsphere.order.auth.dto.RegisterResponse;
import com.shopsphere.order.auth.service.AuthService;
import com.shopsphere.order.auth.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final RegistrationService registrationService;
    private final AuthService authService;

    public AuthController(RegistrationService registrationService, AuthService authService) {
        this.registrationService = registrationService;
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request){
        return  authService.login(request);
    }


    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request){
        return registrationService.register(request);
    }
}
