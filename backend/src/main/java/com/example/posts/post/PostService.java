package com.example.posts.post;

import java.util.List;

import com.example.posts.user.User;
import com.example.posts.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostService(PostRepository postRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    public List<Post> getAllPosts(String authorEmail) {
        return postRepository.findAllByAuthor_EmailOrderByIdAsc(authorEmail);
    }

    public Post getPostById(Long id, String authorEmail) {
        return postRepository.findByIdAndAuthor_Email(id, authorEmail)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
    }

    @Transactional
    public Post createPost(String title, String body, String authorEmail) {
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        return postRepository.save(new Post(title, body, author));
    }

    @Transactional
    public Post updatePost(Long id, String title, String body, String authorEmail) {
        Post post = getPostById(id, authorEmail);
        post.setTitle(title);
        post.setBody(body);
        return postRepository.save(post);
    }

    @Transactional
    public void deletePost(Long id, String authorEmail) {
        Post post = getPostById(id, authorEmail);
        postRepository.delete(post);
    }
}