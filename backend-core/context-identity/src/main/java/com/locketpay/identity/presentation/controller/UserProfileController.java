package com.locketpay.identity.presentation.controller;

import com.locketpay.identity.application.service.UserProfileService;
import com.locketpay.identity.presentation.dto.AuthDtos;
import com.locketpay.identity.presentation.dto.UserProfileDtos;
import com.locketpay.shared.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserProfileController {

    private final UserProfileService profileService;

    public UserProfileController(UserProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<AuthDtos.UserSummaryDto>> getProfile(@AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.getProfile(userId)));
    }

    @PatchMapping
    public ResponseEntity<ApiResponse<AuthDtos.UserSummaryDto>> updateProfile(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody UserProfileDtos.UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.updateProfile(userId, request)));
    }

    @PostMapping("/avatar/presigned-upload")
    public ResponseEntity<ApiResponse<UserProfileDtos.AvatarPresignedUploadResponse>> presignedAvatarUpload(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody UserProfileDtos.AvatarPresignedUploadRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.createAvatarPresignedUpload(userId, request)));
    }

    @PutMapping("/devices")
    public ResponseEntity<ApiResponse<UserProfileDtos.DeviceResponse>> upsertDevice(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody UserProfileDtos.UpsertDeviceRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Đã cập nhật thiết bị", profileService.upsertDevice(userId, request)));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAccount(@AuthenticationPrincipal UUID userId) {
        profileService.deleteAccount(userId);
        return ResponseEntity.noContent().build();
    }
}
