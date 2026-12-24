package com.vertyll.snaptale.follow;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface FollowRepository extends JpaRepository<FollowEntity, FollowId> {

    long countByIdFollowedId(long followedId);

    long countByIdFollowerId(long followerId);

    @Query("""
            SELECT f FROM FollowEntity f
            WHERE f.id.followerId = :followerId
              AND f.createdAt <= :createdAt AND (f.createdAt < :createdAt OR f.id.followedId < :followedId)
            ORDER BY f.createdAt DESC, f.id.followedId DESC""")
    List<FollowEntity> findByFollower(long followerId, Instant createdAt, long followedId, Limit limit);

    @Query("""
            SELECT f FROM FollowEntity f
            WHERE f.id.followedId = :followedId
              AND f.createdAt <= :createdAt AND (f.createdAt < :createdAt OR f.id.followerId < :followerId)
            ORDER BY f.createdAt DESC, f.id.followerId DESC""")
    List<FollowEntity> findByFollowed(long followedId, Instant createdAt, long followerId, Limit limit);

    @Query("SELECT f.id.followedId FROM FollowEntity f WHERE f.id.followerId = :followerId AND f.id.followedId IN :ids")
    List<Long> findFollowedAmong(long followerId, Collection<Long> ids);

    @Query("SELECT f.id.followedId FROM FollowEntity f WHERE f.id.followerId = :followerId")
    List<Long> findFollowedIds(long followerId);
}
