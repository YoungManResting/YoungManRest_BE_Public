package com.rest.server.domain.user.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.user.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByIdAndDeletedAtIsNull(Long id);

    List<User> findByNicknameAndDeletedAtIsNull(String nickname);

    boolean existsByNicknameIgnoreCaseAndDeletedAtIsNull(String nickname);

    boolean existsByNicknameIgnoreCaseAndDeletedAtIsNullAndIdNot(String nickname, Long userId);

    List<User> findByDeletedAtIsNullOrderByIdDesc();

    long countByDeletedAtIsNull();

    long countByDeletedAtIsNullAndCreatedAtGreaterThanEqual(Instant from);

    long countByDeletedAtIsNullAndLastActiveAtGreaterThanEqual(Instant from);

    /** 활동 시각은 마지막 기록이 충분히 오래된 경우에만 갱신해 요청마다 쓰기가 발생하지 않게 한다. */
    @Modifying
    @Query("""
            update User user
            set user.lastActiveAt = :now
            where user.id = :userId
              and user.deletedAt is null
              and (user.lastActiveAt is null or user.lastActiveAt < :staleBefore)
            """)
    int recordActivity(
            @Param("userId") Long userId,
            @Param("now") Instant now,
            @Param("staleBefore") Instant staleBefore);
}
