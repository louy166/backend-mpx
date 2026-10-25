package mr.foncier_api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.user.DeviceTokenRequestDto;
import mr.foncier_api.dto.user.KycSubmissionResponseDto;
import mr.foncier_api.dto.user.PhotoUploadResponseDto;
import mr.foncier_api.dto.user.UpdateProfileRequestDto;
import mr.foncier_api.dto.user.UpdateRoleRequestDto;
import mr.foncier_api.dto.user.UserDto;
import mr.foncier_api.service.UserService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

/**
 * Contrôleur Utilisateurs, Profils, Rôles, KYC & Push Device Tokens (Contrat API §3 & §9).
 * Supporte à la fois /v1/users/* et /users/* pour faciliter l'intégration frontend.
 */
@RestController
@RequestMapping({"/v1/users", "/users"})
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserDto> getMe(Authentication authentication) {
        UUID userId = extractUserId(authentication);
        return ResponseEntity.ok(userService.getCurrentUserProfile(userId));
    }

    @PutMapping("/me")
    public ResponseEntity<UserDto> updateMe(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequestDto dto
    ) {
        UUID userId = extractUserId(authentication);
        return ResponseEntity.ok(userService.updateProfile(userId, dto));
    }

    @PostMapping(value = "/me/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PhotoUploadResponseDto> uploadPhoto(
            Authentication authentication,
            @RequestParam("photo") MultipartFile photo
    ) {
        UUID userId = extractUserId(authentication);
        return ResponseEntity.ok(userService.uploadProfilePhoto(userId, photo));
    }

    @PutMapping("/me/role")
    public ResponseEntity<UserDto> updateRole(
            Authentication authentication,
            @Valid @RequestBody UpdateRoleRequestDto dto
    ) {
        UUID userId = extractUserId(authentication);
        return ResponseEntity.ok(userService.updateRole(userId, dto));
    }

    @PostMapping(value = "/me/kyc", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<KycSubmissionResponseDto> submitKyc(
            Authentication authentication,
            @RequestParam("nni") String nni,
            @RequestParam("recto") MultipartFile recto,
            @RequestParam("verso") MultipartFile verso,
            @RequestParam("selfie") MultipartFile selfie
    ) {
        UUID userId = extractUserId(authentication);
        return ResponseEntity.ok(userService.submitKyc(userId, nni, recto, verso, selfie));
    }

    @PutMapping("/me/device")
    public ResponseEntity<Map<String, String>> registerDeviceToken(
            Authentication authentication,
            @Valid @RequestBody DeviceTokenRequestDto dto
    ) {
        UUID userId = extractUserId(authentication);
        userService.registerDeviceToken(userId, dto);
        return ResponseEntity.ok(Map.of("message", "Device token enregistré"));
    }

    private UUID extractUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UUID uuid) {
            return uuid;
        }
        return null;
    }
}
