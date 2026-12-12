package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.dto.request.*;
import com.sprint.mission.discodeit.entity.*;
import com.sprint.mission.discodeit.service.AuthService;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@SpringBootApplication
public class DiscodeitApplication {
    static User setupUser(UserService userService) {
        User user = userService.create(
                new UserCreateRequest("woody", "woody@codeit.com", "woody1234"),
                Optional.empty()   // 프로필 없음
        );
        return user;
    }

    static Channel setupChannel(ChannelService channelService) {
        Channel channel = channelService.createPublic(new PublicChannelCreateRequest("공지", "공지 채널입니다."));
        return channel;
    }

    static void messageCreateTest(MessageService messageService, Channel channel, User author) {
        Message message = messageService.create(
                new MessageCreateRequest("안녕하세요.", channel.getId(), author.getId()),
                List.of());
        System.out.println("메시지 생성: " + message.getId());
    }
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(DiscodeitApplication.class, args);


        // 서비스 초기화: Context에서 Bean 꺼내기
        UserService userService = context.getBean(UserService.class);
        ChannelService channelService = context.getBean(ChannelService.class);
        MessageService messageService = context.getBean(MessageService.class);
        AuthService authService = context.getBean(AuthService.class);

        // 셋업
        User user = setupUser(userService);
        Channel channel = setupChannel(channelService);

        // 테스트
        messageCreateTest(messageService, channel, user);

        // 1차 시나리오 진행
        System.out.println();
        userTest(userService);
        authTest(authService, userService);
        channelTest(channelService);
        privateChannelTest(channelService, userService);
        messageTest(messageService, userService, channelService);
        messageValidationTest(messageService, userService, channelService);

