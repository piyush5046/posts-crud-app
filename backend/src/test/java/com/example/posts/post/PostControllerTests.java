package com.example.posts.post;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

class PostControllerTests {

    private PostService postService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        postService = mock(PostService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new PostController(postService)).build();
    }

    @Test
    void getAllPostsReturnsSuccess() throws Exception {
        when(postService.getAllPosts("alice@example.com"))
                .thenReturn(List.of(new Post("Title", "Body")));

        mockMvc.perform(get("/api/posts").principal(alice()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Title"))
                .andExpect(jsonPath("$[0].body").value("Body"));
    }

    @Test
    void getPostReturnsSuccess() throws Exception {
        when(postService.getPostById(1L, "alice@example.com"))
                .thenReturn(new Post("Title", "Body"));

        mockMvc.perform(get("/api/posts/1").principal(alice()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Title"));
    }

    @Test
    void createPostReturnsCreated() throws Exception {
        when(postService.createPost("Title", "Body", "alice@example.com"))
                .thenReturn(new Post("Title", "Body"));

        mockMvc.perform(post("/api/posts")
                        .principal(alice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Title\",\"body\":\"Body\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Title"));
    }

    @Test
    void updatePostReturnsSuccess() throws Exception {
        when(postService.updatePost(1L, "Updated", "Updated body", "alice@example.com"))
                .thenReturn(new Post("Updated", "Updated body"));

        mockMvc.perform(put("/api/posts/1")
                        .principal(alice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated\",\"body\":\"Updated body\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));
    }

    @Test
    void deletePostReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/posts/1").principal(alice()))
                .andExpect(status().isNoContent());
    }

    @Test
    void createPostRejectsBlankTitle() throws Exception {
        mockMvc.perform(post("/api/posts")
                        .principal(alice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  \",\"body\":\"Body\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createPostRejectsBlankBody() throws Exception {
        mockMvc.perform(post("/api/posts")
                        .principal(alice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Title\",\"body\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createPostRejectsTitleOver255Characters() throws Exception {
        String longTitle = "x".repeat(256);

        mockMvc.perform(post("/api/posts")
                        .principal(alice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + longTitle + "\",\"body\":\"Body\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updatePostRejectsInvalidInput() throws Exception {
        mockMvc.perform(put("/api/posts/1")
                        .principal(alice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"body\":\"Body\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getMissingPostReturns404() throws Exception {
        when(postService.getPostById(99L, "alice@example.com"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        mockMvc.perform(get("/api/posts/99").principal(alice()))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateMissingPostReturns404() throws Exception {
        when(postService.updatePost(99L, "Title", "Body", "alice@example.com"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        mockMvc.perform(put("/api/posts/99")
                        .principal(alice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Title\",\"body\":\"Body\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMissingPostReturns404() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"))
                .when(postService).deletePost(99L, "alice@example.com");

        mockMvc.perform(delete("/api/posts/99").principal(alice()))
                .andExpect(status().isNotFound());
    }

    private static UsernamePasswordAuthenticationToken alice() {
        return new UsernamePasswordAuthenticationToken("alice@example.com", "unused");
    }
}
