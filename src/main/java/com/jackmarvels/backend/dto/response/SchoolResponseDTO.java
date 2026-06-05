package com.jackmarvels.backend.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Builder
public class SchoolResponseDTO {

    private Long id;
    private String schoolCode;
    private String schoolName;
    private String email;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String contactName;
    private String contactPhone;
    private String status;
    private String createdByRole;
    private LocalDateTime createdAt;
}
