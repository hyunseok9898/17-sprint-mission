package com.sprint.mission.discodeit.dto.response;

import java.time.Instant;
import java.util.UUID;

// 비밀번호 없음, 온라인 여부 있음
public record UserDto(
        UUID id,
        Instant createdAt,
        Instant updatedAt,
        String username,
        String email,
        UUID profileId,
        boolean online
) {
}