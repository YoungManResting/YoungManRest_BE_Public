package com.rest.server.domain.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.admin.exception.AdminErrorCode;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminAccessService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public void requireAdmin(Long userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(AdminErrorCode.FORBIDDEN));
        if (!user.isAdmin()) {
            throw new RestApiException(AdminErrorCode.FORBIDDEN);
        }
    }
}
