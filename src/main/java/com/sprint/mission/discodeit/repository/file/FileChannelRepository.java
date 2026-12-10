package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@Repository
public class FileChannelRepository implements ChannelRepository {
    private final Path directory;

    public FileChannelRepository() {
        this.directory = Paths.get(System.getProperty("user.dir"), "data", "channel");
        init();
    }

    private void init() {
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new UncheckedIOException("저장 폴더를 만들 수 없습니다: " + directory, e);
        }
    }

    private Path resolvePath(UUID id) {
        return directory.resolve(id + ".ser");
    }

    private Channel load(Path path) {
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(path))) {
            return (Channel) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Channel 파일을 읽을 수 없습니다: " + path, e);
        }
    }

    @Override
    public Channel save(Channel channel) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                Files.newOutputStream(resolvePath(channel.getId()))
        )) {
            oos.writeObject(channel);
        } catch (IOException e) {
            throw new UncheckedIOException("Channel을 저장할 수 없습니다. id=" + channel.getId(), e);
        }
        return channel;
    }

    @Override
    public Optional<Channel> findById(UUID id) {
        Path path = resolvePath(id);
        if (Files.notExists(path)) {
            return Optional.empty();                // FileUserService: 여기서 throw 했음
        }
        return Optional.of(load(path));
    }

    @Override
    public List<Channel> findAll() {
        try (Stream<Path> paths = Files.list(directory)) {
            return paths
                    .filter(path -> path.toString().endsWith(".ser"))
                    .map(this::load)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Channel 목록을 읽을 수 없습니다.", e);
        }
    }

    @Override
    public boolean existsById(UUID id) {
        return Files.exists(resolvePath(id));       // 파일을 열지 않고 있는지만 확인
    }

    @Override
    public void deleteById(UUID id) {
        try {
            Files.deleteIfExists(resolvePath(id));  // FileUserService: false면 throw 했음
        } catch (IOException e) {
            throw new UncheckedIOException("Channel을 삭제할 수 없습니다. id=" + id, e);
        }
    }
}
