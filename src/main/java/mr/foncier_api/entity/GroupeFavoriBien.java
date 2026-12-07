package mr.foncier_api.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.BaseEntity;

/**
 * Association entre un groupe de favoris et un bien immobilier (§2).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "groupe_favori_bien",
    schema = "public",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_groupe_favori_bien", columnNames = {"groupe_id", "bien_id"})
    },
    indexes = {
        @Index(name = "idx_groupe_favori_bien_groupe", columnList = "groupe_id"),
        @Index(name = "idx_groupe_favori_bien_bien", columnList = "bien_id")
    }
)
public class GroupeFavoriBien extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "groupe_id", nullable = false)
    private GroupeFavori groupe;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bien_id", nullable = false)
    private Bien bien;
}
