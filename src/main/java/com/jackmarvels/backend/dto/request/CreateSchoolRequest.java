package com.jackmarvels.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class CreateSchoolRequest {

    @NotBlank(message = "School name is required")
    @Size(min = 2, max = 150, message = "School name must be between 2 and 150 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    private String email;

    @NotBlank(message = "Branch code is required")
    @Size(min = 2, max = 20, message = "Branch code must be between 2 and 20 characters")
    private String branchCode;

    @NotBlank(message = "Address is required")
    @Size(max = 300, message = "Address must not exceed 300 characters")
    private String address;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;

    @Pattern(regexp = "^[0-9]{6}$", message = "Pincode must be exactly 6 digits")
    private String pincode;

    @Size(max = 100, message = "Contact name must not exceed 100 characters")
    private String contactName;

    @Pattern(
            regexp = "^[0-9]{10,15}$",
            message = "Contact phone must be 10 to 15 digits"
    )
    private String contactPhone;

    @AssertTrue(message = "Status must be either 'active' or 'inactive'")
    public boolean isStatusValid() {                    // ← custom validator
        if (status == null) return true;                // null = optional field, allow it
        return status.equalsIgnoreCase("active")
                || status.equalsIgnoreCase("inactive");
    }

    private String status;

}
