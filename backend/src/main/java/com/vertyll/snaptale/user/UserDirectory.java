package com.vertyll.snaptale.user;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vertyll.snaptale.common.Cursor;
import com.vertyll.snaptale.common.CursorPage;
import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.NotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserDirectory {

    private static final long NO_USER = -1;

    private static final int PAGE_SIZE = 10;

    private final UserRepository repository;

    public boolean exists(long userId) {
        return repository.existsById(userId);
    }

    public UserProfile profile(long userId) {
        return UserProfile.of(get(userId));
    }

    public Map<Long, UserSummary> summaries(Collection<Long> userIds) {
        return repository.findAllById(userIds)
            .stream()
            .map(UserSummary::of)
            .collect(Collectors.toUnmodifiableMap(UserSummary::id, Function.identity()));
    }

    public List<UserSummary> randomExcept(Collection<Long> excludedIds, int limit) {
        Collection<Long> excluded = excludedIds.isEmpty() ? List.of(NO_USER) : excludedIds;
        return repository.findRandom(excluded, limit).stream().map(UserSummary::of).toList();
    }

    /** People by a part of their name, written as it is or as the handle made of it, such as `@adalovelace`. */
    public CursorPage<UserSummary> search(String query, Cursor after) {
        String name = query.strip().replaceFirst("^@", "").replace(" ", "");
        Limit read = Limit.of(CursorPage.read(PAGE_SIZE));
        return CursorPage.of(
            repository.findByNameWithoutSpaces(name, after.createdAt(), after.id(), read),
            PAGE_SIZE,
            user -> new Cursor(user.getCreatedAt(), user.requireId()),
            shown -> shown.stream().map(UserSummary::of).toList()
        );
    }

    UserEntity get(long userId) {
        return repository.findById(userId).orElseThrow(() -> new NotFoundException(MessageKeys.USER_NOT_FOUND));
    }
}
