package com.home.recipe.common;

import lombok.Getter;

@Getter
public enum ResultCode {

    SUCCESS(200, "Operation successful"),
    ERROR(500, "System error"),

    // Client errors 4xx
    BAD_REQUEST(400, "Bad request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    NOT_FOUND(404, "Resource not found"),

    // Business errors 5xx
    USER_NOT_FOUND(1001, "User not found"),
    USER_ALREADY_EXISTS(1002, "User already exists"),
    PASSWORD_ERROR(1003, "Password error"),
    LOGIN_REQUIRED(1004, "Please login first"),

    RECIPE_NOT_FOUND(2001, "Recipe not found"),
    RECIPE_NOT_AVAILABLE(2002, "Recipe is not available"),

    ORDER_NOT_FOUND(3001, "Order not found"),
    ORDER_ITEM_EMPTY(3002, "Order items cannot be empty"),

    FILE_UPLOAD_ERROR(4001, "File upload failed"),
    FILE_TYPE_NOT_SUPPORTED(4002, "File type not supported"),
    FILE_SIZE_EXCEEDED(4003, "File size exceeded");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
