package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
public class User implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    // 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    // 고유 필드
    private String username;
    private String email;
    private String password;
    private UUID profileId;

    public User(String username, String email, String password, UUID profileId) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
        this.username = username;
        this.email = email;
        this.password = password;
        this.profileId = profileId;
    }


    public void update(String username, String email, String password, UUID profileId) {
        boolean changed = false;

        if (username != null && !username.equals(this.username)) {
            this.username = username;
            changed = true;
        }
        if (email != null && !email.equals(this.email)) {
            this.email = email;
            changed = true;
        }
        if (password != null && !password.equals(this.password)) {
            this.password = password;
            changed = true;
        }
        if (profileId != null && !profileId.equals(this.profileId)) {
            this.profileId = profileId;
            changed = true;
        }

        if (changed) {
            this.updatedAt = Instant.now();
        }
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", profileId=" + profileId +
                '}';
    }
}


