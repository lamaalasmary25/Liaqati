package com.liaqaty.liaqaty.service;

import com.liaqaty.liaqaty.entity.User;
import com.liaqaty.liaqaty.entity.Role;
import com.liaqaty.liaqaty.repository.UserRepository;
import com.liaqaty.liaqaty.repository.RoleRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void saveUser(User user) {
        List<String> errors = new ArrayList<>();

        if (user.getAge() == null || user.getAge() < 10) {
            errors.add("Age cannot be less than 10!");
        }

        if (user.getWeight() == null || user.getWeight().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Weight must be greater than zero!");
        }

        if (user.getHeight() == null || user.getHeight().doubleValue() <= 0) {
            errors.add("Height must be greater than zero!");
        }

        if (userRepository.findByEmail(user.getEmail()) != null) {
            errors.add("Email is already registered!");
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" | ", errors));
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Role role = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException(
                        "ROLE_USER is missing. Check that data.sql ran successfully."));
        user.setRoles(Collections.singletonList(role));
        userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("Invalid email or password.");
        }

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (user.getRoles() != null) {
            for (Role role : user.getRoles()) {
                authorities.add(new SimpleGrantedAuthority(role.getName()));
            }
        }
        if (authorities.isEmpty()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                authorities
        );
    }
}
