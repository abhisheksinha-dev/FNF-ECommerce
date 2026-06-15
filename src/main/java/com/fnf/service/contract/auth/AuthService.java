package com.fnf.service.contract.auth;

import com.fnf.dto.request.auth.LoginRequestDto;
import com.fnf.dto.request.auth.RegisterRequestDto;
import com.fnf.dto.response.auth.AuthResponseDto;
import com.fnf.dto.response.common.ApiResponse;

public interface AuthService {

    ApiResponse<AuthResponseDto> register(RegisterRequestDto requestDto);

    ApiResponse<AuthResponseDto> login(LoginRequestDto requestDto);

    ApiResponse<AuthResponseDto> refreshToken(String refreshToken);
}
