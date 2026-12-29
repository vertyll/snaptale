package com.vertyll.snaptale.post;

import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vertyll.snaptale.common.CursorPage;
import com.vertyll.snaptale.common.PageQuery;
import com.vertyll.snaptale.security.CurrentUser;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/** The posts picked for the signed-in user: of the people they follow, and those they liked. */
@RestController
@Tag(name = "Feed", description = "The posts of the followed people, and the liked ones")
@RequestMapping("/me")
@RequiredArgsConstructor
class MyFeedController {

    private final PostCatalog posts;
    private final PostService service;

    @GetMapping("/feed")
    @Operation(summary = "Get the posts of the followed people")
    CursorPage<PostCard> followed(CurrentUser user, @Valid @ParameterObject PageQuery page) {
        return posts.byFollowed(user.id(), page);
    }

    @GetMapping("/likes")
    @Operation(summary = "Get the liked posts")
    CursorPage<PostCard> liked(CurrentUser user, @Valid @ParameterObject PageQuery page) {
        return posts.likedBy(user.id(), page);
    }

    @PutMapping("/likes/{postId}")
    @Operation(summary = "Like a post")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void like(CurrentUser user, @PathVariable long postId) {
        service.like(postId, user.id());
    }

    @DeleteMapping("/likes/{postId}")
    @Operation(summary = "Take back the like of a post")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void unlike(CurrentUser user, @PathVariable long postId) {
        service.unlike(postId, user.id());
    }
}
