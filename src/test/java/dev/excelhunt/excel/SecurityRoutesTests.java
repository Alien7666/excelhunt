package dev.excelhunt.excel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.mongodb.uri=mongodb://127.0.0.1:1/route_tests", "spring.mongodb.database=route_tests"})
class SecurityRoutesTests {
    @Autowired WebApplicationContext context;
    @Autowired PasswordEncoder encoder;
    @MockitoBean UserRepository users;
    @MockitoBean SearchServicemuticore searches;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/control", "/setting", "/change-password", "/getMenuItems", "/api/password-encryption-tool"})
    void privatePagesRequireLogin(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/search", "/setting/fields", "/setting/collections", "/change-password", "/update-link", "/api/encrypt-password"})
    void privateWritesRequireLogin(String path) throws Exception {
        mvc.perform(post(path).with(csrf())).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/login", "/login/style.css", "/main/icon.ico", "/error/style.css"})
    void publicResourcesLoad(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isOk());
    }

    @Test
    void loginPrivatePagesAndLogout() throws Exception {
        User account = mock(User.class);
        String password = "fixture-only";
        when(account.getUsername()).thenReturn("member");
        when(account.getPassword()).thenReturn(encoder.encode(password));
        when(account.getRole()).thenReturn("user");
        when(users.findByUsername("member")).thenReturn(account);

        mvc.perform(post("/login").param("username", "member").param("password", password))
                .andExpect(status().isForbidden());
        var login = mvc.perform(post("/login").with(csrf()).param("username", "member").param("password", password))
                .andExpect(authenticated()).andExpect(redirectedUrl("/control")).andReturn();
        var session = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(get("/setting").session(session)).andExpect(status().isOk());
        mvc.perform(get("/change-password").session(session)).andExpect(status().isOk());
        mvc.perform(post("/setting/collections").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(session).with(csrf())).andExpect(unauthenticated()).andExpect(redirectedUrl("/login?logout"));
        assertThat(session.isInvalid()).isTrue();
    }
}
