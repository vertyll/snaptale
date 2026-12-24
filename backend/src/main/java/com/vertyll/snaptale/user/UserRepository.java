package com.vertyll.snaptale.user;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;

interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByKeycloakId(String keycloakId);

    @Query("""
            SELECT u FROM UserEntity u
            WHERE REPLACE(u.name, ' ', '') LIKE CONCAT('%', :#{escape(#part)}, '%') ESCAPE :#{escapeCharacter()}
              AND u.createdAt <= :createdAt AND (u.createdAt < :createdAt OR u.id < :id)
            ORDER BY u.createdAt DESC, u.id DESC""")
    List<UserEntity> findByNameWithoutSpaces(String part, Instant createdAt, long id, Limit limit);

    @NativeQuery("SELECT * FROM user_account WHERE id NOT IN (:excludedIds) ORDER BY RAND() LIMIT :limit")
    List<UserEntity> findRandom(Collection<Long> excludedIds, int limit);
}
