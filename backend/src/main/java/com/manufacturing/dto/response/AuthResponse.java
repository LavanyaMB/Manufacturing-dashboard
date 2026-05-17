package com.manufacturing.dto.response;
import com.manufacturing.enums.Role;
import lombok.*;
@Data @Builder
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
}
