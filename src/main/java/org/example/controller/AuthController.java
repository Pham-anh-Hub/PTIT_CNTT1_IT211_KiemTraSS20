package org.example.controller;

import jakarta.validation.Valid;
import org.example.model.dto.request.UserLoginDTO;
import org.example.model.dto.request.UserRegisterDTO;
import org.example.model.entity.User;
import org.example.repository.UserRepository;
import org.example.security.jwt.JwtProvider;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    @Autowired
    private UserService userService;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserRegisterDTO userRegisterDTO) {
        return userService.register(userRegisterDTO);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody UserLoginDTO userLoginDTO) {
        return userService.login(userLoginDTO);
    }

    @PostMapping("/refreshToken")
    public ResponseEntity<?> getRefreshToken(
            @RequestBody String oldRefreshToken
    ){
        // Kiem tra refreshToken co hop le khong
        boolean validToken = jwtProvider.validateJwtToken(oldRefreshToken);
        if(validToken){
            // Hợp lệ -->  Trích xuất thông tin user từ token cũ, tạo ra một
            //Access Token mới và trả về cho client kèm HTTP Status 200 OK.
            User targetUser = userRepository.findByUsername(jwtProvider.getUsernameFromToken(oldRefreshToken)).orElse(null);
            String newAccessToken = jwtProvider.generateAccessToken(targetUser);
            return ResponseEntity.ok(newAccessToken);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Thông tin chưa hợp lệ, vui lòng kiểm tra lại");
    }



}
