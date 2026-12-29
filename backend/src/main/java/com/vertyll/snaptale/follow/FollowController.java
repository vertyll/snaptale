package com.vertyll.snaptale.follow;

import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vertyll.snaptale.common.CursorPage;
import com.vertyll.snaptale.common.ListResponse;
import com.vertyll.snaptale.common.PageQuery;
import com.vertyll.snaptale.security.CurrentUser;
import com.vertyll.snaptale.security.Viewer;
import com.vertyll.snaptale.user.UserSummary;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@Tag(name = "Follows", description = "Whom the signed-in person follows")
@RequiredArgsConstructor
class FollowController {

    private final FollowGraph graph;

    @GetMapping("/me/following")
    @Operation(summary = "Get the people the signed-in person follows")
    CursorPage<UserSummary> following(CurrentUser user, @Valid @ParameterObject PageQuery page) {
        return graph.followedBy(user.id(), page);
    }

    @GetMapping("/users/suggested")
    @Operation(summary = "Suggest people to follow")
    ListResponse<UserSummary> suggested(Viewer viewer) {
        return new ListResponse<>(graph.suggestedTo(viewer));
    }

    @PutMapping("/me/following/{userId}")
    @Operation(summary = "Follow a person")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void follow(CurrentUser user, @PathVariable long userId) {
        graph.follow(user.id(), userId);
    }

    @DeleteMapping("/me/following/{userId}")
    @Operation(summary = "Stop following a person")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void unfollow(CurrentUser user, @PathVariable long userId) {
        graph.unfollow(user.id(), userId);
    }
}
