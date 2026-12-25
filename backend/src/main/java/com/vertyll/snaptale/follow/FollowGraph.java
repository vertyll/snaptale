package com.vertyll.snaptale.follow;

import java.time.Clock;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.ToLongFunction;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vertyll.snaptale.common.Cursor;
import com.vertyll.snaptale.common.CursorPage;
import com.vertyll.snaptale.common.InvalidRequestException;
import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.NotFoundException;
import com.vertyll.snaptale.common.PageQuery;
import com.vertyll.snaptale.security.Viewer;
import com.vertyll.snaptale.user.UserDirectory;
import com.vertyll.snaptale.user.UserSummary;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FollowGraph {

    static final int PAGE_SIZE = 10;

    private static final int SUGGESTED_USERS = 5;

    private final FollowRepository repository;
    private final UserDirectory users;
    private final Clock clock;

    public FollowCounts counts(long userId) {
        return new FollowCounts(repository.countByIdFollowedId(userId), repository.countByIdFollowerId(userId));
    }

    public boolean follows(Viewer viewer, long userId) {
        return viewer.userId().map(followerId -> repository.existsById(new FollowId(followerId, userId))).orElse(false);
    }

    public List<Long> followedIds(long followerId) {
        return repository.findFollowedIds(followerId);
    }

    /** People the viewer may want to follow: not themselves, nor those they follow already. */
    List<UserSummary> suggestedTo(Viewer viewer) {
        List<Long> known = viewer.userId()
            .map(userId -> Stream.concat(Stream.of(userId), followedIds(userId).stream()).toList())
            .orElse(List.of());
        return users.randomExcept(known, SUGGESTED_USERS);
    }

    /** Those of the given users whom the viewer follows. */
    public Set<Long> followedAmong(Viewer viewer, Collection<Long> userIds) {
        return viewer.userId()
            .map(followerId -> Set.copyOf(repository.findFollowedAmong(followerId, userIds)))
            .orElse(Set.of());
    }

    /** The people a user follows, from the one followed last. */
    public CursorPage<UserSummary> followedBy(long userId, PageQuery page) {
        List<FollowEntity> read =
                repository.findByFollower(userId, page.from().createdAt(), page.from().id(), page.read(PAGE_SIZE));
        return page(read, page, FollowId::followedId);
    }

    /** The people who follow a user, from the one who came last. */
    public CursorPage<UserSummary> followersOf(long userId, PageQuery page) {
        List<FollowEntity> read =
                repository.findByFollowed(userId, page.from().createdAt(), page.from().id(), page.read(PAGE_SIZE));
        return page(read, page, FollowId::followerId);
    }

    @Transactional
    void follow(long followerId, long followedId) {
        if (followerId == followedId) {
            throw new InvalidRequestException(MessageKeys.FOLLOW_SELF);
        }
        if (!users.exists(followedId)) {
            throw new NotFoundException(MessageKeys.USER_NOT_FOUND);
        }
        FollowId id = new FollowId(followerId, followedId);
        if (!repository.existsById(id)) {
            repository.save(new FollowEntity(id, clock.instant()));
        }
    }

    @Transactional
    void unfollow(long followerId, long followedId) {
        repository.deleteById(new FollowId(followerId, followedId));
    }

    private CursorPage<UserSummary> page(List<FollowEntity> read, PageQuery page, ToLongFunction<FollowId> person) {
        return CursorPage.of(
            read,
            page.size(PAGE_SIZE),
            follow -> new Cursor(follow.getCreatedAt(), person.applyAsLong(follow.getId())),
            shown -> {
                List<Long> ids = shown.stream().map(follow -> person.applyAsLong(follow.getId())).toList();
                Map<Long, UserSummary> summaries = users.summaries(ids);
                return ids.stream().map(summaries::get).filter(Objects::nonNull).toList();
            }
        );
    }
}
