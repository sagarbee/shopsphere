package com.shopsphere.order.auth.config;

import com.shopsphere.order.auth.entity.Role;
import com.shopsphere.order.auth.entity.ShopUser;
import com.shopsphere.order.auth.repository.RoleRepository;
import com.shopsphere.order.auth.repository.ShopUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(RoleRepository roles, ShopUserRepository user, PasswordEncoder encoder,
                                @Value("${app.admin.email}") String adminEmail,
                                @Value("${app.admin.password}")String adminPassword){
        return args -> {
            roles.findByName("ROLE_CUSTOMER").orElseGet(()->
                    roles.save(new Role("ROLE_CUSTOMER")));

            Role adminRole = roles.findByName("ROLE_ADMIN").orElseGet(() ->roles.save(new Role("ROLE_ADMIN")));

            if (!user.existsByEmailIgnoreCase(adminEmail)){
                ShopUser admin = new ShopUser(adminEmail,encoder.encode(adminPassword));
                admin.addRole(adminRole);
                user.save(admin);
            }
        };
    }

}