        beanSingletonTest(context);
    }

    private static void beanSingletonTest(ConfigurableApplicationContext context) {
        System.out.println();
        System.out.println("========== Bean 싱글톤 확인 ==========");
        UserService first = context.getBean(UserService.class);
        UserService second = context.getBean(UserService.class);
        System.out.println("UserService 같은 객체? " + (first == second));
        System.out.println("실제 구현체: " + first.getClass().getSimpleName());
    }

    private static void userTest(UserService userService) {
        System.out.println("========== User 테스트 ==========");

        System.out.println("[User] 1.등록");
        User user1 = userService.create(
                new UserCreateRequest("hyunseok", "hyunseok@example.com", "1234"),
                Optional.of(new BinaryContentCreateRequest("profile.png", "image/png", new byte[]{1, 2, 3}))
        );
        User user2 = userService.create(
                new UserCreateRequest("codeit", "codeit@example.com", "5678"),
                Optional.empty()
        );
        System.out.println("등록: " + user1);
        System.out.println("등록: " + user2);

        System.out.println("[User] 2.조회");
        System.out.println("단건: " + userService.find(user1.getId()));
        System.out.println("다건(" + userService.findAll().size() + "명): " + userService.findAll());

        System.out.println("[User] 3.수정");
        userService.update(
                user1.getId(),
                new UserUpdateRequest("hyunseok2", null, null),
                Optional.of(new BinaryContentCreateRequest("new-profile.png", "image/png", new byte[]{4, 5}))
        );

        System.out.println("[User] 4.수정 조회");
        System.out.println("수정 결과: " + userService.find(user1.getId()));

        System.out.println("[User] 5.삭제");
        userService.delete(user2.getId());

        System.out.println("[User] 6.삭제 확인");
        System.out.println("남은 수: " + userService.findAll().size());
        try {
            userService.find(user2.getId());
        } catch (NoSuchElementException e) {
            System.out.println("삭제됨: " + e.getMessage());
        }
        System.out.println();
    }


    private static void channelTest(ChannelService channelService) {
        UUID viewerId = UUID.randomUUID();
        System.out.println("========== Channel 테스트 ==========");

        System.out.println("[Channel] 1.등록");
        Channel channel1 = channelService.createPublic(new PublicChannelCreateRequest("일반", "자유롭게 이야기하는 곳"));
        Channel channel2 = channelService.createPublic(new PublicChannelCreateRequest("공지", "공지사항 채널"));
        System.out.println("등록: " + channel1);
        System.out.println("등록: " + channel2);

        System.out.println("[Channel] 2.조회");
        System.out.println("단건: " + channelService.find(channel1.getId()));
        System.out.println("다건(" + channelService.findAllByUserId(viewerId).size() + "개): " + channelService.findAllByUserId(viewerId));

        System.out.println("[Channel] 3.수정");
        channelService.update(channel1.getId(), new ChannelUpdateRequest("잡담", null));

        System.out.println("[Channel] 4.수정 조회");
        System.out.println("수정 결과: " + channelService.find(channel1.getId()));

        System.out.println("[Channel] 5.삭제");
        channelService.delete(channel2.getId());

        System.out.println("[Channel] 6.삭제 확인");
        System.out.println("남은 수: " + channelService.findAllByUserId(viewerId).size());
        try {
            channelService.find(channel2.getId());
        } catch (NoSuchElementException e) {
            System.out.println("삭제됨: " + e.getMessage());
        }
        System.out.println();
    }

    private static void privateChannelTest(ChannelService channelService, UserService userService) {
        System.out.println("========== PRIVATE 채널 테스트 ==========");

        User member = userService.create(
                new UserCreateRequest("member", "member@example.com", "1111"), Optional.empty());
        User outsider = userService.create(
                new UserCreateRequest("outsider", "outsider@example.com", "2222"), Optional.empty());

        System.out.println("[Private] 1.생성");
        Channel privateChannel = channelService.createPrivate(
                new PrivateChannelCreateRequest(List.of(member.getId())));

        System.out.println("[Private] 2.단건 조회 (participantIds에 member가 있어야 함)");
        System.out.println(channelService.find(privateChannel.getId()));

        System.out.println("[Private] 3.참여자의 채널 목록 (PRIVATE 포함)");
        System.out.println(channelService.findAllByUserId(member.getId()));

        System.out.println("[Private] 4.비참여자의 채널 목록 (PRIVATE 없어야 함)");
        System.out.println(channelService.findAllByUserId(outsider.getId()));
        System.out.println();
    }

    private static void messageTest(MessageService messageService,
                                    UserService userService,
                                    ChannelService channelService) {
        System.out.println("========== Message 테스트 ==========");

        // 메시지에 필요한 작성자와 채널 준비
        User author = userService.create(
                new UserCreateRequest("writer", "writer@example.com", "0000"),
                Optional.empty()
        );
        Channel channel = channelService.createPublic(new PublicChannelCreateRequest( "질문", "질문하는 채널"));

        System.out.println("[Message] 1.등록");
        Message message1 = messageService.create(
                new MessageCreateRequest("안녕하세요", channel.getId(), author.getId()),
                List.of(
                        new BinaryContentCreateRequest("photo.png", "image/png", new byte[]{1, 2}),
                        new BinaryContentCreateRequest("memo.txt", "text/plain", new byte[]{3})
                ));
        Message message2 = messageService.create(new MessageCreateRequest("반갑습니다..", channel.getId(), author.getId()),
                List.of());
        System.out.println("등록: " + message1);
        System.out.println("등록: " + message2);

        System.out.println("[Message] 2.조회");
        System.out.println("단건: " + messageService.find(message1.getId()));
        System.out.println("다건(" + messageService.findAllByChannelId(channel.getId()).size() + "개): "
                + messageService.findAllByChannelId(channel.getId()));

        System.out.println("[Message] 3.수정");
        messageService.update(message1.getId(), new MessageUpdateRequest("안녕하세요! 수정된 메시지입니다"));

        System.out.println("[Message] 4.수정 조회");
        System.out.println("수정 결과: " + messageService.find(message1.getId()));

        System.out.println("[Message] 5.삭제");
        messageService.delete(message2.getId());

        System.out.println("[Message] 6.삭제 확인");
        System.out.println("남은 수: " + messageService.findAllByChannelId(channel.getId()).size());
        try {
            messageService.find(message2.getId());
        } catch (NoSuchElementException e) {
            System.out.println("삭제됨: " + e.getMessage());
        }
    }

    private static void messageValidationTest(MessageService messageService,
                                              UserService userService,
                                              ChannelService channelService) {
        System.out.println();
        System.out.println("========== Message 생성 검증 테스트 ==========");

        User author = userService.create(
                new UserCreateRequest("checker", "checker@example.com", "0000"),
                Optional.empty()
        );
        Channel channel = channelService.createPublic(new PublicChannelCreateRequest("검증", "검증용 채널"));
        int before = messageService.findAllByChannelId(channel.getId()).size();

        System.out.println("[검증] 1.없는 작성자로 생성");
        try {
            messageService.create(new MessageCreateRequest("유령 메시지.", channel.getId(), UUID.randomUUID()),
                    List.of());
        } catch (NoSuchElementException e) {
            System.out.println("실패: " + e.getMessage());
        }

        System.out.println("[검증] 2.없는 채널로 생성");
        try {
            messageService.create(new MessageCreateRequest("갈 곳 없는 메시지.", UUID.randomUUID(), author.getId()),
                    List.of());
        } catch (NoSuchElementException e) {
            System.out.println("실패: " + e.getMessage());
        }

        System.out.println("[검증] 3.정상 id로 생성");
        Message ok = messageService.create(new MessageCreateRequest("정상 메시지.", channel.getId(), author.getId()),
                List.of());
        System.out.println("성공: " + ok);

        System.out.println("[검증] 4.저장 개수 확인");
        System.out.println("검증 전 " + before + "개 → 검증 후 " + messageService.findAllByChannelId(channel.getId()).size() + "개");
    }

    private static void authTest(AuthService authService, UserService userService) {
        System.out.println("========== Auth 테스트 ==========");
        userService.create(new UserCreateRequest("loginer", "loginer@example.com", "pass1234"), Optional.empty());

        System.out.println("[Auth] 1.로그인 성공");
        System.out.println("결과: " + authService.login(new LoginRequest("loginer", "pass1234")));

        System.out.println("[Auth] 2.틀린 비밀번호");
        try {
            authService.login(new LoginRequest("loginer", "wrong"));
        } catch (IllegalArgumentException e) {
            System.out.println("실패: " + e.getMessage());
        }

        System.out.println("[Auth] 3.없는 username");
        try {
            authService.login(new LoginRequest("nobody", "pass1234"));
        } catch (IllegalArgumentException e) {
            System.out.println("실패: " + e.getMessage());
        }
        System.out.println();
    }
}
