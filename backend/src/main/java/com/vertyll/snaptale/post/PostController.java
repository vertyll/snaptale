package com.vertyll.snaptale.post;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.vertyll.snaptale.common.CursorPage;
import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.PageQuery;
import com.vertyll.snaptale.common.RequestAddress;
import com.vertyll.snaptale.common.ValidationLimits;
import com.vertyll.snaptale.security.CurrentUser;
import com.vertyll.snaptale.security.Viewer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/** Its {@code Location} is relative to the request, whose path a proxy in front may have shortened. */
@RestController
@Tag(name = "Posts", description = "The posts and their comments")
@RequestMapping("/posts")
@RequiredArgsConstructor
class PostController {

    private final PostService service;
    private final RequestAddress address;
    private final PostCatalog catalog;

    /** Every post, or with {@code q} those whose text holds it. */
    @GetMapping
    @Operation(summary = "Get the posts, or search them")
    CursorPage<PostCard> posts(
        Viewer viewer,
        @RequestParam(
            defaultValue = ""
        ) @Size(max = ValidationLimits.SEARCH_MAX_LENGTH, message = MessageKeys.TOO_LONG) String q,
        @Valid @ParameterObject PageQuery page
    ) {
        return q.isBlank() ? catalog.all(page, viewer) : catalog.search(q, page, viewer);
    }

    @GetMapping("/{postId}")
    @Operation(summary = "Get a post")
    PostDetails details(Viewer viewer, @PathVariable long postId) {
        return service.details(postId, viewer);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Add a post")
    @ApiResponse(
        responseCode = "201",
        description = "Created",
        useReturnTypeSchema = true,
        headers = {
            @Header(name = HttpHeaders.LOCATION, ref = "#/components/headers/Location")
        }
    )
    ResponseEntity<PostCard> create(
        CurrentUser user,
        @Valid @ModelAttribute NewPostForm form,
        @RequestPart(name = "video", required = false) @Nullable MultipartFile video
    ) {
        PostCard post = service.create(user.id(), form, video);
        return ResponseEntity.created(address.of(post.id())).body(post);
    }

    @DeleteMapping("/{postId}")
    @Operation(summary = "Delete a post")
    @ApiResponse(responseCode = "204", description = "No Content")
    @ApiResponse(responseCode = "403", description = "The post is of somebody else.")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(CurrentUser user, @PathVariable long postId) {
        service.delete(postId, user.id());
    }

    @GetMapping("/{postId}/comments")
    @Operation(summary = "Get the comments of a post")
    CursorPage<CommentView> comments(@PathVariable long postId, @Valid @ParameterObject PageQuery page) {
        return service.comments(postId, page);
    }

    @PostMapping("/{postId}/comments")
    @Operation(summary = "Comment on a post")
    @ApiResponse(
        responseCode = "201",
        description = "Created",
        useReturnTypeSchema = true,
        headers = {
            @Header(name = HttpHeaders.LOCATION, ref = "#/components/headers/Location")
        }
    )
    ResponseEntity<CommentView> comment(
        CurrentUser user,
        @PathVariable long postId,
        @Valid @RequestBody CommentRequest request
    ) {
        CommentView comment = service.comment(postId, user.id(), request);
        return ResponseEntity.created(address.of(comment.id())).body(comment);
    }

    @DeleteMapping("/{postId}/comments/{commentId}")
    @Operation(summary = "Delete a comment")
    @ApiResponse(responseCode = "204", description = "No Content")
    @ApiResponse(responseCode = "403", description = "The comment is of somebody else.")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteComment(CurrentUser user, @PathVariable long postId, @PathVariable long commentId) {
        service.deleteComment(postId, commentId, user.id());
    }
}
