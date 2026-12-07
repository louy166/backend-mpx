package mr.foncier_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.BaseEntity;

/**
 * Groupe / dossier de favoris personnalisé d'un utilisateur (§2).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "groupe_favori",
    schema = "public",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_groupe_favori_utilisateur_nom", columnNames = {"utilisateur_id", "nom"})
    },
    indexes = {
        @Index(name = "idx_groupe_favori_utilisateur", columnList = "utilisateur_id")
    }
)
public class GroupeFavori extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @NotBlank
    @Column(name = "nom", nullable = false, length = 120)
    private String nom;
}
