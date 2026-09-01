package com.rest.server.domain.studygroup.workspace.service;

import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeAnalysisUsageResponse;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SourceCodeAnalysisUsageService {

    private static final int DAILY_LIMIT = 30;
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final JdbcTemplate jdbcTemplate;

    @Transactional(readOnly = true)
    public SourceCodeAnalysisUsageResponse getUsage(Long userId) {
        int used = usageCount(userId, LocalDate.now(SEOUL));
        return new SourceCodeAnalysisUsageResponse(Math.max(0, DAILY_LIMIT - used), DAILY_LIMIT);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public long reserve(Long userId, Long sourceCodeId) {
        LocalDate usageDate = LocalDate.now(SEOUL);
        jdbcTemplate.query(
                "select pg_advisory_xact_lock(?)",
                statement -> statement.setLong(1, userId),
                resultSet -> null);
        if (usageCount(userId, usageDate) >= DAILY_LIMIT) {
            throw new RestApiException(StudyGroupErrorCode.SOURCE_CODE_ANALYSIS_DAILY_LIMIT);
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    insert into source_code_analysis_usage
                        (user_id, source_code_id, usage_date, model)
                    values (?, ?, ?, ?)
                    """, new String[] { "source_code_analysis_usage_id" });
            statement.setLong(1, userId);
            statement.setLong(2, sourceCodeId);
            statement.setObject(3, usageDate);
            statement.setString(4, SourceCodeAnalysisAiClient.MODEL);
            return statement;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(long usageId, SourceCodeAnalysisAiClient.TokenUsage usage) {
        jdbcTemplate.update("""
                update source_code_analysis_usage
                set prompt_tokens = ?, completion_tokens = ?, total_tokens = ?,
                    succeeded = true, completed_at = current_timestamp
                where source_code_analysis_usage_id = ?
                """, usage.promptTokens(), usage.completionTokens(), usage.totalTokens(), usageId);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(long usageId) {
        jdbcTemplate.update("""
                update source_code_analysis_usage
                set completed_at = current_timestamp
                where source_code_analysis_usage_id = ?
                """, usageId);
    }

    private int usageCount(Long userId, LocalDate usageDate) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from source_code_analysis_usage where user_id = ? and usage_date = ?",
                Integer.class,
                userId,
                usageDate);
        return count == null ? 0 : count;
    }
}
