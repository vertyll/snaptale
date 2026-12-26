package com.vertyll.snaptale.post;

import java.time.Instant;

import com.vertyll.snaptale.common.Identifier;
import com.vertyll.snaptale.user.UserSummary;

record CommentView(@Identifier long id, String text, Instant createdAt, UserSummary author) {
}
