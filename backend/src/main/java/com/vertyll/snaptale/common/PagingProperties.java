package com.vertyll.snaptale.common;

import jakarta.validation.constraints.NotBlank;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param cursorKey
 *     the AES key that seals the cursors, 32 random bytes in Base64
 */
@Validated
@ConfigurationProperties("application.paging")
record PagingProperties(@NotBlank String cursorKey) {
}
