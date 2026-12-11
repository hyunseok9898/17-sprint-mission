package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.request.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.request.UserCreateRequest;
import com.sprint.mission.discodeit.dto.request.UserUpdateRequest;
import com.sprint.mission.discodeit.dto.response.UserDto;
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
    public UserDto find(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User를 찾을 수 없습니다. id=" + userId));
        return toDto(user);
    }

    @Override
    public List<UserDto> findAll() {
        return userRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public User update(UUID userId, UserUpdateRequest userUpdateRequest,
                       Optional<BinaryContentCreateRequest> profileCreateRequest) {
        // 수정할 User 꺼내기
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User를 찾을 수 없습니다. id=" + userId));

        String newUsername = userUpdateRequest.newUsername();
        String newEmail = userUpdateRequest.newEmail();

        // 중복 검사 : 바꾸려는 값이 있고, 지금 값과 다를 때만
        if (newUsername != null && !newUsername.equals(user.getUsername())
        && userRepository.existsByUsername(newUsername)) {
            throw new IllegalArgumentException("이미 사용 중인 username입니다: " + newUsername);
        }
        if (newEmail != null && !newEmail.equals(user.getEmail())
                && userRepository.existsByEmail(newEmail)) {
            throw new IllegalArgumentException("이미 사용 중인 email입니다: " + newEmail);
        }

        // 새 프로필 이미지 저장 (있을 때만)
        UUID oldProfiled = user.getProfileId();
        UUID newProfileId = null;
        if (profileCreateRequest.isPresent()) {
            BinaryContentCreateRequest profile = profileCreateRequest.get();
            BinaryContent binaryContent = new BinaryContent(
                    profile.fileName(), profile.contentType(), profile.bytes());
            newProfileId = binaryContentRepository.save(binaryContent).getId();
        }

        // User 수정 후 저장
        user.update(newUsername, newEmail, userUpdateRequest.newPassword(), newProfileId);
        User savedUser = userRepository.save(user);

        // 프로필을 바꿨고 옛 프로필이 있었다면 삭제
        if (newProfileId != null && oldProfiled != null) {
            binaryContentRepository.deleteById(oldProfiled);
        }
        return savedUser;
    }

    @Override
    public void delete(UUID userId) {
        // 지울 User 꺼내기 (없으면 예외)
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User를 찾을 수 없습니다. id=" + userId));

        // 프로필 이미지 삭제 (있을 때만)
        UUID profiledId = user.getProfileId();
        if (profiledId != null) {
            binaryContentRepository.deleteById(profiledId);
        }

        // UserStatus 삭제
        Optional<UserStatus> userStatus = userStatusRepository.findByUserId(userId);
        if (userStatus.isPresent()) {
            userStatusRepository.deleteById(userStatus.get().getId());
        }

        // User 삭제
        userRepository.deleteById(userId);
    }

    private UserDto toDto(User user) {
        Optional<UserStatus> userStatus = userStatusRepository.findByUserId(user.getId());
        boolean online = userStatus.isPresent() && userStatus.get().isOnline();
        return new UserDto(
                user.getId(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getUsername(),
                user.getEmail(),
                user.getProfileId(),
                online
        );
    }
}
