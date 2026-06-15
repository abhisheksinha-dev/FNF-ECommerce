package com.fnf.service.impl.auth;

import com.fnf.dto.request.auth.LoginRequestDto;
import com.fnf.dto.request.auth.RegisterRequestDto;
import com.fnf.dto.response.auth.AuthResponseDto;
import com.fnf.dto.response.common.ApiResponse;
import com.fnf.entity.auth.Role;
import com.fnf.entity.auth.User;
import com.fnf.enums.ErrorCode;
import com.fnf.enums.RoleType;
import com.fnf.exception.ApplicationException;
import com.fnf.repository.auth.RoleRepository;
import com.fnf.repository.auth.UserRepository;
import com.fnf.security.jwt.JwtService;
import com.fnf.service.contract.auth.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public ApiResponse<AuthResponseDto> register(RegisterRequestDto requestDto) {

        if (userRepository.existsByEmail(requestDto.getEmail())) {
            throw new ApplicationException(
                    ErrorCode.DUPLICATE_RESOURCE,
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        if (userRepository.existsByMobileNumber(requestDto.getMobileNumber())) {
            throw new ApplicationException(
                    ErrorCode.DUPLICATE_RESOURCE,
                    HttpStatus.CONFLICT,
                    "Mobile number already exists"
            );
        }

        Role customerRole = roleRepository.findByName(RoleType.CUSTOMER)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        HttpStatus.NOT_FOUND,
                        "Customer role not found")
                );

        User user = User.builder()
                .firstName(requestDto.getFirstName())
                .lastName(requestDto.getLastName())
                .email(requestDto.getEmail())
                .mobileNumber(requestDto.getMobileNumber())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .role(customerRole)
                .build();

        User savedUser = userRepository.save(user);

        AuthResponseDto response = AuthResponseDto.builder()
                .role(customerRole.getName().name())
                .build();

        return new ApiResponse<>(HttpStatus.CREATED, "Customer registered successfully", response);
    }

    @Override
    public ApiResponse<AuthResponseDto> login(LoginRequestDto requestDto) {

        String username = requestDto.getUsername();

        User user = userRepository.findByEmailOrMobileNumber(username, username)
                .orElseThrow( this::invalidCredentialsException);

        if (!user.getIsActive() || user.getIsDeleted()) {
            throw new ApplicationException(
                    ErrorCode.UNAUTHORIZED,
                    HttpStatus.UNAUTHORIZED,
                    "Account is inactive"
            );
        }

        if (!passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            throw invalidCredentialsException();
        }

        String accessToken = jwtService.generateAccessToken(user);
        log.info("access token {}", accessToken);
        String refreshToken = jwtService.generateRefreshToken(user);
        log.info("refresh token {}", refreshToken);

        AuthResponseDto response = AuthResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .role(user.getRole().getName().name())
                .build();

        return new ApiResponse<>(HttpStatus.OK, "Login successful", response);
    }

    private ApplicationException invalidCredentialsException() {
        return new ApplicationException(
                ErrorCode.UNAUTHORIZED,
                HttpStatus.UNAUTHORIZED,
                "Invalid credentials"
        );
    }

    @Override
    public ApiResponse<AuthResponseDto> refreshToken(String refreshToken) {
        return null;
    }
}
