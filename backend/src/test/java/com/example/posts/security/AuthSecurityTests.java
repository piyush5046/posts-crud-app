package com.example.posts.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.example.posts.user.User;
import com.example.posts.user.UserRepository;
import jakarta.servlet.http.Cookie;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void unauthenticatedRequestsToPostsAreRejected() throws Exception {
        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void csrfEndpointReturnsTokenAndCookie() throws Exception {
        mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void registrationStoresOnlyBcryptPasswordHash() throws Exception {
        String email = "hash-" + UUID.randomUUID() + "@example.com";
        String password = "StrongPassphrase123!";

        mockMvc.perform(post("/api/auth/register")
                        .with(csrfPostProcessor())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Credentials(email, password))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        User user = userRepository.findByEmail(email).orElseThrow();
        assertNotEquals(password, user.getPasswordHash());
        assertTrue(passwordEncoder.matches(password, user.getPasswordHash()));
    }

    @Test
    void usersCanOnlyChangeTheirOwnPosts() throws Exception {
        String suffix = UUID.randomUUID().toString();
        MockHttpSession aliceSession = registerAndLogin("alice-" + suffix + "@example.com");
        MockHttpSession bobSession = registerAndLogin("bob-" + suffix + "@example.com");

        MvcResult created = mockMvc.perform(post("/api/posts")
                        .session(aliceSession)
                        .with(csrfPostProcessor())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Alice post\",\"body\":\"Private to Alice\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode response = objectMapper.readTree(created.getResponse().getContentAsString());
        long postId = response.get("id").asLong();

        mockMvc.perform(put("/api/posts/{id}", postId)
                        .session(bobSession)
                        .with(csrfPostProcessor())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Changed by Bob\",\"body\":\"Not allowed\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/posts/{id}", postId).session(aliceSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Alice post"));

        mockMvc.perform(get("/api/posts/{id}", postId).session(bobSession))
                .andExpect(status().isNotFound());
    }

    private MockHttpSession registerAndLogin(String email) throws Exception {
        String password = "StrongPassphrase123!";
        String requestBody = objectMapper.writeValueAsString(
                new Credentials(email, password));

        mockMvc.perform(post("/api/auth/register")
                        .with(csrfPostProcessor())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .with(csrfPostProcessor())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn();

        HttpSession session = login.getRequest().getSession(false);
        if (!(session instanceof MockHttpSession mockSession)) {
            throw new AssertionError("Login did not create an authenticated session");
        }
        return mockSession;
    }

    private RequestPostProcessor csrfPostProcessor() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");
        if (cookie == null) {
            throw new AssertionError("CSRF endpoint did not set the token cookie");
        }

        String headerName = response.get("headerName").asString();
        String token = cookie.getValue();
        return request -> {
            request.setCookies(cookie);
            request.addHeader(headerName, token);
            return request;
        };
    }

    private record Credentials(String email, String password) {
    }
}
