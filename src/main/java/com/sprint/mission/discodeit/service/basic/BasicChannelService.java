package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.request.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.request.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicChannelService implements ChannelService {
    private final ChannelRepository channelRepository;
    private final ReadStatusRepository readStatusRepository;
    private final UserRepository userRepository;

    @Override
    public Channel createPublic(PublicChannelCreateRequest request) {
        Channel channel = new Channel(ChannelType.PUBLIC, request.name(), request.description());
        return channelRepository.save(channel);
    }

    public Channel createPrivate(PrivateChannelCreateRequest request) {
        List<UUID> participantIds = request.participantIds();

        // 참여자가 모두 실제로 있는 User인지 확인 (저장보다 먼저)
        for (UUID userId : participantIds) {
            if (!userRepository.existsById(userId)) {
                throw new NoSuchElementException("User를 찾을 수 없습니다. id=" + userId);
            }
        }

        // 채널 저장
        Channel channel = new Channel(ChannelType.PRIVATE, null, null);
        Channel savedChannel = channelRepository.save(channel);

        // 참여자마다 ReadStatus 하나씩 저장
        for (UUID userId : participantIds) {
            ReadStatus readStatus = new ReadStatus(userId, savedChannel.getId(), savedChannel.getCreatedAt());
            readStatusRepository.save(readStatus);
        }
        return savedChannel;
    }

    @Override
    public Channel find(UUID id) {
        return channelRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Channel을 찾을 수 없습니다. id=" + id));
    }

    @Override
    public List<Channel> findAll() {
        return channelRepository.findAll();
    }

    @Override
    public Channel update(UUID id, String name, String description) {
        Channel channel = find(id);
        channel.update(name, description);
        return channelRepository.save(channel);
    }

    @Override
    public void delete(UUID id) {
        if (!channelRepository.existsById(id)) {
            throw new NoSuchElementException("Channel을 찾을 수 없습니다. id=" + id);
        }
        channelRepository.deleteById(id);
    }
}
