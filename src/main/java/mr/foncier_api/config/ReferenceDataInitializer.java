package mr.foncier_api.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mr.foncier_api.entity.PropertyType;
import mr.foncier_api.entity.Role;
import mr.foncier_api.entity.Ville;
import mr.foncier_api.repository.PropertyTypeRepository;
import mr.foncier_api.repository.RoleRepository;
import mr.foncier_api.repository.VilleRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Initialise de manière idempotente les référentiels back-office :
 * - Types de biens (§1)
 * - Villes FR/AR (§4)
 * - Rôles & permissions (§9)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReferenceDataInitializer {

    private final PropertyTypeRepository propertyTypeRepository;
    private final VilleRepository villeRepository;
    private final RoleRepository roleRepository;
    private final JdbcTemplate jdbcTemplate;

    @Order(0)
    @Transactional
    @EventListener(ApplicationReadyEvent.class)
    public void ensureReferenceDataExists() {
        applySchemaMigrations();
        seedPropertyTypes();
        seedCities();
        seedRoles();
    }

    private void applySchemaMigrations() {
        jdbcTemplate.execute("""
                DO $$
                BEGIN
                    IF EXISTS (
                        SELECT 1 FROM information_schema.tables
                        WHERE table_schema = 'public' AND table_name = 'utilisateur'
                    ) THEN
                        IF EXISTS (
                            SELECT 1 FROM information_schema.columns
                            WHERE table_schema = 'public' AND table_name = 'utilisateur'
                              AND column_name = 'telephone' AND is_nullable = 'NO'
                        ) THEN
                            EXECUTE 'ALTER TABLE public.utilisateur ALTER COLUMN telephone DROP NOT NULL';
                        END IF;
                        EXECUTE 'ALTER TABLE public.utilisateur DROP CONSTRAINT IF EXISTS utilisateur_role_check';
                        EXECUTE 'ALTER TABLE public.utilisateur DROP CONSTRAINT IF EXISTS utilisateur_statut_kyc_check';
                        EXECUTE 'UPDATE public.utilisateur SET statut_kyc = ''en_attente'' WHERE statut_kyc = ''en_cours''';
                        EXECUTE 'UPDATE public.utilisateur SET statut_kyc = ''approuve'' WHERE statut_kyc = ''verifie''';
                        EXECUTE 'UPDATE public.utilisateur SET statut_kyc = ''refuse'' WHERE statut_kyc = ''rejete''';
                        EXECUTE 'ALTER TABLE public.utilisateur ADD CONSTRAINT utilisateur_statut_kyc_check CHECK (statut_kyc IN (''non_verifie'', ''en_attente'', ''approuve'', ''refuse''))';
                    END IF;

                    IF EXISTS (
                        SELECT 1 FROM information_schema.tables
                        WHERE table_schema = 'public' AND table_name = 'bien'
                    ) THEN
                        EXECUTE 'ALTER TABLE public.bien DROP CONSTRAINT IF EXISTS bien_type_check';
                    END IF;
                END $$;
                """);
    }

    private void seedPropertyTypes() {
        upsertPropertyType("terrain", "Terrain", "أرض", "terrain");
        upsertPropertyType("maison", "Maison", "منزل", "home");
        upsertPropertyType("appartement", "Appartement", "شقة", "apartment");
        upsertPropertyType("bureau", "Bureau", "مكتب", "business");
        upsertPropertyType("commercial", "Commercial", "محل تجاري", "store");
        upsertPropertyType("villa", "Villa", "فيلا", "villa");
        upsertPropertyType("immeuble", "Immeuble", "عمارة", "domain");
        upsertPropertyType("ferme", "Ferme", "مزرعة", "agriculture");
        upsertPropertyType("entrepot", "Entrepôt", "مستودع", "warehouse");
        upsertPropertyType("autre", "Autre", "أخرى", "category");
    }

    private void upsertPropertyType(String code, String nomFr, String nomAr, String icone) {
        if (propertyTypeRepository.findByCodeIgnoreCase(code).isEmpty()
                && propertyTypeRepository.findByNomFrIgnoreCase(nomFr).isEmpty()) {
            propertyTypeRepository.save(PropertyType.builder()
                    .code(code)
                    .nomFr(nomFr)
                    .nomAr(nomAr)
                    .icone(icone)
                    .actif(true)
                    .build());
        }
    }

    private void seedCities() {
        upsertCity("Nouakchott", "نواكشوط");
        upsertCity("Nouadhibou", "نواذيبو");
        upsertCity("Rosso", "روصو");
        upsertCity("Kaédi", "كيهيدي");
        upsertCity("Kiffa", "كيفه");
        upsertCity("Zouérat", "ازويرات");
        upsertCity("Atar", "أطار");
        upsertCity("Sélibaby", "سيلبابي");
        upsertCity("Néma", "النعمة");
        upsertCity("Aleg", "ألاك");
        upsertCity("Akjoujt", "أكجوجت");
        upsertCity("Tidjikja", "تجكجة");
        upsertCity("Aïoun", "العيون");
    }

    private void upsertCity(String nomFr, String nomAr) {
        if (!villeRepository.existsByNomFrIgnoreCase(nomFr)) {
            villeRepository.save(Ville.builder()
                    .nomFr(nomFr)
                    .nomAr(nomAr)
                    .actif(true)
                    .build());
        }
    }

    private void seedRoles() {
        upsertRole("particulier", "Utilisateur particulier recherchant un bien", List.of("view_properties", "manage_favorites"), true);
        upsertRole("proprietaire", "Propriétaire publiant des biens immobiliers", List.of("view_properties", "create_properties", "manage_own_properties"), true);
        upsertRole("apporteur", "Apporteur d'affaires foncier", List.of("view_properties", "create_properties"), true);
        upsertRole("agent_terrain", "Agent de terrain effectuant les visites et relevés GPS", List.of("view_properties", "execute_missions"), true);
        upsertRole("negociateur", "Négociateur immobilier gérant les mandats", List.of("view_properties", "manage_mandats"), true);
        upsertRole("verificateur", "Vérificateur foncier et modérateur d'annonces", List.of("view_properties", "moderate_properties", "view_documents", "manage_missions"), true);
        upsertRole("gestionnaire_locatif", "Gestionnaire locatif", List.of("view_properties", "manage_mandats"), true);
        upsertRole("notaire", "Accès aux documents fonciers et validation de titres", List.of("view_documents", "validate_titres", "view_properties"), false);
        upsertRole("expert_foncier", "Expertise foncière et évaluation de terrains", List.of("view_documents", "view_properties", "evaluate_properties"), false);
        upsertRole("avocat", "Conseil juridique foncier et consultation de titres", List.of("view_documents", "view_properties"), false);
        upsertRole("admin", "Administrateur back-office", List.of("admin_all", "manage_users", "manage_kyc", "manage_properties", "manage_agents", "manage_roles"), true);
        upsertRole("super_admin", "Super administrateur système", List.of("super_admin_all", "admin_all", "manage_users", "manage_kyc", "manage_properties", "manage_agents", "manage_roles"), true);
    }

    private void upsertRole(String nom, String description, List<String> permissions, boolean estSysteme) {
        if (!roleRepository.existsByNomIgnoreCase(nom)) {
            roleRepository.save(Role.builder()
                    .nom(nom)
                    .description(description)
                    .permissions(permissions)
                    .estSysteme(estSysteme)
                    .build());
        }
    }
}
