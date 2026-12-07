package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record AdminDashboardStatsDto(
        @JsonProperty("total_users") long totalUsers,
        @JsonProperty("total_properties") long totalProperties,
        @JsonProperty("total_subscriptions_actives") long totalSubscriptionsActives,
        @JsonProperty("revenus_mois") BigDecimal revenusMois,
        @JsonProperty("kyc_en_attente") long kycEnAttente,
        @JsonProperty("annonces_en_attente") long annoncesEnAttente
) {
}
