package com.example.backend.service;

import com.example.backend.dto.LoginRequest;
import com.example.backend.dto.LoginResponse;
import com.example.backend.entity.User;
import com.example.backend.exception.AuthException;
import com.example.backend.mapper.UserMapper;
import com.example.backend.security.CustomUserDetails;
import com.example.backend.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserService userService;

    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            String accessToken = tokenProvider.generateAccessToken(authentication);
            String refreshToken = tokenProvider.generateRefreshToken(request.getUsername());
            
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            
            return new LoginResponse(
                    accessToken,
                    refreshToken,
                    "Bearer",
                    tokenProvider.getExpiration() / 1000,
                    new LoginResponse.UserInfo(
                            userDetails.getId(),
                            userDetails.getUsername(),
                            userDetails.getEmail(),
                            userDetails.getAuthorities().stream()
                                    .map(auth -> auth.getAuthority().replace("ROLE_", ""))
                                    .collect(Collectors.toList())
                    )
            );
        } catch (Exception e) {
            throw new AuthException("用户名或密码错误");
        }
    }

    public LoginResponse refreshToken(String refreshToken) {
        if (!tokenProvider.validateToken(refreshToken)) {
            throw new AuthException("刷新令牌无效或已过期");
        }
        
        String username = tokenProvider.getUsernameFromToken(refreshToken);
        User user = userService.getUserByUsername(username);
        if (user == null) {
            throw new AuthException("用户不存在");
        }
        
        if (!user.getEnabled()) {
            throw new AuthException("用户已被禁用");
        }
        
        String newAccessToken = tokenProvider.generateAccessToken(username);
        String newRefreshToken = tokenProvider.generateRefreshToken(username);
        
        CustomUserDetails userDetails = new CustomUserDetails(user);
        
        return new LoginResponse(
                newAccessToken,
                newRefreshToken,
                "Bearer",
                tokenProvider.getExpiration() / 1000,
                new LoginResponse.UserInfo(
                        userDetails.getId(),
                        userDetails.getUsername(),
                        userDetails.getEmail(),
                        userDetails.getAuthorities().stream()
                                .map(auth -> auth.getAuthority().replace("ROLE_", ""))
                                .collect(Collectors.toList())
                )
        );
    }
}
