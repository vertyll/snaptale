package com.vertyll.snaptale.post;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    @Query("""
            SELECT c FROM CommentEntity c
            WHERE c.postId = :postId
              AND c.createdAt <= :createdAt AND (c.createdAt < :createdAt OR c.id < :id)
            ORDER BY c.createdAt DESC, c.id DESC""")
    List<CommentEntity> findByPost(long postId, Instant createdAt, long id, Limit limit);

    @Query("""
            SELECT new com.vertyll.snaptale.post.PostCount(c.postId, COUNT(c))
            FROM CommentEntity c WHERE c.postId IN :postIds GROUP BY c.postId""")
    List<PostCount> countByPostIds(Collection<Long> postIds);
}
