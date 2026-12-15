package com.example.posts.post;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findAllByAuthor_EmailOrderByIdAsc(String email);

    Optional<Post> findByIdAndAuthor_Email(Long id, String email);
}