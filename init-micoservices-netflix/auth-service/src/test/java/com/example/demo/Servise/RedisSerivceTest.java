package com.example.demo.Servise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;

import com.example.demo.DTO.AuthDTOS;
import com.example.demo.Entity.UsersEntity;
import com.example.demo.rep.usersRep;

class RedisSerivceTest {

    private static final String JWT_SECRET = "smkdklskldklsdpksdkospodakaikajnfkonikcvjkomnkoskomafjkosmjkdklsdsidjosipaiodsjauouiofsafuishafifuanfjasfjkafjkabhubfhasmkdklskldklsdpksdkospodakaikajnfkonikcvjkomnkoskomafjkosmjkdklsdsidjosipaiodsjauouiofsafuishafifuanfjasfjkafjkabhubfha";

    private usersRep repository;
    private JWT_UTILS jwt;
    private RedisSerivce service;

    @BeforeEach
    void setUp() {
        repository = mock(usersRep.class);
        jwt = new JWT_UTILS(JWT_SECRET, 3600);
        service = new RedisSerivce(mock(StringRedisTemplate.class), jwt, repository);
    }

    @Test
    void loginReturnsSignedJwtForValidCredentials() {
        UsersEntity user = new UsersEntity();
        user.setUsername("alice");
        user.setPassword("secret");
        when(repository.findByUsername("alice")).thenReturn(user);

        AuthDTOS credentials = new AuthDTOS();
        credentials.name = "alice";
        credentials.password = "secret";

        String token = service.login(credentials);

        assertTrue(jwt.validateToken(token));
        assertEquals("alice", jwt.getUsernameFromToken(token));
    }

    @Test
    void loginRejectsInvalidCredentials() {
        UsersEntity user = new UsersEntity();
        user.setUsername("alice");
        user.setPassword("secret");
        when(repository.findByUsername("alice")).thenReturn(user);

        AuthDTOS credentials = new AuthDTOS();
        credentials.name = "alice";
        credentials.password = "wrong";

        assertThrows(BadCredentialsException.class, () -> service.login(credentials));
    }

    @Test
    void loginRejectsMissingCredentials() {
        assertThrows(BadCredentialsException.class, () -> service.login(null));
    }
}
