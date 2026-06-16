package com.gei.saccounty.dto;

public class AuthDtos {

    public static class LoginRequest {
        public String username;
        public String password;
    }

    public static class RegisterRequest {
        public String email;
        public String password;
    }

    public static class LoginResponse {
        public boolean session;
        public String message;

        public LoginResponse(boolean session, String message) { this.session = session; this.message = message; }
    }

    public static class RequestReset {
        public String email;
    }

    public static class ResetPasswordRequest {
        public String token;
        public String newPassword;
    }
}
