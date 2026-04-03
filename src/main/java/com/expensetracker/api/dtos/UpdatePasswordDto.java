package com.expensetracker.api.dtos;

import lombok.Data;

@Data
public class UpdatePasswordDto {
    private String oldPassword;
    private String newPassword;
    private String confirmPassword;
}
