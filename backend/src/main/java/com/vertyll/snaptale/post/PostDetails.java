package com.vertyll.snaptale.post;

import org.jspecify.annotations.Nullable;

/**
 * A post with its neighbors among the posts of its author.
 *
 * @param newer
 *     the post after it, or {@code null} for the newest
 * @param older
 *     the post before it, or {@code null} for the oldest
 */
record PostDetails(PostCard post, @Nullable PostReference newer, @Nullable PostReference older) {
}
