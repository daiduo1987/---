package cn.digi;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean BCryptPasswordEncoder passwords() { return new BCryptPasswordEncoder(11); }

    // 本机演示每次启动使用新签名密钥，重启后需要重新登录。
    @Bean SecretKey signingKey() throws java.security.NoSuchAlgorithmException {
        var generator = KeyGenerator.getInstance("HmacSHA256");
        generator.init(256);
        return generator.generateKey();
    }

    @Bean JwtEncoder encoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean JwtDecoder decoder(SecretKey key, AccountMapper accounts) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).build();
        var standard = JwtValidators.createDefaultWithIssuer("digi-local");
        decoder.setJwtValidator(jwt -> {
            var check = standard.validate(jwt);
            if (check.hasErrors()) return check;
            if (jwt.getExpiresAt() != null && jwt.getExpiresAt().isAfter(java.time.Instant.now())
                    && jwt.getId() != null && accounts.active(Long.parseLong(jwt.getSubject()), jwt.getId()) == 1) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        });
        return decoder;
    }

    @Bean SecurityFilterChain chain(HttpSecurity http, JwtDecoder decoder) throws Exception {
        // 接口只接受显式 Bearer 请求头，不使用浏览器自动携带的登录 Cookie。
        return http.csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.GET, "/", "/index.html", "/assets/**", "/showcase/**", "/api/posts",
                    "/api/discussion/**", "/api/images/*", "/api/members/*").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers("/api/**").authenticated()
                .anyRequest().denyAll())
            .oauth2ResourceServer(s -> s.jwt(j -> j.decoder(decoder)))
            .build();
    }
}
