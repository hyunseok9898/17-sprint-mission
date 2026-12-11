package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.request.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.request.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;

import java.util.List;
import java.util.UUID;

public interface ChannelService {
    Channel createPublic(PublicChannelCreateRequest request);

    Channel createPrivate(PrivateChannelCreateRequest request);

    Channel find(UUID id);

    List<Channel> findAll();

    Channel update(UUID id, String name, String description);

    void delete(UUID id);
}
