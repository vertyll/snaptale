package com.vertyll.snaptale.profile;

import java.util.List;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vertyll.snaptale.common.Cursor;
import com.vertyll.snaptale.common.CursorPage;
import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.ValidationLimits;
import com.vertyll.snaptale.follow.FollowGraph;
import com.vertyll.snaptale.follow.PersonCard;
import com.vertyll.snaptale.post.PostCard;
import com.vertyll.snaptale.post.PostCatalog;
import com.vertyll.snaptale.security.Viewer;
import com.vertyll.snaptale.user.UserDirectory;
import com.vertyll.snaptale.user.UserSummary;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
class ProfileController {

    private final UserDirectory users;
    private final FollowGraph follows;
    private final PostCatalog posts;

    @GetMapping
    @Transactional(readOnly = true)
    CursorPage<PersonCard> search(
        Viewer viewer,
        @RequestParam @NotBlank(
            message = MessageKeys.REQUIRED
        ) @Size(max = ValidationLimits.SEARCH_MAX_LENGTH, message = MessageKeys.TOO_LONG) String query,
        @RequestParam(defaultValue = "") Cursor after
    ) {
        return cards(users.search(query, after), viewer);
    }

    @GetMapping("/{userId}")
    @Transactional(readOnly = true)
    ProfileResponse profile(Viewer viewer, @PathVariable long userId) {
        return new ProfileResponse(
            users.profile(userId),
            follows.counts(userId),
            posts.likesOf(userId),
            follows.follows(viewer, userId)
        );
    }

    @GetMapping("/{userId}/posts")
    CursorPage<PostCard> posts(
        Viewer viewer,
        @PathVariable long userId,
        @RequestParam(defaultValue = "") Cursor after
    ) {
        return posts.byAuthor(userId, after, viewer);
    }

    @GetMapping("/{userId}/following")
    @Transactional(readOnly = true)
    CursorPage<PersonCard> following(
        Viewer viewer,
        @PathVariable long userId,
        @RequestParam(defaultValue = "") Cursor after
    ) {
        return cards(follows.followedBy(userId, after), viewer);
    }

    @GetMapping("/{userId}/followers")
    @Transactional(readOnly = true)
    CursorPage<PersonCard> followers(
        Viewer viewer,
        @PathVariable long userId,
        @RequestParam(defaultValue = "") Cursor after
    ) {
        return cards(follows.followersOf(userId, after), viewer);
    }

    private CursorPage<PersonCard> cards(CursorPage<UserSummary> people, Viewer viewer) {
        Set<Long> followed = follows.followedAmong(viewer, people.items().stream().map(UserSummary::id).toList());
        List<PersonCard> cards =
                people.items().stream().map(user -> PersonCard.of(user, followed.contains(user.id()))).toList();
        return new CursorPage<>(cards, people.next());
    }
}
