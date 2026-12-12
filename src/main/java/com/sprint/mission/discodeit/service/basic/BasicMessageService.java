package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.request.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.request.MessageCreateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicMessageService implements MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;
    private final BinaryContentRepository binaryContentRepository;


    @Override
    public Message create(MessageCreateRequest request,
                          List<BinaryContentCreateRequest> attachmentRequests) {
        UUID authorId = request.authorId();
        UUID channelId = request.channelId();

        if (!userRepository.existsById(authorId)) {
            throw new NoSuchElementException("User를 찾을 수 없습니다. id=" + authorId);
        }
        if (!channelRepository.existsById(channelId)) {
            throw new NoSuchElementException("Channel을 찾을 수 없습니다. id=" + channelId);
        }

        // 첨부파일 저장하면서 id 모으기
        List<UUID> attachmentIds = new ArrayList<>();
        for (BinaryContentCreateRequest attachment : attachmentRequests) {
            BinaryContent binaryContent = new BinaryContent(
                    attachment.fileName(), attachment.contentType(), attachment.bytes());
            attachmentIds.add(binaryContentRepository.save(binaryContent).getId());
        }

        Message message = new Message(request.content(), channelId, authorId, List.of());
        return messageRepository.save(message);
    }

    @Override
    public Message find(UUID id) {
        return messageRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Message를 찾을 수 없습니다. id=" + id));
    }

    @Override
    public List<Message> findAll() {
        return messageRepository.findAll();
    }

    @Override
    public Message update(UUID id, String content) {
        Message message = find(id);
        message.update(content);
        return messageRepository.save(message);
    }

    @Override
    public void delete(UUID id) {
        if (!messageRepository.existsById(id)) {
            throw new NoSuchElementException("Message를 찾을 수 없습니다. id=" + id);
        }
        messageRepository.deleteById(id);
    }
}
