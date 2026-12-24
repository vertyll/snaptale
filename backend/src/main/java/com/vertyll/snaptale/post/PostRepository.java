package com.vertyll.snaptale.post;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Each list goes from the newest and starts after a time and an id, which together name one place in it. */
interface PostRepository extends JpaRepository<PostEntity, Long> {

    @Query("""
            SELECT p FROM PostEntity p
            WHERE p.createdAt <= :createdAt AND (p.createdAt < :createdAt OR p.id < :id)
            ORDER BY p.createdAt DESC, p.id DESC""")
    List<PostEntity> findNewest(Instant createdAt, long id, Limit limit);

    @Query("""
            SELECT p FROM PostEntity p
            WHERE p.authorId IN :authorIds
              AND p.createdAt <= :createdAt AND (p.createdAt < :createdAt OR p.id < :id)
            ORDER BY p.createdAt DESC, p.id DESC""")
    List<PostEntity> findByAuthors(Collection<Long> authorIds, Instant createdAt, long id, Limit limit);

    @Query("""
            SELECT p FROM PostEntity p
            WHERE p.text LIKE CONCAT('%', :#{escape(#text)}, '%') ESCAPE :#{escapeCharacter()}
              AND p.createdAt <= :createdAt AND (p.createdAt < :createdAt OR p.id < :id)
            ORDER BY p.createdAt DESC, p.id DESC""")
    List<PostEntity> findByText(String text, Instant createdAt, long id, Limit limit);

    @Query("""
            SELECT p.id FROM PostEntity p
            WHERE p.authorId = :authorId
              AND p.createdAt <= :createdAt AND (p.createdAt < :createdAt OR p.id < :id)
            ORDER BY p.createdAt DESC, p.id DESC""")
    List<Long> findOlderIds(long authorId, Instant createdAt, long id, Limit limit);

    @Query("""
            SELECT p.id FROM PostEntity p
            WHERE p.authorId = :authorId
              AND p.createdAt >= :createdAt AND (p.createdAt > :createdAt OR p.id > :id)
            ORDER BY p.createdAt, p.id""")
    List<Long> findNewerIds(long authorId, Instant createdAt, long id, Limit limit);
}
