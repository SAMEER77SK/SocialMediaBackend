package com.example.social.media.repository;

import com.example.social.media.model.Post;
import com.example.social.media.model.PostContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostContentRepository extends JpaRepository<PostContent, Long> {
    List<PostContent> findByPost(Post post);
}

