package com.vertyll.snaptale.post;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vertyll.snaptale.common.Cursor;
import com.vertyll.snaptale.common.CursorPage;
import com.vertyll.snaptale.security.CurrentUser;

import lombok.RequiredArgsConstructor;

/** The posts picked for the signed-in user: of the people they follow, and those they liked. */
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
class MyFeedController {

    private final PostCatalog posts;

    @GetMapping("/feed")
    CursorPage<PostCard> followed(CurrentUser user, @RequestParam(defaultValue = "") Cursor after) {
        return posts.byFollowed(user.id(), after);
    }

    @GetMapping("/likes")
    CursorPage<PostCard> liked(CurrentUser user, @RequestParam(defaultValue = "") Cursor after) {
        return posts.likedBy(user.id(), after);
    }
}
