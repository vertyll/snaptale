-- The likes of one person, the people they follow and those who follow them are read from the newest, so the indexes hold
-- the time too. A new index that starts with the column of a foreign key serves the key as well, and takes the place of
-- the old one.
ALTER TABLE post_like
    ADD INDEX idx_post_like_user_id_created_at (user_id, created_at),
    DROP INDEX idx_post_like_user_id;

ALTER TABLE follow
    ADD INDEX idx_follow_follower_id_created_at (follower_id, created_at),
    ADD INDEX idx_follow_followed_id_created_at (followed_id, created_at),
    DROP INDEX idx_follow_followed_id;
