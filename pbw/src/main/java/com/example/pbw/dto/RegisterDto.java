package com.example.pbw.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterDto {

    @NotBlank(message = "Username tidak boleh kosong")
    @Size(min = 4, max = 30, message = "Username harus terdiri dari 4 - 30 karakter")
    private String username;

    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 4, max = 60, message = "Password minimal 4 karakter")
    private String password;

    @NotBlank(message = "Konfirmasi password tidak boleh kosong")
    private String confirmpassword;

    @NotBlank(message = "Nama lengkap tidak boleh kosong")
    @Size(min = 4, max = 50, message = "Nama harus terdiri dari 4 - 50 karakter")
    private String name;

    @NotBlank(message = "Role harus dipilih")
    private String role;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmpassword() { return confirmpassword; }
    public void setConfirmpassword(String confirmpassword) { this.confirmpassword = confirmpassword; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}