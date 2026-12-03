package com.example.senannonces.model;

public class ErrorResponse {
    private ErrorDetail error;

    public static class ErrorDetail {
        private String code;
        private String message;

        public String getCode() { return code; }
        public String getMessage() { return message; }
    }

    public ErrorDetail getError() { return error; }
}
