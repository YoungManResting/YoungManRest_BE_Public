package com.rest.server.domain.aicompetency.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.rest.server.domain.aicompetency.entity.AiCompetencyActor;
import com.rest.server.domain.aicompetency.repository.AiCompetencyActorRepository;
import com.rest.server.domain.aicompetency.dto.response.AiCommunitySnapshot.Viewer;
import com.rest.server.domain.aicompetency.exception.AiCompetencyErrorCode;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AiCommunityIdentityService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final AiCompetencyActorRepository actors;
    private final UserRepository users;

    public record Identity(Long actorId, Viewer viewer, String newGuestToken) {}

    @Transactional
    public Identity resolve(Long userId, String guestToken) {
        if (userId != null) {
            var user = users.findByIdAndDeletedAtIsNull(userId)
                    .orElseThrow(() -> new RestApiException(AiCompetencyErrorCode.UNAUTHENTICATED));
            actors.insertUserActor(UUID.randomUUID(), userId, RANDOM.nextInt(50) + 1);
            var actor = actors.findByUserId(userId).orElseThrow();
            return identity(actor, user.getNickname(), null);
        }
        if (guestToken != null && guestToken.matches("[A-Za-z0-9_-]{43}")) {
            var actor = actors.findByGuestTokenHash(hash(guestToken));
            if (actor.isPresent() && actor.get().getGuestExpiresAt().isAfter(Instant.now())) {
                return identity(actor.get(), "쉬었음청년" + actor.get().getId(), null);
            }
        }
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        var actor = actors.saveAndFlush(AiCompetencyActor.create(
                null, hash(token), Instant.now().plus(Duration.ofDays(365)), RANDOM.nextInt(50) + 1));
        return identity(actor, "쉬었음청년" + actor.getId(), token);
    }

    private Identity identity(AiCompetencyActor actor, String name, String token) {
        return new Identity(actor.getId(),
                new Viewer(actor.getActorKey(), name, actor.getUserId() != null, actor.getAvatarNumber()), token);
    }

    private String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}

