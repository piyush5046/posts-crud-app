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
import org.springframework.data.domain.PageImpl;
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
        when(postService.getAllPosts(
                "alice@example.com", "", PostSort.NEWEST, 0, 10))
                .thenReturn(new PageImpl<>(
                        List.of(new PostResponse(1L, "Title", "Body", List.of())),
                        org.springframework.data.domain.PageRequest.of(0, 10),
                        1));

        mockMvc.perform(get("/api/posts").principal(alice()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Title"))
                .andExpect(jsonPath("$.content[0].body").value("Body"))
                .andExpect(jsonPath("$.content[0].tags").isEmpty())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getAllPostsUsesRequestedFiltersAndPage() throws Exception {
        when(postService.getAllPosts(
                "alice@example.com", "hello", PostSort.TITLE_ASC, 2, 5))
                .thenReturn(new PageImpl<>(
                        List.of(new PostResponse(1L, "Title", "Body", List.of("travel"))),
                        org.springframework.data.domain.PageRequest.of(2, 5),
                        11));

        mockMvc.perform(get("/api/posts?page=2&size=5&search=hello&sort=TITLE_ASC")
                        .principal(alice()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(2))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(11))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void getPostReturnsSuccess() throws Exception {
        when(postService.getPostById(1L, "alice@example.com"))
                .thenReturn(new PostResponse(1L, "Title", "Body", List.of("travel")));

        mockMvc.perform(get("/api/posts/1").principal(alice()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Title"))
                .andExpect(jsonPath("$.tags[0]").value("travel"));
    }

    @Test
    void createPostReturnsCreated() throws Exception {
        when(postService.createPost("Title", "Body", List.of("work"), "alice@example.com"))
                .thenReturn(new PostResponse(1L, "Title", "Body", List.of("work")));

        mockMvc.perform(post("/api/posts")
                        .principal(alice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Title\",\"body\":\"Body\",\"tags\":[\"work\"]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Title"))
                .andExpect(jsonPath("$.tags[0]").value("work"));
    }

    @Test
    void updatePostReturnsSuccess() throws Exception {
        when(postService.updatePost(
                1L, "Updated", "Updated body", List.of("edited"), "alice@example.com"))
                .thenReturn(new PostResponse(1L, "Updated", "Updated body", List.of("edited")));

        mockMvc.perform(put("/api/posts/1")
                        .principal(alice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated\",\"body\":\"Updated body\",\"tags\":[\"edited\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.tags[0]").value("edited"));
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
    void createPostRejectsMoreThanTenTags() throws Exception {
        String tags = "[\"one\",\"two\",\"three\",\"four\",\"five\",\"six\","
                + "\"seven\",\"eight\",\"nine\",\"ten\",\"eleven\"]";

        mockMvc.perform(post("/api/posts")
                        .principal(alice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Title\",\"body\":\"Body\",\"tags\":" + tags + "}"))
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
        when(postService.updatePost(99L, "Title", "Body", List.of(), "alice@example.com"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        mockMvc.perform(put("/api/posts/99")
                        .principal(alice())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Title\",\"body\":\"Body\",\"tags\":[]}"))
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
