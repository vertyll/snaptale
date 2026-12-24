package com.vertyll.snaptale.post;

import org.jspecify.annotations.Nullable;

/**
 * A post with its neighbors among the posts of its author.
 *
 * @param newerId
 *     the post after it, or {@code null} for the newest
 * @param olderId
 *     the post before it, or {@code null} for the oldest
 */
record PostDetails(PostCard post, @Nullable Long newerId, @Nullable Long olderId) {
}
