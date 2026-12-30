package com.vertyll.snaptale.common;

import org.springframework.http.HttpStatus;

/**
 * Every kind of problem the API answers with: its status and its code, the key of its text in the translations. Each is
 * described in {@code docs/problems.md}.
 */
public enum ErrorCode {

    INVALID_FORM(HttpStatus.BAD_REQUEST, "errors.invalidForm"),
    DUPLICATE_ENTRY(HttpStatus.CONFLICT, "errors.duplicateEntry"),
    UPLOAD_TOO_LARGE(HttpStatus.CONTENT_TOO_LARGE, "errors.uploadTooLarge"),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "errors.user.notFound"),
    FOLLOW_SELF(HttpStatus.BAD_REQUEST, "errors.follow.self"),
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "errors.post.notFound"),
    POST_NOT_OWNER(HttpStatus.FORBIDDEN, "errors.post.notOwner"),
    COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "errors.comment.notFound"),
    COMMENT_NOT_OWNER(HttpStatus.FORBIDDEN, "errors.comment.notOwner"),
    MEDIA_VIDEO_REQUIRED(HttpStatus.BAD_REQUEST, "errors.media.videoRequired"),
    MEDIA_VIDEO_UNSUPPORTED(HttpStatus.BAD_REQUEST, "errors.media.videoUnsupported"),
    MEDIA_VIDEO_TOO_LARGE(HttpStatus.BAD_REQUEST, "errors.media.videoTooLarge"),
    MEDIA_IMAGE_REQUIRED(HttpStatus.BAD_REQUEST, "errors.media.imageRequired"),
    MEDIA_IMAGE_UNSUPPORTED(HttpStatus.BAD_REQUEST, "errors.media.imageUnsupported"),
    MEDIA_IMAGE_TOO_LARGE(HttpStatus.BAD_REQUEST, "errors.media.imageTooLarge"),
    MEDIA_CROP_INVALID(HttpStatus.BAD_REQUEST, "errors.media.cropInvalid"),
    TRANSLATION_NOT_FOUND(HttpStatus.NOT_FOUND, "errors.translation.notFound"),
    TRANSLATION_LANGUAGE_NOT_FOUND(HttpStatus.NOT_FOUND, "errors.translation.languageNotFound"),
    TRANSLATION_LOCKED(HttpStatus.CONFLICT, "errors.translation.locked"),
    TRANSLATION_EMPTY(HttpStatus.BAD_REQUEST, "errors.translation.emptyMessage"),
    TRANSLATION_INVALID(HttpStatus.BAD_REQUEST, "errors.translation.invalidMessage"),
    TRANSLATION_PLURAL_FORMS(HttpStatus.BAD_REQUEST, "errors.translation.pluralForms"),
    TRANSLATION_UNKNOWN_PLACEHOLDERS(HttpStatus.BAD_REQUEST, "errors.translation.unknownPlaceholders"),
    TRANSLATION_IMPORT_REJECTED(HttpStatus.BAD_REQUEST, "errors.translation.import.rejected"),
    TRANSLATION_IMPORT_INVALID_FILE(HttpStatus.BAD_REQUEST, "errors.translation.import.invalidFile"),
    TRANSLATION_IMPORT_INVALID_HEADER(HttpStatus.BAD_REQUEST, "errors.translation.import.invalidHeader");

    private final HttpStatus status;
    private final String key;

    ErrorCode(HttpStatus status, String key) {
        this.status = status;
        this.key = key;
    }

    public HttpStatus status() {
        return status;
    }

    public String key() {
        return key;
    }
}
