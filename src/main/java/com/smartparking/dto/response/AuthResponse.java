package com.smartparking.dto.response;

import com.smartparking.enums.Role;

import java.time.LocalDateTime;

public class AuthResponse {
    private final String accessToken;
    private final String tokenType;
    private final long expiresInSeconds;
    private final String username;
    private final String fullName;
    private final Role role;
    private final LocalDateTime issuedAt;
    private final LocalDateTime expiresAt;

    private AuthResponse(Builder b) {
        this.accessToken = b.accessToken;
        this.tokenType = b.tokenType;
        this.expiresInSeconds = b.expiresInSeconds;
        this.username = b.username;
        this.fullName = b.fullName;
        this.role = b.role;
        this.issuedAt = b.issuedAt;
        this.expiresAt = b.expiresAt;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresInSeconds() {
        return expiresInSeconds;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public Role getRole() {
        return role;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String accessToken, tokenType, username, fullName;
        private long expiresInSeconds;
        private Role role;
        private LocalDateTime issuedAt, expiresAt;

        public Builder accessToken(String v) {
            this.accessToken = v;
            return this;
        }

        public Builder tokenType(String v) {
            this.tokenType = v;
            return this;
        }

        public Builder expiresInSeconds(long v) {
            this.expiresInSeconds = v;
            return this;
        }

        public Builder username(String v) {
            this.username = v;
            return this;
        }

        public Builder fullName(String v) {
            this.fullName = v;
            return this;
        }

        public Builder role(Role v) {
            this.role = v;
            return this;
        }

        public Builder issuedAt(LocalDateTime v) {
            this.issuedAt = v;
            return this;
        }

        public Builder expiresAt(LocalDateTime v) {
            this.expiresAt = v;
            return this;
        }

        public AuthResponse build() {
            return new AuthResponse(this);
        }
    }
}
