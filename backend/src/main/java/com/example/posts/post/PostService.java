package com.example.posts.post;

import com.example.posts.user.User;
import com.example.posts.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostService(PostRepository postRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    public Page<PostResponse> getAllPosts(
            String authorEmail, String search, PostSort sort, int page, int size) {
        Sort ordering = switch (sort) {
            case NEWEST -> Sort.by(Sort.Direction.DESC, "id");
            case TITLE_ASC -> Sort.by(Sort.Direction.ASC, "title")
                    .and(Sort.by(Sort.Direction.ASC, "id"));
        };
        PageRequest pageable = PageRequest.of(page, size, ordering);
        Page<Post> posts = search == null || search.isBlank()
                ? postRepository.findAllByAuthor_Email(authorEmail, pageable)
                : postRepository.findAllByAuthor_EmailAndTitleContainingIgnoreCase(
                        authorEmail, search.trim(), pageable);
        return posts.map(PostResponse::from);
    }

    public PostResponse getPostById(Long id, String authorEmail) {
        return PostResponse.from(getPostEntityById(id, authorEmail));
    }

    private Post getPostEntityById(Long id, String authorEmail) {
        return postRepository.findByIdAndAuthor_Email(id, authorEmail)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
    }

    @Transactional
    public PostResponse createPost(String title, String body, List<String> tags, String authorEmail) {
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        Post post = new Post(title, body, author);
        post.setTags(normalizeTags(tags));
        return PostResponse.from(postRepository.save(post));
    }

    @Transactional
    public PostResponse updatePost(
            Long id, String title, String body, List<String> tags, String authorEmail) {
        Post post = getPostEntityById(id, authorEmail);
        post.setTitle(title);
        post.setBody(body);
        post.setTags(normalizeTags(tags));
        return PostResponse.from(postRepository.save(post));
    }

    @Transactional
    public void deletePost(Long id, String authorEmail) {
        Post post = getPostEntityById(id, authorEmail);
        postRepository.delete(post);
    }

    private Set<String> normalizeTags(List<String> tags) {
        Map<String, String> uniqueTags = new LinkedHashMap<>();
        if (tags != null) {
            tags.stream()
                    .map(String::trim)
                    .filter(tag -> !tag.isEmpty())
                    .forEach(tag -> uniqueTags.putIfAbsent(tag.toLowerCase(Locale.ROOT), tag));
        }
        return new LinkedHashSet<>(uniqueTags.values());
    }
}