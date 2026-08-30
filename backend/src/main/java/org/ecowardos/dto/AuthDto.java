package org.ecowardos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.ecowardos.entity.Role;
import org.ecowardos.entity.User;

import java.util.UUID;

public class AuthDto {

    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Invalid email format")
            String email,

            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Invalid email format")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, message = "Password must be at least 6 characters")
            String password,

            @NotBlank(message = "Full name is required")
            String fullName,

            Role role,
            String phone,
            String organization
    ) {}

    public record AuthResponse(
            String token,
            String tokenType,
            UserDto user
    ) {
        public AuthResponse(String token, UserDto user) {
            this(token, "Bearer", user);
        }
    }

    public record UserDto(
            UUID id,
            String email,
            String fullName,
            Role role,
            Integer ecoScore,
            String phone,
            String organization
    ) {
        public static UserDto fromEntity(User user) {
            if (user == null) return null;
            return new UserDto(
                    user.getId(),
                    user.getEmail(),
                    user.getFullName(),
                    user.getRole(),
                    user.getEcoScore(),
                    user.getPhone(),
                    user.getOrganization()
            );
        }
    }
}
