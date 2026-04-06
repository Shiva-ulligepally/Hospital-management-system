package com.hospital.security;

import com.hospital.entity.Role;
import com.hospital.entity.RoleName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
public class JwtUtilsTest {

    @Autowired
    private JwtUtils jwtUtils;

    @Test
    public void testGenerateJwtToken() {
        Set<Role> roles = new HashSet<>();
        Role role = new Role();
        role.setId(1L);
        role.setName(RoleName.PATIENT);
        roles.add(role);

        UserDetailsImpl userDetails = UserDetailsImpl.build(
                new com.hospital.entity.User() {{
                    setId(1L);
                    setEmail("test@example.com");
                    setPassword("password");
                    setFullName("Test User");
                    setEnabled(true);
                    setRoles(roles);
                }}
        );

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        String token = jwtUtils.generateJwtToken(authentication);

        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(jwtUtils.validateJwtToken(token));
    }

    @Test
    public void testGetUserNameFromJwtToken() {
        Set<Role> roles = new HashSet<>();
        Role role = new Role();
        role.setId(1L);
        role.setName(RoleName.PATIENT);
        roles.add(role);

        UserDetailsImpl userDetails = UserDetailsImpl.build(
                new com.hospital.entity.User() {{
                    setId(1L);
                    setEmail("test@example.com");
                    setPassword("password");
                    setFullName("Test User");
                    setEnabled(true);
                    setRoles(roles);
                }}
        );

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        String token = jwtUtils.generateJwtToken(authentication);
        String extractedEmail = jwtUtils.getUserNameFromJwtToken(token);

        assertEquals("test@example.com", extractedEmail);
    }
}

