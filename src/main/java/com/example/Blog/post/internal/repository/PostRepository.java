package com.example.Blog.post.internal.repository;

import com.example.Blog.post.api.enums.PostStatus;
import com.example.Blog.post.internal.domain.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {
    List<Post> findAllByStatus(PostStatus status);

    List<Post> findAllByStatusAndCategoryId(PostStatus status, UUID categoryId);

    List<Post> findAllByAuthorIdAndStatus(UUID authorId, PostStatus status);

    @Query("SELECT p FROM Post p JOIN p.tagIds t WHERE p.status = :status AND t = :tagId")
    List<Post> findAllByStatusAndTagId(@Param("status") PostStatus status, @Param("tagId") UUID tagId);

    @Query("SELECT p FROM Post p JOIN p.tagIds t WHERE p.status = :status AND p.categoryId = :categoryId AND t = :tagId")
    List<Post> findAllByStatusAndCategoryIdAndTagId(@Param("status") PostStatus status,
                                                    @Param("categoryId") UUID categoryId,
                                                    @Param("tagId") UUID tagId);

    boolean existsByCategoryId(UUID categoryId);

    long countByStatusAndCategoryId(PostStatus status, UUID categoryId);

    boolean existsByTagIdsContaining(UUID tagId);

    @Query("SELECT COUNT(p) FROM Post p JOIN p.tagIds t WHERE p.status = :status AND t = :tagId")
    long countByStatusAndTagId(@Param("status") PostStatus status, @Param("tagId") UUID tagId);
}
