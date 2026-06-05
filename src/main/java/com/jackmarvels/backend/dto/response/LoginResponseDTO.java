package com.jackmarvels.backend.dto.response;

import lombok.*;

@Getter
@Builder
public class LoginResponseDTO {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
    private UserResponseDTO user;
}
