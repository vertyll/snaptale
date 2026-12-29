package com.vertyll.snaptale.profile;

import java.util.List;
import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vertyll.snaptale.common.CursorPage;
import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.PageQuery;
import com.vertyll.snaptale.common.ValidationLimits;
import com.vertyll.snaptale.follow.FollowGraph;
import com.vertyll.snaptale.follow.PersonCard;
import com.vertyll.snaptale.post.PostCard;
import com.vertyll.snaptale.post.PostCatalog;
import com.vertyll.snaptale.security.Viewer;
import com.vertyll.snaptale.user.UserDirectory;
import com.vertyll.snaptale.user.UserSummary;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@Tag(name = "People", description = "The people and their profiles")
@RequestMapping("/users")
@RequiredArgsConstructor
class ProfileController {

    private final UserDirectory users;
    private final FollowGraph follows;
    private final PostCatalog posts;

    @GetMapping
    @Operation(summary = "Search the people")
    @Transactional(readOnly = true)
    CursorPage<PersonCard> search(
        Viewer viewer,
        @RequestParam @NotBlank(
            message = MessageKeys.REQUIRED
        ) @Size(max = ValidationLimits.SEARCH_MAX_LENGTH, message = MessageKeys.TOO_LONG) String q,
        @Valid @ParameterObject PageQuery page
    ) {
        return cards(users.search(q, page), viewer);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get the profile of a person")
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
    @Operation(summary = "Get the posts of a person")
    CursorPage<PostCard> posts(Viewer viewer, @PathVariable long userId, @Valid @ParameterObject PageQuery page) {
        return posts.byAuthor(userId, page, viewer);
    }

    @GetMapping("/{userId}/following")
    @Operation(summary = "Get the people a person follows")
    @Transactional(readOnly = true)
    CursorPage<PersonCard> following(Viewer viewer, @PathVariable long userId, @Valid @ParameterObject PageQuery page) {
        return cards(follows.followedBy(userId, page), viewer);
    }

    @GetMapping("/{userId}/followers")
    @Operation(summary = "Get the people who follow a person")
    @Transactional(readOnly = true)
    CursorPage<PersonCard> followers(Viewer viewer, @PathVariable long userId, @Valid @ParameterObject PageQuery page) {
        return cards(follows.followersOf(userId, page), viewer);
    }

    private CursorPage<PersonCard> cards(CursorPage<UserSummary> people, Viewer viewer) {
        Set<Long> followed = follows.followedAmong(viewer, people.items().stream().map(UserSummary::id).toList());
        List<PersonCard> cards =
                people.items().stream().map(user -> PersonCard.of(user, followed.contains(user.id()))).toList();
        return new CursorPage<>(cards, people.next());
    }
}
