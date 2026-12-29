package cn.digi;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {
    public record Profile(long id, String username, String nickname) {}
    public record Login(Profile user, String token) {}
    private final AccountMapper accounts;
    private final BCryptPasswordEncoder passwords;
    private final JwtEncoder encoder;

    public AccountService(AccountMapper accounts, BCryptPasswordEncoder passwords, JwtEncoder encoder) {
        this.accounts = accounts;
        this.passwords = passwords;
        this.encoder = encoder;
    }

    private String normalize(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_]{3,32}")) throw invalid();
        return name.toLowerCase(Locale.ROOT);
    }

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }

    @Transactional
    public Login register(String username, String nickname, String password) {
        if (nickname == null || nickname.isBlank() || nickname.strip().length() > 24
                || nickname.chars().anyMatch(Character::isISOControl)
                || password == null || password.isBlank() || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) throw invalid();
        var user = new Account();
        user.username = normalize(username);
        user.nickname = nickname.strip();
        user.passwordHash = passwords.encode(password);
        try {
            accounts.insert(user);
        } catch (DuplicateKeyException duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        return issue(user);
    }

    @Transactional
    public Login login(String username, String password) {
        var user = accounts.byName(normalize(username));
        if (user == null || password == null || password.getBytes(StandardCharsets.UTF_8).length > 72
                || !passwords.matches(password, user.passwordHash)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return issue(user);
    }

    private Login issue(Account user) {
        var now = Instant.now();
        var id = UUID.randomUUID().toString();
        var claims = JwtClaimsSet.builder().issuer("digi-local").subject(user.id.toString())
                .id(id).issuedAt(now).expiresAt(now.plusSeconds(7200)).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        accounts.activate(user.id, id);
        return new Login(profile(user), token);
    }

    public Profile current(Jwt jwt) {
        return profile(accounts.selectById(Long.parseLong(jwt.getSubject())));
    }

    public void logout(Jwt jwt) {
        accounts.logout(Long.parseLong(jwt.getSubject()), jwt.getId());
    }

    private Profile profile(Account user) {
        return new Profile(user.id, user.username, user.nickname);
    }
}
