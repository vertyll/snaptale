package com.vertyll.snaptale.post;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vertyll.snaptale.common.Cursor;
import com.vertyll.snaptale.common.CursorPage;
import com.vertyll.snaptale.common.PageQuery;
import com.vertyll.snaptale.follow.FollowGraph;
import com.vertyll.snaptale.security.Viewer;

import lombok.RequiredArgsConstructor;

/** The lists of posts, each from the newest and a page at a time. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostCatalog {

    static final int PAGE_SIZE = 12;

    private final PostRepository posts;
    private final LikeRepository likes;
    private final PostCards cards;
    private final FollowGraph follows;

    public CursorPage<PostCard> byAuthor(long authorId, PageQuery page, Viewer viewer) {
        return page(
            posts.findByAuthors(List.of(authorId), page.from().createdAt(), page.from().id(), page.read(PAGE_SIZE)),
            page,
            viewer
        );
    }

    /** How many likes the posts of an author have together. */
    public long likesOf(long authorId) {
        return likes.countByAuthorId(authorId);
    }

    CursorPage<PostCard> all(PageQuery page, Viewer viewer) {
        return page(posts.findNewest(page.from().createdAt(), page.from().id(), page.read(PAGE_SIZE)), page, viewer);
    }

    CursorPage<PostCard> search(String text, PageQuery page, Viewer viewer) {
        return page(
            posts.findByText(text.strip(), page.from().createdAt(), page.from().id(), page.read(PAGE_SIZE)),
            page,
            viewer
        );
    }

    CursorPage<PostCard> byFollowed(long userId, PageQuery page) {
        List<Long> authors = follows.followedIds(userId);
        return page(
            posts.findByAuthors(authors, page.from().createdAt(), page.from().id(), page.read(PAGE_SIZE)),
            page,
            Viewer.of(userId)
        );
    }

    /** The posts a user liked, from the one liked last. */
    CursorPage<PostCard> likedBy(long userId, PageQuery page) {
        return CursorPage.of(
            likes.findByUser(userId, page.from().createdAt(), page.from().id(), page.read(PAGE_SIZE)),
            page.size(PAGE_SIZE),
            like -> new Cursor(like.getCreatedAt(), like.getId().postId()),
            shown -> {
                List<Long> ids = shown.stream().map(like -> like.getId().postId()).toList();
                Map<Long, PostEntity> liked = posts.findAllById(ids)
                    .stream()
                    .collect(Collectors.toUnmodifiableMap(PostEntity::requireId, Function.identity()));
                return cards.of(ids.stream().map(liked::get).filter(Objects::nonNull).toList(), Viewer.of(userId));
            }
        );
    }

    private CursorPage<PostCard> page(List<PostEntity> read, PageQuery page, Viewer viewer) {
        return CursorPage.of(
            read,
            page.size(PAGE_SIZE),
            post -> new Cursor(post.getCreatedAt(), post.requireId()),
            shown -> cards.of(shown, viewer)
        );
    }
}
