package com.bulletinboard.core.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("token_type")
    private String tokenType = "Bearer";

    @JsonProperty("expires_in")
    private Long expiresIn;

    private Long id;
    private String name;
    private String email;
    private String role;

    public AuthResponse(String accessToken, Long expiresIn, Long id, String name, String email, String role) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }
}