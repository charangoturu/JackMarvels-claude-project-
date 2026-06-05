package com.jackmarvels.backend.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Builder
public class UserResponseDTO {

    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String role;
    private boolean active;
    private boolean passwordChangeRequired;
    private LocalDateTime createdAt;
}
