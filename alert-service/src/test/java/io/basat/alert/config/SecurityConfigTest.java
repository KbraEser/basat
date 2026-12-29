package io.basat.alert.config;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import(SecurityConfig.class)
class SecurityConfigTest {

    // no such endpoint: 404 means security let the request through
    private static final String ANY_PATH = "/api/anything";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtAuthenticationConverter jwtAuthenticationConverter;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void requestWithoutToken_isRejected() throws Exception {
        mockMvc.perform(get(ANY_PATH)).andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithForgedToken_isRejected() throws Exception {
        given(jwtDecoder.decode("forged-token")).willThrow(new BadJwtException("bad signature"));

        mockMvc.perform(get(ANY_PATH).cookie(new Cookie("access_token", "forged-token")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithValidTokenInTheCookie_isLetThrough() throws Exception {
        given(jwtDecoder.decode("valid-token")).willReturn(token());

        mockMvc.perform(get(ANY_PATH).cookie(new Cookie("access_token", "valid-token")))
                .andExpect(status().isNotFound());
    }

    @Test
    void roleClaim_isMappedToASpringRole() {
        assertThat(jwtAuthenticationConverter.convert(token()).getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .contains("ROLE_VIEWER");
    }

    private static Jwt token() {
        return Jwt.withTokenValue("valid-token")
                .header("alg", "RS256")
                .subject("user")
                .claim("role", "VIEWER")
                .build();
    }
}
