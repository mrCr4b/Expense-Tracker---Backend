package com.expensetracker.api.services.impl;

import com.expensetracker.api.dtos.UserInfoDto;
import com.expensetracker.api.models.UserEntity;
import com.expensetracker.api.models.UserInfo;
import com.expensetracker.api.repositories.UserInfoRepository;
import com.expensetracker.api.repositories.UserRepository;
import com.expensetracker.api.services.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserInfoServiceImpl implements UserInfoService {
    private final UserInfoRepository userInfoRepository;
    private final UserRepository userRepository;

    @Autowired
    public UserInfoServiceImpl(UserInfoRepository userInfoRepository, UserRepository userRepository) {
        this.userInfoRepository = userInfoRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void createUserInfo(UserEntity userEntity) {
        UserInfo userInfo = new UserInfo();
        userInfo.setUser(userEntity);

        userInfoRepository.save(userInfo);
    }

    @Override
    public UserInfoDto findByUserId(int userId) {
        UserInfo userInfo = userInfoRepository.findById(userId).orElse(null);
        return mapToDto(userInfo);
    }

    @Override
    public UserInfoDto updateUserInfo(int userId, UserInfoDto userInfoDto) {
        UserInfo userInfo = userInfoRepository.findById(userId).orElse(null);
        if (userInfo != null) {
            userInfo.setEmail(userInfoDto.getEmail());
            userInfo.setWallet(userInfoDto.getWallet());
            userInfo.setPhoneNumber(userInfoDto.getPhoneNumber());

            UserInfo savedUserInfo = userInfoRepository.save(userInfo);
            return mapToDto(savedUserInfo);
        }

        return null;
    }

    public UserInfoDto mapToDto(UserInfo userInfo) {
        UserInfoDto userInfoDto = new UserInfoDto();
        userInfoDto.setEmail(userInfo.getEmail());
        userInfoDto.setWallet(userInfo.getWallet());
        userInfoDto.setPhoneNumber(userInfo.getPhoneNumber());

        return userInfoDto;
    }
}
