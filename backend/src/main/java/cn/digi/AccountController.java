package cn.digi;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AccountController {
    private final AccountService service;
    public AccountController(AccountService service) { this.service = service; }

    public record Registration(String username, String nickname, String password) {}
    public record Credentials(String username, String password) {}

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountService.Login register(@RequestBody Registration body) {
        return service.register(body.username(), body.nickname(), body.password());
    }

    @PostMapping("/login")
    public AccountService.Login login(@RequestBody Credentials body) {
        return service.login(body.username(), body.password());
    }

    @GetMapping("/me")
    public AccountService.Profile me(@AuthenticationPrincipal Jwt jwt) {
        return service.current(jwt);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal Jwt jwt) {
        service.logout(jwt);
    }
}
