package com.example.posts.post;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findAllByAuthor_Email(String email, Pageable pageable);

    Page<Post> findAllByAuthor_EmailAndTitleContainingIgnoreCase(
            String email, String title, Pageable pageable);

    Optional<Post> findByIdAndAuthor_Email(Long id, String email);
}