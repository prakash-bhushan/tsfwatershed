package com.tatasteel.tsfwatershed.API;

public class LoginResponse {
    private boolean success;
    private String token; // or whatever fields the API returns
    private String message;

    public boolean isSuccess() {
        return success;
    }

    public String getToken() {
        return token;
    }

    public String getMessage() {
        return message;
    }
}

