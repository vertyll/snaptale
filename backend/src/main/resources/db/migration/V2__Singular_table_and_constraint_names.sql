-- Names the tables in the singular and every constraint and index as the database rule does. `user` and `like`
-- are reserved words, so the accounts are `user_account` and a like is `post_like`. MySQL renames neither a foreign
-- key nor a check constraint, so each is dropped and added again under its new name; the index a foreign key uses
-- stays, and is renamed with the others.

ALTER TABLE posts DROP FOREIGN KEY fk_posts_user;
ALTER TABLE comments DROP FOREIGN KEY fk_comments_post, DROP FOREIGN KEY fk_comments_user;
ALTER TABLE likes DROP FOREIGN KEY fk_likes_post, DROP FOREIGN KEY fk_likes_user;
ALTER TABLE follows DROP FOREIGN KEY fk_follows_follower, DROP FOREIGN KEY fk_follows_followed;
ALTER TABLE follows DROP CHECK ck_follows_not_self;

RENAME TABLE users TO user_account,
    posts TO post,
    comments TO comment,
    likes TO post_like,
    follows TO follow;

ALTER TABLE user_account RENAME INDEX uk_users_keycloak_id TO uk_user_account_keycloak_id;

ALTER TABLE post
    RENAME INDEX ix_posts_created TO idx_post_created_at_id,
    RENAME INDEX ix_posts_user_created TO idx_post_user_id_created_at,
    ADD CONSTRAINT fk_post_user FOREIGN KEY (user_id) REFERENCES user_account (id) ON DELETE CASCADE;

ALTER TABLE comment
    RENAME INDEX ix_comments_post_created TO idx_comment_post_id_created_at,
    RENAME INDEX fk_comments_user TO idx_comment_user_id,
    ADD CONSTRAINT fk_comment_post FOREIGN KEY (post_id) REFERENCES post (id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES user_account (id) ON DELETE CASCADE;

ALTER TABLE post_like
    RENAME INDEX ix_likes_user TO idx_post_like_user_id,
    ADD CONSTRAINT fk_post_like_post FOREIGN KEY (post_id) REFERENCES post (id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_post_like_user FOREIGN KEY (user_id) REFERENCES user_account (id) ON DELETE CASCADE;

ALTER TABLE follow
    RENAME INDEX ix_follows_followed TO idx_follow_followed_id,
    ADD CONSTRAINT chk_follow_follower_id_not_self CHECK (follower_id <> followed_id),
    ADD CONSTRAINT fk_follow_follower FOREIGN KEY (follower_id) REFERENCES user_account (id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_follow_followed FOREIGN KEY (followed_id) REFERENCES user_account (id) ON DELETE CASCADE;
