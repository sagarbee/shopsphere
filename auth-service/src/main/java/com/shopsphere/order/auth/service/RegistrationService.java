package com.shopsphere.order.auth.service;

import com.shopsphere.order.auth.dto.RegisterRequest;
import com.shopsphere.order.auth.dto.RegisterResponse;
import com.shopsphere.order.auth.entity.Role;
import com.shopsphere.order.auth.entity.ShopUser;
import com.shopsphere.order.auth.repository.RoleRepository;
import com.shopsphere.order.auth.repository.ShopUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RegistrationService {

    private final ShopUserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(ShopUserRepository users, RoleRepository roles, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request){
        String email = request.email().trim();
        if(users.existsByEmailIgnoreCase(email)){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Email is already registered");
        }

        Role customerRole = roles.findByName("ROLE_CUSTOMER")
                .orElseThrow(()-> new IllegalStateException("ROLE_CUSTOMER has not been configured"));
        ShopUser user = new ShopUser(email,passwordEncoder.encode(request.password()));
        user.addRole(customerRole);
        ShopUser saved = users.save(user);
        return new RegisterResponse(saved.getId(),saved.getEmail(),"Registration successful");
    }
}
