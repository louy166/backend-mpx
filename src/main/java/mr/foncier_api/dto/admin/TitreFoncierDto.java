package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import mr.foncier_api.dto.property.PropertyDocumentDto;
import mr.foncier_api.entity.Bien;
import mr.foncier_api.entity.Document;
import mr.foncier_api.entity.Utilisateur;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

public record TitreFoncierDto(
        @JsonProperty("titre_foncier") String titreFoncier,
        @JsonProperty("type_titre") String typeTitre,
        @JsonProperty("bien_id") UUID bienId,
        @JsonProperty("bien_reference") String bienReference,
        @JsonProperty("bien_titre") String bienTitre,
        @JsonProperty("ville") String ville,
        @JsonProperty("ville_ar") String villeAr,
        @JsonProperty("statut_bien") String statutBien,
        @JsonProperty("est_verifie") boolean estVerifie,
        @JsonProperty("proprietaire_id") UUID proprietaireId,
        @JsonProperty("proprietaire_nom") String proprietaireNom,
        @JsonProperty("documents") List<PropertyDocumentDto> documents,
        @JsonProperty("date_creation") Instant dateCreation
) {
    public static TitreFoncierDto fromEntity(
            Bien bien,
            List<Document> docs,
            Function<Document, String> urlResolver,
            String resolvedVilleAr
    ) {
        Utilisateur owner = bien.getProprietaire();
        String ownerName = null;
        if (owner != null) {
            String full = ((owner.getPrenom() != null ? owner.getPrenom() : "") + " " + (owner.getNom() != null ? owner.getNom() : "")).trim();
            ownerName = full.isEmpty() ? owner.getTelephone() : full;
        }
        List<PropertyDocumentDto> docDtos = docs != null
                ? docs.stream().map(d -> PropertyDocumentDto.fromEntity(d, urlResolver.apply(d))).toList()
                : List.of();

        return new TitreFoncierDto(
                bien.getTitreFoncier(),
                bien.getTypeTitre() != null ? bien.getTypeTitre().name() : null,
                bien.getId(),
                bien.getReference(),
                bien.getTitre(),
                bien.getVille(),
                resolvedVilleAr != null ? resolvedVilleAr : bien.getVilleAr(),
                bien.getStatut() != null ? bien.getStatut().name() : null,
                bien.isEstVerifie(),
                owner != null ? owner.getId() : null,
                ownerName,
                docDtos,
                bien.getCreeLe()
        );
    }
}
