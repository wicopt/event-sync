package maria.wicopt.user_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import maria.wicopt.user_service.dto.response.PublicUserResponse;
import maria.wicopt.user_service.service.FriendshipService;

@RestController 
@RequestMapping ("/api/friends")
@RequiredArgsConstructor 
public class FriendshipController {
    private final FriendshipService friendshipService;

    // мои друзья
    @GetMapping
    public List<PublicUserResponse> friends(@AuthenticationPrincipal Jwt jwt) {
        return friendshipService.friends(userId(jwt));
    }

    // входящие заявки
    @GetMapping("/requests/incoming")
    public List<PublicUserResponse> incoming(@AuthenticationPrincipal Jwt jwt) {
        return friendshipService.incoming(userId(jwt));
    }

    // исходящие заявки
    @GetMapping("/requests/outgoing")
    public List<PublicUserResponse> outgoing(@AuthenticationPrincipal Jwt jwt) {
        return friendshipService.outgoing(userId(jwt));
    }

    // отправить заявку пользователю userId
    @PostMapping("/requests/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sendRequest(@AuthenticationPrincipal Jwt jwt, @PathVariable("userId") UUID otherId) {
        friendshipService.sendRequest(userId(jwt), otherId);
    }
    // @PostMapping("/requests/{username}")
    // @ResponseStatus(HttpStatus.NO_CONTENT)
    // public void sendRequestByUsername(@AuthenticationPrincipal Jwt jwt,  @PathVariable("username") String username) {
    //     friendshipService.sendRequestByUsername(userId(jwt), username);
    // }

    // принять заявку от пользователя userId
    @PostMapping("/requests/{userId}/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void accept(@AuthenticationPrincipal Jwt jwt, @PathVariable("userId") UUID otherId) {
        friendshipService.accept(userId(jwt), otherId);
    }

    // отклонить, отменить заявку или удалить из друзей
    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Jwt jwt, @PathVariable("userId") UUID otherId) {
        friendshipService.remove(userId(jwt), otherId);
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
