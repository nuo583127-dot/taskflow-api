package com.chennuo.taskflow.service;

import com.chennuo.taskflow.dto.AuthResponse;
import com.chennuo.taskflow.dto.LoginRequest;
import com.chennuo.taskflow.dto.RegisterRequest;
import com.chennuo.taskflow.dto.UserResponse;
import com.chennuo.taskflow.entity.AppUser;
import com.chennuo.taskflow.exception.InvalidCredentialsException;
import com.chennuo.taskflow.exception.UsernameAlreadyExistsException;
import com.chennuo.taskflow.security.CurrentUserService;
import com.chennuo.taskflow.security.JwtService;
import com.chennuo.taskflow.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;

    public AuthService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CurrentUserService currentUserService
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.currentUserService = currentUserService;
    }

    public AuthResponse register(RegisterRequest request) {
        String username = normalizeUsername(request.username());
        if (appUserRepository.existsByUsernameIgnoreCase(username)) {
            throw new UsernameAlreadyExistsException();
        }

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName().trim());
        return toAuthResponse(appUserRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String username = normalizeUsername(request.username());
        AppUser user = appUserRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return toAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse me() {
        return toUserResponse(currentUserService.requireCurrentUser());
    }

    private AuthResponse toAuthResponse(AppUser user) {
        return new AuthResponse(
                jwtService.generateToken(user),
                "Bearer",
                user.getId(),
                user.getUsername(),
                user.getDisplayName()
        );
    }

    private UserResponse toUserResponse(AppUser user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getDisplayName());
    }

    private String normalizeUsername(String username) {
        return username.trim().toLowerCase();
    }
}
