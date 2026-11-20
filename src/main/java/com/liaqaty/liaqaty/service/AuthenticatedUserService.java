
package com.liaqaty.liaqaty.service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.liaqaty.liaqaty.entity.User;
import com.liaqaty.liaqaty.repository.UserRepository;

@Service
public class AuthenticatedUserService {

    private final UserRepository userRepository;

    public AuthenticatedUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Integer getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new IllegalStateException("No authenticated user found");
        }

        String email = auth.getName();
        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new IllegalStateException("Authenticated user not found");
        }

        return user.getUserId();
    }
}
