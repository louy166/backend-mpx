package mr.foncier_api.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import mr.foncier_api.dto.auth.AuthResponseDto;
import mr.foncier_api.dto.auth.RefreshTokenRequestDto;
import mr.foncier_api.dto.auth.RequestOtpDto;
import mr.foncier_api.dto.auth.RequestOtpResponseDto;
import mr.foncier_api.dto.auth.VerifyOtpDto;
import mr.foncier_api.dto.user.UserDto;
import mr.foncier_api.entity.Role;
import mr.foncier_api.entity.Utilisateur;
import mr.foncier_api.enums.Langue;
import mr.foncier_api.enums.StatutKyc;
import mr.foncier_api.exception.BusinessException;
import mr.foncier_api.exception.ErrorCode;
import mr.foncier_api.repository.RoleRepository;
import mr.foncier_api.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final OtpAndTokenStore otpAndTokenStore;
    private final OtpDeliveryService otpDeliveryService;
    private final JwtService jwtService;
    private final int otpExpirationSeconds;
    private final long refreshExpirationMs;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UtilisateurRepository utilisateurRepository,
            RoleRepository roleRepository,
            OtpAndTokenStore otpAndTokenStore,
            OtpDeliveryService otpDeliveryService,
            JwtService jwtService,
            @Value("${app.otp.expiration-seconds:300}") int otpExpirationSeconds,
            @Value("${app.jwt.refresh-expiration-ms:2592000000}") long refreshExpirationMs
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.otpAndTokenStore = otpAndTokenStore;
        this.otpDeliveryService = otpDeliveryService;
        this.jwtService = jwtService;
        this.otpExpirationSeconds = otpExpirationSeconds;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public RequestOtpResponseDto requestOtp(RequestOtpDto dto) {
        ContactChannel channel = resolveChannel(dto.telephone(), dto.email());
        otpAndTokenStore.checkRateLimitAndRecord(channel.storeKey());

        int randomCode = 100000 + secureRandom.nextInt(900000);
        String otpCode = String.valueOf(randomCode);
        otpAndTokenStore.saveOtp(channel.storeKey(), otpCode);

        if (channel.isEmail()) {
            otpDeliveryService.sendEmailOtp(channel.value(), otpCode);
        } else {
            otpDeliveryService.sendSmsOtp(channel.value(), otpCode);
        }

        return new RequestOtpResponseDto("OTP envoyé", otpExpirationSeconds);
    }

    @Transactional
    public AuthResponseDto verifyOtp(VerifyOtpDto dto) {
        ContactChannel channel = resolveChannel(dto.telephone(), dto.email());
        boolean valid = otpAndTokenStore.verifyAndConsumeOtp(channel.storeKey(), dto.otp().trim());

        if (!valid) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Code OTP invalide ou expiré",
                    "رمز التحقق غير صالح أو منتهي الصلاحية"
            );
        }

        Utilisateur user = channel.isEmail()
                ? utilisateurRepository.findByEmailIgnoreCase(channel.value())
                        .orElseGet(() -> createNewUser(null, channel.value()))
                : utilisateurRepository.findByTelephone(channel.value())
                        .orElseGet(() -> createNewUser(channel.value(), null));

        if (!user.isEstActif()) {
            throw new BusinessException(
                    ErrorCode.FORBIDDEN,
                    "Ce compte a été suspendu",
                    "تم تعليق هذا الحساب"
            );
        }

        user.setDernierAcces(Instant.now());
        user = utilisateurRepository.save(user);

        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenId = UUID.randomUUID().toString();
        String refreshToken = jwtService.generateRefreshToken(user, refreshTokenId);
        otpAndTokenStore.saveRefreshToken(refreshTokenId, user.getId(), refreshExpirationMs);

        return new AuthResponseDto(accessToken, refreshToken, UserDto.fromEntity(user));
    }

    @Transactional(readOnly = true)
    public AuthResponseDto refreshToken(RefreshTokenRequestDto dto) {
        String rawToken = dto.refreshToken().trim();
        Claims claims;
        try {
            claims = jwtService.parseAndValidate(rawToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Refresh token invalide ou expiré",
                    "رمز التحديث غير صالح أو منتهي الصلاحية"
            );
        }

        if (!"refresh".equals(claims.get("type", String.class)) || claims.getId() == null) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Type de jeton invalide",
                    "نوع الرمز غير صالح"
            );
        }

        UUID userId = otpAndTokenStore.consumeRefreshToken(claims.getId());
        if (userId == null) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Refresh token déjà utilisé ou révoqué",
                    "تم استخدام رمز التحديث بالفعل أو تم إلغاؤه"
            );
        }

        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.UNAUTHORIZED,
                        "Utilisateur introuvable",
                        "المستخدم غير موجود"
                ));

        if (!user.isEstActif()) {
            throw new BusinessException(
                    ErrorCode.FORBIDDEN,
                    "Ce compte a été suspendu",
                    "تم تعليق هذا الحساب"
            );
        }

        String newAccessToken = jwtService.generateAccessToken(user);
        String newRefreshTokenId = UUID.randomUUID().toString();
        String newRefreshToken = jwtService.generateRefreshToken(user, newRefreshTokenId);
        otpAndTokenStore.saveRefreshToken(newRefreshTokenId, user.getId(), refreshExpirationMs);

        return new AuthResponseDto(newAccessToken, newRefreshToken, null);
    }

    public void logout(RefreshTokenRequestDto dto) {
        if (dto == null || dto.refreshToken() == null) {
            return;
        }
        try {
            Claims claims = jwtService.parseAndValidate(dto.refreshToken().trim());
            otpAndTokenStore.revokeRefreshToken(claims.getId());
        } catch (JwtException | IllegalArgumentException ignored) {
        }
    }

    private Utilisateur createNewUser(String telephone, String email) {
        Role defaultRole = roleRepository.findByNomIgnoreCase("particulier").orElse(null);
        Utilisateur nouveau = Utilisateur.builder()
                .telephone(telephone)
                .email(email)
                .role("particulier")
                .roleRef(defaultRole)
                .roles(new String[]{"particulier"})
                .plan("gratuit")
                .langue(Langue.fr)
                .kycVerifie(false)
                .statutKyc(StatutKyc.non_verifie)
                .estActif(true)
                .build();
        return utilisateurRepository.save(nouveau);
    }

    private ContactChannel resolveChannel(String rawPhone, String rawEmail) {
        boolean hasPhone = rawPhone != null && !rawPhone.isBlank();
        boolean hasEmail = rawEmail != null && !rawEmail.isBlank();
        if (!hasPhone && !hasEmail) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Le champ telephone ou email est requis",
                    "رقم الهاتف أو البريد الإلكتروني مطلوب",
                    Map.of("contact", List.of("Fournir telephone ou email"))
            );
        }
        if (hasPhone) {
            String phone = rawPhone.trim();
            return new ContactChannel(false, phone, "phone:" + phone);
        }
        String email = rawEmail.trim().toLowerCase();
        return new ContactChannel(true, email, "email:" + email);
    }

    private record ContactChannel(boolean isEmail, String value, String storeKey) {
    }
}
