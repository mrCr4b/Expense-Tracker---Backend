package com.expensetracker.api.services;


import com.expensetracker.api.dtos.UserInfoDto;
import com.expensetracker.api.models.UserEntity;

public interface UserInfoService {
    void createUserInfo(UserEntity userEntity);
    UserInfoDto findByUserId(int userId);
    UserInfoDto updateUserInfo(int userId, UserInfoDto userInfoDto);
}
