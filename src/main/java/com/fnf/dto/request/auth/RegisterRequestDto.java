package com.fnf.dto.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDto {

    @NotBlank(message = "Please enter first name")
    @Size(max = 50, message = "First name cannot exceeds 50 characters")
    private String firstName;

    @NotBlank(message = "Please enter last name")
    @Size(max = 50, message = "Last name cannot exceeds 50 characters")
    private String lastName;

    @NotBlank(message = "Please enter email id")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Please enter mobile number")
    @Pattern(
            regexp = "^[6-9]\\d{9}$",
            message = "Invalid mobile number"
    )
    private String mobileNumber;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 20, message = "Password must be between 8 and 20 characters")
    private String password;
}
