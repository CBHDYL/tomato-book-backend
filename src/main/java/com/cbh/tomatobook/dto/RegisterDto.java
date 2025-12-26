package com.cbh.tomatobook.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDto {
    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password length must be at least 6 characters")
    private String password;
    @Email(message = "Email format incorrect")
    private String email;

    @Pattern(regexp = "^\\d{10,15}$", message = "Phone format incorrect")
    private String phone;

    private Integer gender;

}
