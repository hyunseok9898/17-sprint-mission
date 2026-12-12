package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.request.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.request.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ReadStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicReadStatusService implements ReadStatusService {
    private final ReadStatusRepository readStatusRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;

    @Override
    public ReadStatus create(ReadStatusCreateRequest request) {
        UUID userId = request.userId();
        UUID channelId = request.channelId();

        // ① User·Channel 존재 확인
        if (!userRepository.existsById(userId)) {
            throw new NoSuchElementException("User를 찾을 수 없습니다. id=" + userId);
        }
        if (!channelRepository.existsById(channelId)) {
            throw new NoSuchElementException("Channel을 찾을 수 없습니다. id=" + channelId);
        }

        // ② 같은 User + 같은 Channel이 이미 있는지 확인
        for (ReadStatus readStatus : readStatusRepository.findAllByUserId(userId)) {
            if (readStatus.getChannelId().equals(channelId)) {
                throw new IllegalArgumentException(
                        "이미 존재하는 ReadStatus입니다. userId=" + userId + ", channelId=" + channelId);
            }
        }

        // ③ 저장
        ReadStatus readStatus = new ReadStatus(userId, channelId, request.lastReadAt());
        return readStatusRepository.save(readStatus);
    }

    @Override
    public ReadStatus find(UUID readStatusId) {
        return readStatusRepository.findById(readStatusId)
                .orElseThrow(() -> new NoSuchElementException("ReadStatus를 찾을 수 없습니다. id=" + readStatusId));
    }

    @Override
    public List<ReadStatus> findAllByUserId(UUID userId) {
        return readStatusRepository.findAllByUserId(userId);
    }

    @Override
    public ReadStatus update(UUID readStatusId, ReadStatusUpdateRequest request) {
        ReadStatus readStatus = find(readStatusId);
        readStatus.update(request.newLastReadAt());
        return readStatusRepository.save(readStatus);
    }

    @Override
    public void delete(UUID readStatusId) {
        find(readStatusId);   // 없으면 예외
        readStatusRepository.deleteById(readStatusId);
    }
}
