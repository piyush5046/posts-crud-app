package com.example.posts.post;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.posts.user.User;
import com.example.posts.user.UserRepository;

class PostServiceTests {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    private PostService postService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        postService = new PostService(postRepository, userRepository);
    }

    @Test
    void getAllPostsRequestsOnlyTheRequestedPageForTheAuthor() {
        var pageable = PageRequest.of(1, 10);
        when(postRepository.findAllByAuthor_EmailOrderByIdAsc("alice@example.com", pageable))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(
                        java.util.List.of(), pageable, 12));

        postService.getAllPosts("alice@example.com", pageable);

        verify(postRepository).findAllByAuthor_EmailOrderByIdAsc(
                "alice@example.com", pageable);
    }

    @Test
    void createPostSavesAndReturnsPost() {
        User author = new User("alice@example.com", "hash");
        Post saved = new Post("Title", "Body", author);
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(author));
        when(postRepository.save(org.mockito.ArgumentMatchers.any(Post.class))).thenReturn(saved);

        Post result = postService.createPost("Title", "Body", "alice@example.com");

        ArgumentCaptor<Post> captor = ArgumentCaptor.forClass(Post.class);
        verify(postRepository).save(captor.capture());
        assertEquals("Title", captor.getValue().getTitle());
        assertEquals("Body", captor.getValue().getBody());
        assertEquals(author, captor.getValue().getAuthor());
        assertEquals(saved, result);
    }

    @Test
    void updatePostChangesExistingPost() {
        Post post = new Post("Old title", "Old body");
        when(postRepository.findByIdAndAuthor_Email(1L, "alice@example.com"))
                .thenReturn(Optional.of(post));
        when(postRepository.save(post)).thenReturn(post);

        Post result = postService.updatePost(1L, "New title", "New body", "alice@example.com");

        assertEquals("New title", result.getTitle());
        assertEquals("New body", result.getBody());
        verify(postRepository).save(post);
    }

    @Test
    void deletePostDeletesExistingPost() {
        Post post = new Post("Title", "Body");
        when(postRepository.findByIdAndAuthor_Email(1L, "alice@example.com"))
                .thenReturn(Optional.of(post));

        postService.deletePost(1L, "alice@example.com");

        verify(postRepository).delete(post);
    }

    @Test
    void getPostByIdThrowsNotFoundWhenMissing() {
        when(postRepository.findByIdAndAuthor_Email(99L, "alice@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> postService.getPostById(99L, "alice@example.com"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void updatePostThrowsNotFoundWhenMissing() {
        when(postRepository.findByIdAndAuthor_Email(99L, "alice@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> postService.updatePost(99L, "Title", "Body", "alice@example.com"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void deletePostThrowsNotFoundWhenMissing() {
        when(postRepository.findByIdAndAuthor_Email(99L, "alice@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> postService.deletePost(99L, "alice@example.com"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
