package com.expensetracker.api.controllers;


import com.expensetracker.api.dtos.CategoryDto;
import com.expensetracker.api.dtos.UserInfoDto;
import com.expensetracker.api.security.CustomUserDetails;
import com.expensetracker.api.services.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-info/")
public class UserInfoController {
    private UserInfoService userInfoService;

    @Autowired
    public UserInfoController(UserInfoService userInfoService) {
        this.userInfoService = userInfoService;
    }

    @GetMapping("about")
    public ResponseEntity<UserInfoDto> getUserInfoByUserId(Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(userInfoService.findByUserId(user.getId()));
    }

    @PutMapping("update")
    public ResponseEntity<UserInfoDto> updateCategory(@RequestBody UserInfoDto userInfoDto, Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return new ResponseEntity<>(userInfoService.updateUserInfo(user.getId(), userInfoDto), HttpStatus.OK);
    }

}
