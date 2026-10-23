package mr.foncier_api.entity.core;

import mr.foncier_api.enums.MotifPerteLead;
import mr.foncier_api.enums.SourceLead;
import mr.foncier_api.enums.StatutLead;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.BaseEntity;
import mr.foncier_api.entity.core.Bien;
import mr.foncier_api.entity.core.Utilisateur;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "lead",
    schema = "public",
    indexes = {
        @Index(name = "idx_lead_reference", columnList = "reference", unique = true),
        @Index(name = "idx_lead_assigne_statut", columnList = "assigne_a, statut"),
        @Index(name = "idx_lead_echeance", columnList = "echeance")
    }
)
public class Lead extends BaseEntity {

    @NotBlank
    @Column(name = "reference", nullable = false, unique = true, length = 30)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @NotBlank
    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @NotBlank
    @Column(name = "telephone", nullable = false, length = 30)
    private String telephone;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 30)
    private SourceLead source;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_id")
    private Bien bien;

    @NotNull
    @Builder.Default
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "besoin", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> besoin = new HashMap<>();

    @NotNull
    @Builder.Default
    @Column(name = "score", nullable = false)
    private Integer score = 0;

    @NotNull
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 30)
    private StatutLead statut = StatutLead.nouveau;

    @Enumerated(EnumType.STRING)
    @Column(name = "motif_perte", length = 30)
    private MotifPerteLead motifPerte;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigne_a")
    private Utilisateur assigneA;

    @NotBlank
    @Column(name = "prochaine_action", nullable = false, columnDefinition = "text")
    private String prochaineAction;

    @NotNull
    @Column(name = "echeance", nullable = false)
    private LocalDate echeance;

    @PrePersist
    @PreUpdate
    private void verifierMotifPerte() {
        if (statut == StatutLead.perdu && motifPerte == null) {
            throw new IllegalStateException("Un motif de perte est obligatoire lorsqu'un lead passe au statut perdu.");
        }
    }
}
