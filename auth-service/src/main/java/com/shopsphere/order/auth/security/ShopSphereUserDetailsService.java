package com.shopsphere.order.auth.security;

import com.shopsphere.order.auth.entity.ShopUser;
import com.shopsphere.order.auth.repository.ShopUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShopSphereUserDetailsService implements UserDetailsService {
    private final ShopUserRepository users;

    public ShopSphereUserDetailsService(ShopUserRepository users){
        this.users = users;
    }


    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        ShopUser user = users.findByEmailIgnoreCase(email)
                .orElseThrow(()->new UsernameNotFoundException("User not found"));
        var authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .toList();

        return new ShopSphereUserDetails(user.getId(), user.getEmail(), user.getPassword(), authorities, user.isEnabled());
    }
}
