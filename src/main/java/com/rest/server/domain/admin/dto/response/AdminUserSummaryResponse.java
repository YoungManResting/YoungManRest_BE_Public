package com.rest.server.domain.admin.dto.response;

public record AdminUserSummaryResponse(
        long totalUsers,
        long todaySignups,
        long todayActiveUsers) {
}
