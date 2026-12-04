package com.example.demo.Servise;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import com.example.demo.DTO.AuthDTOS;
import com.example.demo.Entity.UsersEntity;
import com.example.demo.rep.usersRep;

@Service
public class RedisSerivce {

    private static final Duration USER_TTL = Duration.ofDays(2);
    private static final String DEFAULT_ROLE = "USER";

    private final StringRedisTemplate redis;
    private final JWT_UTILS jwt;
    private final usersRep rep;

    public RedisSerivce(StringRedisTemplate redis, JWT_UTILS jwt, usersRep rep) {
        this.redis = redis;
        this.jwt = jwt;
        this.rep = rep;
    }

    public String register(AuthDTOS user) {
        if (user == null
                || user.name == null || user.name.isBlank()
                || user.password == null || user.password.isBlank()
                || user.mail == null || user.mail.isBlank()) {
            return "BAD_REQUEST";
        }

        String name = user.name.trim();
        String mail = user.mail.trim().toLowerCase(Locale.ROOT);
        String key = userKey(mail);

        if (Boolean.TRUE.equals(redis.hasKey(key))) {
            return "GONE";
        }

        saveUser(user, name, mail);
        redis.opsForHash().putAll(key, Map.of(
                "name", name,
                "mail", mail,
                "password", user.password));
        redis.expire(key, USER_TTL);

        return "Create" + jwt.generalToken(name);
    }

    public String login(AuthDTOS dto) {
        if (dto == null || dto.name == null || dto.name.isBlank()
                || dto.password == null || dto.password.isBlank()) {
            throw new BadCredentialsException("Invalid username or password");
        }

        UsersEntity user = rep.findByUsername(dto.name);
        if (user == null || !Objects.equals(dto.password, user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        return jwt.generalToken(user.getUsername());
    }

    public String getUserName(String mail) {
        if (mail == null || mail.isBlank()) {
            throw new IllegalArgumentException("Mail is required");
        }

        Object name = redis.opsForHash().get(userKey(mail), "name");

        if (name == null) {
            throw new IllegalArgumentException("User not found");
        }

        return name.toString();
    }

    public String getTtl(String mail) {
        Long ttl = redis.getExpire(userKey(mail));

        return String.valueOf(ttl == null ? -1L : ttl);
    }

    private void saveUser(AuthDTOS user, String name, String mail) {
        UsersEntity entity = new UsersEntity();
        entity.setUsername(name);
        entity.setPassword(user.password);
        entity.setEmail(mail);
        entity.setRole(user.role == null || user.role.isBlank() ? DEFAULT_ROLE : user.role);

        rep.save(entity);
    }

    private String userKey(String mail) {
        return "user:" + mail.trim().toLowerCase(Locale.ROOT);
    }
}
