package org.ecowardos.service;

import org.ecowardos.dto.AuthDto;
import org.ecowardos.entity.Role;
import org.ecowardos.entity.User;
import org.ecowardos.repository.UserRepository;
import org.ecowardos.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthDto.AuthResponse register(AuthDto.RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("An account with email " + request.email() + " already exists.");
        }

        Role role = request.role() != null ? request.role() : Role.ROLE_CITIZEN;
        User user = new User(
                request.email(),
                passwordEncoder.encode(request.password()),
                request.fullName(),
                role
        );
        user.setPhone(request.phone());
        user.setOrganization(request.organization());

        user = userRepository.save(user);
        String token = jwtService.generateToken(user);

        return new AuthDto.AuthResponse(token, AuthDto.UserDto.fromEntity(user));
    }

    public AuthDto.AuthResponse login(AuthDto.LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials."));

        String token = jwtService.generateToken(user);
        return new AuthDto.AuthResponse(token, AuthDto.UserDto.fromEntity(user));
    }

    public User getCurrentAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }

        String email = auth.getName();
        return userRepository.findByEmail(email).orElse(null);
    }
}
