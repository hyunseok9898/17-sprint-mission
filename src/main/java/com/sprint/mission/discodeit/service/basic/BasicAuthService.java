package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.request.LoginRequest;
import com.sprint.mission.discodeit.dto.response.UserDto;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
@RequiredArgsConstructor
public class BasicAuthService implements AuthService {
    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;

    @Override
    public UserDto login(LoginRequest loginRequest) {
        // username으로 User 찾기
        User user = userRepository.findByUsername(loginRequest.username())
                .orElseThrow(() -> new IllegalArgumentException("username 또는 password가 올바르지 않습니다."));

        // 비밀번호 비교
        if (!user.getPassword().equals(loginRequest.password())) {
            throw new IllegalArgumentException("username 또는 password가 올바르지 않습니다.");
        }

        // UserDto로 바꿔서 돌려주기
        Optional<UserStatus> userStatus = userStatusRepository.findByUserId(user.getId());
        boolean online = userStatus.isPresent() && userStatus.get().isOnline();
        return UserDto.from(user, online);
    }
}
