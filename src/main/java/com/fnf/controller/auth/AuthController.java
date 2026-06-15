package com.fnf.controller.auth;

import com.fnf.dto.request.auth.LoginRequestDto;
import com.fnf.dto.request.auth.RegisterRequestDto;
import com.fnf.dto.response.auth.AuthResponseDto;
import com.fnf.dto.response.common.ApiResponse;
import com.fnf.service.contract.auth.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuthResponseDto> register(@Valid @RequestBody RegisterRequestDto requestDto) {
        return authService.register(requestDto);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto requestDto) {
        return authService.login(requestDto);
    }
}
