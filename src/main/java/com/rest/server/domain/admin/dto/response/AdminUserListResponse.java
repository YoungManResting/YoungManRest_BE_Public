package com.rest.server.domain.admin.dto.response;

import java.util.List;

public record AdminUserListResponse(List<AdminUserResponse> users) {
}
