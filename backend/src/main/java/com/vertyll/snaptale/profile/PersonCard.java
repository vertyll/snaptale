package com.vertyll.snaptale.profile;

import org.jspecify.annotations.Nullable;

import com.vertyll.snaptale.user.UserSummary;

record PersonCard(long id, String name, @Nullable String avatarUrl, boolean followedByMe) {

    static PersonCard of(UserSummary user, boolean followedByMe) {
        return new PersonCard(user.id(), user.name(), user.avatarUrl(), followedByMe);
    }
}
