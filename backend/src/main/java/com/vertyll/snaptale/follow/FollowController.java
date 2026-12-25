package com.vertyll.snaptale.follow;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vertyll.snaptale.common.Cursor;
import com.vertyll.snaptale.common.CursorPage;
import com.vertyll.snaptale.common.ListResponse;
import com.vertyll.snaptale.security.CurrentUser;
import com.vertyll.snaptale.security.Viewer;
import com.vertyll.snaptale.user.UserSummary;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
class FollowController {

    private final FollowGraph graph;

    @GetMapping("/api/me/following")
    CursorPage<UserSummary> following(CurrentUser user, @RequestParam(defaultValue = "") Cursor after) {
        return graph.followedBy(user.id(), after);
    }

    @GetMapping("/api/users/suggested")
    ListResponse<UserSummary> suggested(Viewer viewer) {
        return new ListResponse<>(graph.suggestedTo(viewer));
    }

    @PutMapping("/api/users/{userId}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void follow(CurrentUser user, @PathVariable long userId) {
        graph.follow(user.id(), userId);
    }

    @DeleteMapping("/api/users/{userId}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void unfollow(CurrentUser user, @PathVariable long userId) {
        graph.unfollow(user.id(), userId);
    }
}
