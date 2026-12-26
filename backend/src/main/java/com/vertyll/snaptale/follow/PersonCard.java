package com.vertyll.snaptale.follow;

import org.jspecify.annotations.Nullable;

import com.vertyll.snaptale.common.Identifier;
import com.vertyll.snaptale.user.UserSummary;

/** A person with whether the reader follows them. */
public record PersonCard(@Identifier long id, String name, @Nullable String avatarUrl, boolean followedByMe) {

    public static PersonCard of(UserSummary user, boolean followedByMe) {
        return new PersonCard(user.id(), user.name(), user.avatarUrl(), followedByMe);
    }
}
