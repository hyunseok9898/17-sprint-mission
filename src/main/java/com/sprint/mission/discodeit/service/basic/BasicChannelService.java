package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.request.ChannelUpdateRequest;
import com.sprint.mission.discodeit.dto.request.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.request.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.response.ChannelDto;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicChannelService implements ChannelService {
    private final ChannelRepository channelRepository;
    private final ReadStatusRepository readStatusRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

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
    public ChannelDto find(UUID channelId) {
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new NoSuchElementException("Channel을 찾을 수 없습니다. id=" + channelId));
        return toDto(channel);
    }

    @Override
    public List<ChannelDto> findAllByUserId(UUID userId) {
        // 이 사람이 참여한 채널 id 모으기
        List<UUID> joinedChannelIds = new ArrayList<>();
        for (ReadStatus readStatus : readStatusRepository.findAllByUserId(userId)) {
            joinedChannelIds.add(readStatus.getChannelId());
        }

        // 전체 채널 중에서 볼 수 있는 것만 골라 DTO로
        List<ChannelDto> result = new ArrayList<>();
        for (Channel channel : channelRepository.findAll()) {
            boolean isPublic = channel.getType() == ChannelType.PUBLIC;
            boolean isJoined = joinedChannelIds.contains(channel.getId());
            if (isPublic || isJoined) {
                result.add(toDto(channel));
            }
        }
        return result;
    }

    @Override
    public Channel update(UUID channelId, ChannelUpdateRequest request) {
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new NoSuchElementException("Channel을 찾을 수 없습니다. id=" + channelId));
        // PRIVATE 채널은 수정 불가
        if (channel.getType() == ChannelType.PRIVATE) {
            throw new IllegalArgumentException("PRIVATE 채널은 수정할 수 없습니다. id=" + channelId);
        }

        channel.update(request.newName(), request.newDescription());
        return channelRepository.save(channel);
    }

    @Override
    public void delete(UUID channelId) {
        if (!channelRepository.existsById(channelId)) {
            throw new NoSuchElementException("Channel을 찾을 수 없습니다. id=" + channelId);
        }

        // 이 채널의 메시지 삭제
        for (Message message : messageRepository.findAllByChannelId(channelId)) {
            messageRepository.deleteById(message.getId());
        }
        // 이 채널의 ReadStatus 삭제
        for (ReadStatus readStatus : readStatusRepository.findAllByChannelId(channelId)) {
            readStatusRepository.deleteById(readStatus.getId());
        }
        channelRepository.deleteById(channelId);
    }
    private ChannelDto toDto(Channel channel) {
        // ① 가장 최근 메시지 시간 찾기
        Instant lastMessageAt = null;
        for (Message message : messageRepository.findAllByChannelId(channel.getId())) {
            if (lastMessageAt == null || message.getCreatedAt().isAfter(lastMessageAt)) {
                lastMessageAt = message.getCreatedAt();
            }
        }

        // ② PRIVATE이면 참여자 id 모으기
        List<UUID> participantIds = new ArrayList<>();
        if (channel.getType() == ChannelType.PRIVATE) {
            for (ReadStatus readStatus : readStatusRepository.findAllByChannelId(channel.getId())) {
                participantIds.add(readStatus.getUserId());
            }
        }

        // ③ 상자에 담기
        return ChannelDto.from(channel, lastMessageAt, participantIds);
    }
}
