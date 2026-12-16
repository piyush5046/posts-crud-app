package com.example.posts.post;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    void getAllPostsRequestsNewestPageForTheAuthor() {
        when(postRepository.findAllByAuthor_Email(
                org.mockito.ArgumentMatchers.eq("alice@example.com"),
                org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        postService.getAllPosts("alice@example.com", "", PostSort.NEWEST, 1, 10);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(postRepository).findAllByAuthor_Email(
                org.mockito.ArgumentMatchers.eq("alice@example.com"), pageable.capture());
        assertEquals(1, pageable.getValue().getPageNumber());
        assertEquals(10, pageable.getValue().getPageSize());
        assertEquals(Sort.Direction.DESC, pageable.getValue().getSort().getOrderFor("id").getDirection());
    }

    @Test
    void getAllPostsFiltersTitlesAndSortsAlphabetically() {
        when(postRepository.findAllByAuthor_EmailAndTitleContainingIgnoreCase(
                org.mockito.ArgumentMatchers.eq("alice@example.com"),
                org.mockito.ArgumentMatchers.eq("travel"),
                org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        postService.getAllPosts("alice@example.com", " travel ", PostSort.TITLE_ASC, 0, 10);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(postRepository).findAllByAuthor_EmailAndTitleContainingIgnoreCase(
                org.mockito.ArgumentMatchers.eq("alice@example.com"),
                org.mockito.ArgumentMatchers.eq("travel"),
                pageable.capture());
        assertEquals(
                Sort.Direction.ASC,
                pageable.getValue().getSort().getOrderFor("title").getDirection());
    }

    @Test
    void createPostSavesAndReturnsPost() {
        User author = new User("alice@example.com", "hash");
        Post saved = new Post("Title", "Body", author);
        saved.setTags(Set.of("work"));
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(author));
        when(postRepository.save(org.mockito.ArgumentMatchers.any(Post.class))).thenReturn(saved);

        PostResponse result =
                postService.createPost("Title", "Body", List.of("work"), "alice@example.com");

        ArgumentCaptor<Post> captor = ArgumentCaptor.forClass(Post.class);
        verify(postRepository).save(captor.capture());
        assertEquals("Title", captor.getValue().getTitle());
        assertEquals("Body", captor.getValue().getBody());
        assertEquals(author, captor.getValue().getAuthor());
        assertEquals(Set.of("work"), captor.getValue().getTags());
        assertEquals(List.of("work"), result.tags());
    }

    @Test
    void updatePostChangesExistingPost() {
        Post post = new Post("Old title", "Old body");
        when(postRepository.findByIdAndAuthor_Email(1L, "alice@example.com"))
                .thenReturn(Optional.of(post));
        when(postRepository.save(post)).thenReturn(post);

        PostResponse result = postService.updatePost(
                1L, "New title", "New body", List.of("travel", " Travel "), "alice@example.com");

        assertEquals("New title", result.title());
        assertEquals("New body", result.body());
        assertEquals(List.of("travel"), result.tags());
        assertEquals(Set.of("travel"), post.getTags());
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
                () -> postService.updatePost(
                        99L, "Title", "Body", List.of(), "alice@example.com"));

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
