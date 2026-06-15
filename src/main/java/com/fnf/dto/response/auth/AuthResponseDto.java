package com.fnf.dto.response.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponseDto {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private String role;
}
