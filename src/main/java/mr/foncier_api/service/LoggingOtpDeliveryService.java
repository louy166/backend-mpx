package mr.foncier_api.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Implémentation par défaut de livraison OTP en mode log / simulation (dev).
 */
@Slf4j
@Service
public class LoggingOtpDeliveryService implements OtpDeliveryService {

    @Override
    public void sendSmsOtp(String telephone, String otpCode) {
        log.info("==================================================================");
        log.info("[OTP SMS SIMULATION] Téléphone: {} | Code généré: {} (ou code dev: 123456)", telephone, otpCode);
        log.info("==================================================================");
    }

    @Override
    public void sendEmailOtp(String email, String otpCode) {
        log.info("==================================================================");
        log.info("[OTP EMAIL SIMULATION] Email: {} | Code généré: {} (ou code dev: 123456)", email, otpCode);
        log.info("==================================================================");
    }
}
