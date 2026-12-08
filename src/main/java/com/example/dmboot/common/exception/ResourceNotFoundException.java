package com.example.dmboot.common.exception;

/** 资源不存在 -> 404（GlobalExceptionHandler 统一转 Result）。 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
