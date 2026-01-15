package com.yush.mycloset.auth.application;

import com.yush.mycloset.auth.dto.request.LoginRequest;
import com.yush.mycloset.auth.dto.response.TokenResponse;
import com.yush.mycloset.global.exception.BusinessException;
import com.yush.mycloset.global.exception.ErrorCode;
import com.yush.mycloset.global.security.JwtProvider;
import com.yush.mycloset.user.domain.User;
import com.yush.mycloset.user.infrastructure.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_NOT_MATCH);
        }

        String accessToken = jwtProvider.createToken(user.getId(), user.getEmail());

        return new TokenResponse(accessToken);
    }

    
}
