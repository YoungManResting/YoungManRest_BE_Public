package com.rest.server.domain.whatis.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWhatIsTopicRequest(@NotBlank @Size(max = 300) String topic) {}
