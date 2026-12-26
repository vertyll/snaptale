package com.vertyll.snaptale.post;

import java.time.Instant;

import com.vertyll.snaptale.common.Identifier;
import com.vertyll.snaptale.follow.PersonCard;

public record PostCard(
    @Identifier long id,
    String text,
    String videoUrl,
    Instant createdAt,
    PersonCard author,
    long likeCount,
    long commentCount,
    boolean likedByMe
) {
}
