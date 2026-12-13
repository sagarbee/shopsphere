package com.shopsphere.order.auth.service;

import com.shopsphere.order.auth.dto.LoginRequest;
import com.shopsphere.order.auth.dto.LoginResponse;
import com.shopsphere.order.auth.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(),request.password()));
        String token = jwtService.generateToken(authentication.getName(),authentication.getAuthorities());
        return new LoginResponse(token,"Bearer");
    }
}
