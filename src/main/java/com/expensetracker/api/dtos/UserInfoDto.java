package com.expensetracker.api.dtos;

import lombok.Data;

@Data
public class UserInfoDto {
    private String email;
    private int wallet;
    private String phoneNumber;
}
