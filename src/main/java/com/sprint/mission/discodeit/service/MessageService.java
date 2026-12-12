package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.request.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.request.MessageCreateRequest;
import com.sprint.mission.discodeit.entity.Message;

import java.util.*;

public interface MessageService {
    Message create(MessageCreateRequest request, List<BinaryContentCreateRequest> attachmentRequests);

    Message find(UUID id);

    List<Message> findAll();

    Message update(UUID id, String content);

    void delete(UUID id);
}
