package com.expensetracker.api.dtos;

import lombok.Data;

@Data
public class RegisterDto {
    private String username;
    private String password;
}