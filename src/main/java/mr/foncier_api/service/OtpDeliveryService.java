package mr.foncier_api.service;

/**
 * Interface de livraison des codes OTP (SMS / Email), prête pour branchement fournisseur externe (SMTP / Twilio / Chinguittel).
 */
public interface OtpDeliveryService {

    void sendSmsOtp(String telephone, String otpCode);

    void sendEmailOtp(String email, String otpCode);
}
