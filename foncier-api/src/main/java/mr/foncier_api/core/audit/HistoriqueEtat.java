package mr.foncier_api.core.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.common.entity.BaseEntity;

import java.time.Instant;
import java.util.UUID;

/**
 * EX-034 (MUST) : Toute transition d'état est journalisée : état source, état cible, auteur, horodatage, commentaire.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "historique_etat",
    schema = "public",
    indexes = {
        @Index(name = "idx_historique_etat_entite", columnList = "entite_type, entite_id, horodatage")
    }
)
public class HistoriqueEtat extends BaseEntity {

    @NotBlank
    @Column(name = "entite_type", nullable = false, updatable = false, length = 50)
    private String entiteType;

    @NotNull
    @Column(name = "entite_id", nullable = false, updatable = false)
    private UUID entiteId;

    @NotBlank
    @Column(name = "etat_source", nullable = false, updatable = false, length = 50)
    private String etatSource;

    @NotBlank
    @Column(name = "etat_cible", nullable = false, updatable = false, length = 50)
    private String etatCible;

    @NotNull
    @Column(name = "auteur_id", nullable = false, updatable = false)
    private UUID auteurId;

    @Column(name = "commentaire", updatable = false, columnDefinition = "text")
    private String commentaire;

    @NotNull
    @Builder.Default
    @Column(name = "horodatage", nullable = false, updatable = false)
    private Instant horodatage = Instant.now();
}
