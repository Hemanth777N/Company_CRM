package com.companycrm.util;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseEntity<T> {

    private int code;

    private String message;

    private T data;

    @Builder.Default
    private long timestamp = System.currentTimeMillis();

    public static <T> ResponseEntity<T> success(T data) {
        return ResponseEntity.<T>builder()
                .code(200)
                .message("Success")
                .data(data)
                .build();
    }

    public static <T> ResponseEntity<T> success(String message, T data) {
        return ResponseEntity.<T>builder()
                .code(200)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ResponseEntity<T> created(String message, T data) {
        return ResponseEntity.<T>builder()
                .code(201)
                .message(message)
                .data(data)
                .build();
    }

    public static ResponseEntity<Void> noContent() {
        return ResponseEntity.<Void>builder()
                .code(204)
                .message("No Content")
                .build();
    }

    public static <T> ResponseEntity<T> error(int code, String message) {
        return ResponseEntity.<T>builder()
                .code(code)
                .message(message)
                .build();
    }
}

