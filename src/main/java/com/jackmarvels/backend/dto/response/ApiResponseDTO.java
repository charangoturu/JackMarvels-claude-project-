package com.jackmarvels.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)  // ← hides null fields from JSON

public class ApiResponseDTO<T> {

    private final boolean success;
    private final String message;
    private final T data;
    private final String errorCode;

    @Builder.Default
    private final LocalDateTime timestamp = LocalDateTime.now();

    // ─── Static factory methods ────────────────────────────

    public static <T> ApiResponseDTO<T> success(String message, T data) {
        return ApiResponseDTO.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponseDTO<T> error(String message, String errorCode) {
        return ApiResponseDTO.<T>builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .build();
    }


}
