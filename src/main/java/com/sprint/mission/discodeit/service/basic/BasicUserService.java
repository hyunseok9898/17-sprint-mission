package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.request.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.request.UserCreateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicUserService implements UserService {
    private final UserRepository userRepository;
    private final BinaryContentRepository binaryContentRepository;
    private final UserStatusRepository userStatusRepository;

    @Override
    // 이전 코드
//    public User create(String username, String email, String password) {
//        User user = new User(username, email, password, null);
//        return userRepository.save(user);
//    }
    public User create(UserCreateRequest userCreateRequest,
                       Optional<BinaryContentCreateRequest> profileCreateRequest) {
        String username = userCreateRequest.username();
        String email = userCreateRequest.email();

        // 중복 검사 (저장보다 먼저)
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("이미 사용 중인 username입니다: " + username);
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("이미 사용 중인 email입니다: " + email);
        }

        // 프로필 이미지 저장 (있을 때만)
        UUID profileId = null;
        if (profileCreateRequest.isPresent()) {
            BinaryContentCreateRequest profile = profileCreateRequest.get();
            BinaryContent binaryContent = new BinaryContent(
                    profile.fileName(), profile.contentType(), profile.bytes());
            profileId = binaryContentRepository.save(binaryContent).getId();
        }

        // User 저장
        User user = new User(username, email, userCreateRequest.password(), profileId);
        User savedUser = userRepository.save(user);

        // UserStatus 저장
        UserStatus userStatus = new UserStatus(savedUser.getId(), Instant.now());
        userStatusRepository.save(userStatus);

        return savedUser;
    }

    @Override
    public User find(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User를 찾을 수 없습니다. id=" + id));
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User update(UUID id, String username, String email, String password) {
        User user = find(id);
        user.update(username, email, password);
        return userRepository.save(user);          // 저장소가 무엇이든 항상 다시 저장
    }

    @Override
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new NoSuchElementException("User를 찾을 수 없습니다. id=" + id);
        }
        userRepository.deleteById(id);
    }
}
