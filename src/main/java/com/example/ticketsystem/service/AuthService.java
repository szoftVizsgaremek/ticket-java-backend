package com.example.ticketsystem.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.ticketsystem.dto.response.UserResponse;
import com.example.ticketsystem.exception.ForbiddenException;
import com.example.ticketsystem.exception.UnauthorizedException;
import com.example.ticketsystem.model.Roles;
import com.example.ticketsystem.model.User;
import com.example.ticketsystem.policy.PasswordPolicy;
import com.example.ticketsystem.repository.UserRepository;

@Service 
public class AuthService {

    public record LoginResult(String token, UserResponse user) {}

    private final UserRepository userRepository;
    private final UserService userService;
    private final SessionStore sessionStore;
    private final PasswordPolicy passwordPolicy;

    public AuthService(UserRepository userRepository, UserService userService, SessionStore sessionStore, PasswordPolicy passwordPolicy) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.sessionStore = sessionStore;
        this.passwordPolicy = passwordPolicy;
    }

    public User requireUser(String token) {
        if (token == null) {
            throw new UnauthorizedException("Not authenticated");
        }

        Long id = sessionStore.resolve(token);

        if (id == null) {
            throw new UnauthorizedException("Not authenticated");
        }
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UnauthorizedException("Not authenticated"));

        if (!user.isActive()) {
            sessionStore.invalidate(token);
            throw new UnauthorizedException("Not authenticated");
        }

        return user;
    }

    public User requireAdmin(String token) {
        User user = requireUser(token);
        if (!Roles.isAdminOrAbove(user.getRole())) {
            throw new ForbiddenException("Forbidden");
        }
        return user;
    }
    public User requireSuperAdmin(String token) {
        User user = requireUser(token);
        if (!Roles.SUPERADMIN.equals(user.getRole())) {
            throw new ForbiddenException("Forbidden");
        }
        return user;
    }

    public UserResponse resolveUser(String token) {
        User user = requireUser(token);
        return userService.toResponse(user);
    }

    public LoginResult login(String username, String password){
        Optional<User> userOptional = userRepository.findByUsername(username);
        if(userOptional.isEmpty()) {
            throw new UnauthorizedException("Invalid username or password");
        }
        User user = userOptional.get();
        if(!user.isActive()){
            throw new UnauthorizedException("Invalid username or password");
        }
        if(!passwordPolicy.matches(password, user.getHash())) {
            throw new UnauthorizedException("Invalid username or password");
        }
        return new LoginResult(sessionStore.create(user.getId()),userService.toResponse(user));
    }

    public void logout(String token){
        sessionStore.invalidate(token);
    }
}
