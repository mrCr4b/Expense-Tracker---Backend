package com.expensetracker.api.controllers;

import com.expensetracker.api.dtos.AuthResponseDto;
import com.expensetracker.api.dtos.LoginDto;
import com.expensetracker.api.dtos.RegisterDto;
import com.expensetracker.api.dtos.UpdatePasswordDto;
import com.expensetracker.api.models.Role;
import com.expensetracker.api.models.UserEntity;
import com.expensetracker.api.repositories.RoleRepository;
import com.expensetracker.api.repositories.UserRepository;
import com.expensetracker.api.security.CustomUserDetails;
import com.expensetracker.api.security.JWTGenerator;
import com.expensetracker.api.services.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@RestController
@RequestMapping("/api/auth/")
public class AuthController {
    private AuthenticationManager authenticationManager;
    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private PasswordEncoder passwordEncoder;
    private JWTGenerator jwtGenerator;
    private UserInfoService userInfoService;

    @Autowired
    public AuthController(AuthenticationManager authenticationManager, UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, JWTGenerator jwtGenerator, UserInfoService userInfoService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtGenerator = jwtGenerator;
        this.userInfoService = userInfoService;
    }

    @PostMapping("login")
    public ResponseEntity<AuthResponseDto> login(@RequestBody LoginDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDto.getUsername(),
                        loginDto.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtGenerator.generateToken(authentication);
        return new ResponseEntity<>(new AuthResponseDto(token), HttpStatus.OK);
    }

    @PostMapping("register")
    public ResponseEntity<String> register(@RequestBody RegisterDto registerDto) {
        if (userRepository.existsByUsername(registerDto.getUsername())) {
            return new ResponseEntity<>("Username is taken!", HttpStatus.BAD_REQUEST);
        }

        UserEntity user = new UserEntity();
        user.setUsername(registerDto.getUsername());
        user.setPassword(passwordEncoder.encode((registerDto.getPassword())));

        Role roles = roleRepository.findByName("USER").get();
        user.setRoles(Collections.singletonList(roles));

        userRepository.save(user);

        userInfoService.createUserInfo(user);

        return new ResponseEntity<>("User registered success!", HttpStatus.OK);
    }

    @PutMapping("update_password")
    public ResponseEntity<String> updatePassword(Authentication authentication, @RequestBody UpdatePasswordDto updatePasswordDto) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        UserEntity currentUser = userRepository.findById(user.getId());

//        if (!passwordEncoder.encode(updatePasswordDto.getOldPassword()).equals(currentUser.getPassword())) {
//            return new ResponseEntity<>("Old Password doesn't match!", HttpStatus.BAD_REQUEST);
//        }
        if (!passwordEncoder.matches(
                updatePasswordDto.getOldPassword(),
                currentUser.getPassword()
        )) {
            return new ResponseEntity<>("Old Password doesn't match!", HttpStatus.BAD_REQUEST);
        }

        currentUser.setPassword(passwordEncoder.encode(updatePasswordDto.getNewPassword()));

        userRepository.save(currentUser);

        return new ResponseEntity<>("Password changed successfully!", HttpStatus.OK);
    }
}
