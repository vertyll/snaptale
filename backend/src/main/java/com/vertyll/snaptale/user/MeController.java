package com.vertyll.snaptale.user;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.vertyll.snaptale.common.MergePatch;
import com.vertyll.snaptale.media.AvatarCrop;
import com.vertyll.snaptale.security.CurrentUser;
import com.vertyll.snaptale.security.Roles;
import com.vertyll.snaptale.security.Viewer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.node.ObjectNode;

@RestController
@Tag(name = "Account", description = "The signed-in person")
@RequestMapping("/me")
@RequiredArgsConstructor
class MeController {

    private final MeService service;

    @GetMapping
    @Operation(summary = "Get the signed-in person, or none")
    MeResponse me(Viewer viewer, HttpServletRequest request) {
        return viewer.userId()
            .map(service::me)
            .map(user -> new MeResponse(user, request.isUserInRole(Roles.ADMIN)))
            .orElseGet(MeResponse::anonymous);
    }

    @PatchMapping(consumes = MergePatch.MEDIA_TYPE)
    @Operation(summary = "Change the profile")
    MeResponse.Me updateProfile(CurrentUser user, @RequestBody ObjectNode patch) throws BindException {
        return service.updateProfile(user.id(), patch);
    }

    @PutMapping(path = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Replace the picture of the profile")
    MeResponse.Me changeAvatar(
        CurrentUser user,
        @RequestPart(name = "image", required = false) @Nullable MultipartFile image,
        @Valid @ModelAttribute AvatarCrop crop
    ) {
        return service.changeAvatar(user.id(), image, crop);
    }

    @DeleteMapping("/avatar")
    @Operation(summary = "Remove the picture of the profile")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeAvatar(CurrentUser user) {
        service.removeAvatar(user.id());
    }
}
