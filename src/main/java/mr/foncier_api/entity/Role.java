package mr.foncier_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.BaseEntity;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * Référentiel dynamique des rôles et permissions (§9).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "role",
    schema = "public",
    indexes = {
        @Index(name = "idx_role_nom", columnList = "nom", unique = true)
    }
)
public class Role extends BaseEntity {

    @NotBlank
    @Column(name = "nom", nullable = false, unique = true, length = 60)
    private String nom;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Builder.Default
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "permissions", columnDefinition = "jsonb", nullable = false)
    private List<String> permissions = new ArrayList<>();

    @Builder.Default
    @Column(name = "est_systeme", nullable = false)
    private boolean estSysteme = false;
}
