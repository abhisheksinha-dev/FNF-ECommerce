package com.fnf.security.jwt;

import com.fnf.entity.auth.User;

public interface JwtService {

    String generateAccessToken(User user);

    String generateRefreshToken(User user);

    String extractUserId(String token);

    boolean isTokenValid(String token);

}
