package com.vertyll.snaptale.user;

import org.jspecify.annotations.Nullable;

import com.vertyll.snaptale.common.Identifier;
import com.vertyll.snaptale.media.MediaStorage;

/**
 * Who is signed in.
 *
 * @param administrator
 *     whether the person may word the texts of the interface
 */
record MeResponse(@Nullable Me user, boolean administrator) {

    static MeResponse anonymous() {
        return new MeResponse(null, false);
    }

    record Me(@Identifier long id, String name, String email, @Nullable String bio, @Nullable String avatarUrl) {

        static Me of(UserEntity user) {
            return new Me(
                user.requireId(),
                user.getName(),
                user.getEmail(),
                user.getBio(),
                MediaStorage.publicUrl(user.getAvatarPath())
            );
        }
    }
}
