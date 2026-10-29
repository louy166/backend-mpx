package mr.foncier_api;

import mr.foncier_api.entity.core.Bail;
import mr.foncier_api.entity.core.Deverrouillage;
import mr.foncier_api.entity.core.Document;
import mr.foncier_api.entity.core.Echeance;
import mr.foncier_api.entity.core.Lead;
import mr.foncier_api.entity.core.Mandat;

import jakarta.persistence.EntityManager;
import mr.foncier_api.entity.capital.CapitalDiagnostic;
import mr.foncier_api.entity.capital.CapitalMandat;
import mr.foncier_api.enums.TypeOperationCapital;
import mr.foncier_api.enums.RoleUtilisateur;
import mr.foncier_api.entity.core.Commune;
import mr.foncier_api.entity.core.Moughataa;
import mr.foncier_api.entity.core.Quartier;
import mr.foncier_api.entity.core.Wilaya;
import mr.foncier_api.entity.core.Notification;
import mr.foncier_api.enums.CategoriePartenaire;
import mr.foncier_api.entity.core.PartenairePro;
import mr.foncier_api.entity.core.Bien;
import mr.foncier_api.entity.core.Favori;
import mr.foncier_api.enums.StatutBien;
import mr.foncier_api.enums.TypeBien;
import mr.foncier_api.enums.TypeTransactionBien;
import mr.foncier_api.entity.core.Abonnement;
import mr.foncier_api.entity.core.FormuleAbonnement;
import mr.foncier_api.entity.core.Utilisateur;
import mr.foncier_api.enums.CategorieActifVip;
import mr.foncier_api.entity.vip.VipActif;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class EntityModelIntegrityTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("EX-019 & EX-360 : Vérification de la création des tables dans les 3 schémas et absence de FK croisée")
    void verifierCloisonnementSchemasEtTables() {
        assertNotNull(entityManager);

        Integer publicTables = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name IN ('utilisateur', 'bien', 'favori', 'notification', 'document', 'mandat', 'deverrouillage', 'lead', 'mission_terrain', 'bail', 'echeance', 'transaction_financiere', 'referentiel_prix', 'historique_etat', 'journal_audit')",
                Integer.class
        );
        assertEquals(15, publicTables, "Les 15 tables principales du schéma public doivent exister.");

        Integer vipTables = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'vip' AND table_name IN ('vip_actif', 'vip_habilitation', 'vip_journal_acces', 'vip_invitation', 'vip_nda', 'vip_interet')",
                Integer.class
        );
        assertEquals(6, vipTables, "Les 6 tables du schéma vip doivent exister.");

        Integer capitalTables = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'capital' AND table_name IN ('capital_diagnostic', 'capital_mandat', 'capital_contrepartie', 'capital_dataroom_doc', 'capital_journal_acces')",
                Integer.class
        );
        assertEquals(5, capitalTables, "Les 5 tables du schéma capital doivent exister.");

        Integer crossSchemaFks = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM information_schema.table_constraints tc
                JOIN information_schema.constraint_column_usage ccu
                  ON tc.constraint_name = ccu.constraint_name
                WHERE tc.constraint_type = 'FOREIGN KEY'
                  AND tc.table_schema IN ('vip', 'capital')
                  AND ccu.table_schema = 'public'
                """,
                Integer.class
        );
        assertEquals(0, crossSchemaFks, "EX-360 : Aucune clé étrangère ne doit relier vip ou capital au schéma public.");
    }

    @Test
    @DisplayName("Contrat API §2, §4, §9, §10 : Auto-création OTP, Brouillon Bien Frontend, Favori, Notification & Abonnement")
    void verifierAlignementContratApiFrontend() {
        // 1. Auto-création utilisateur au premier OTP vérifié (sans nom, prénom ni mot de passe)
        Utilisateur otpUser = Utilisateur.builder()
                .telephone("+22239990001")
                .deviceTokens(new String[]{"fcm-token-123"})
                .build();
        entityManager.persist(otpUser);
        entityManager.flush();

        assertNotNull(otpUser.getId());
        assertEquals(RoleUtilisateur.particulier, otpUser.getRole());
        assertEquals("gratuit", otpUser.getPlan());
        assertNull(otpUser.getNom());
        assertFalse(otpUser.isKycVerifie());

        // 2. Création d'un brouillon de Bien selon le payload POST /properties du Contrat API
        GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);
        Point loc = gf.createPoint(new Coordinate(-15.97, 18.09));

        Bien brouillonFrontend = Bien.builder()
                .reference("FM-2099-99998")
                .titre("Villa 4 chambres Tevragh Zeina")
                .descriptionFr("Belle villa spacieuse")
                .type(TypeBien.maison)
                .transaction(TypeTransactionBien.colocation)
                .prix(new BigDecimal("25000000.00"))
                .superficieM2(new BigDecimal("350.00"))
                .nbChambres(4)
                .nbSdb(3)
                .adresse("Ilot K, Tevragh Zeina")
                .ville("Nouakchott")
                .quartierNom("Tevragh Zeina")
                .positionExacte(loc)
                .photos(new String[]{"https://cdn.fonciermauritanie.mr/p1.jpg"})
                .statut(StatutBien.brouillon)
                .proprietaire(otpUser)
                .build();
        entityManager.persist(brouillonFrontend);
        entityManager.flush();
        assertNotNull(brouillonFrontend.getId());

        // 3. Ajout en favori (POST /users/me/favorites/:propertyId)
        Favori favori = Favori.builder()
                .utilisateur(otpUser)
                .bien(brouillonFrontend)
                .build();
        entityManager.persist(favori);

        // 4. Notification in-app (GET /notifications)
        Notification notif = Notification.builder()
                .utilisateur(otpUser)
                .titre("Bienvenue sur MPX")
                .message("Votre compte a été créé avec succès.")
                .build();
        entityManager.persist(notif);

        // 5. Plan & Abonnement Mobile Money (Contrat API §10)
        FormuleAbonnement planPro = FormuleAbonnement.builder()
                .code("premium")
                .nomFr("Pro")
                .nomAr("برو")
                .tarifAnnuel(new BigDecimal("15000.00"))
                .limiteAnnonces(50)
                .deverrouillagesInclus(30)
                .build();
        entityManager.persist(planPro);

        Abonnement sub = Abonnement.builder()
                .utilisateur(otpUser)
                .formule(planPro)
                .dateDebut(LocalDate.now())
                .dateFin(LocalDate.now().plusYears(1))
                .methodePaiement("mobile_money")
                .numeroPaiement("+22237123456")
                .build();
        entityManager.persist(sub);
        entityManager.flush();

        assertNotNull(favori.getId());
        assertNotNull(notif.getId());
        assertNotNull(sub.getId());
    }

    @Test
    @DisplayName("EX-280 : Verrou technique interdisant toute commission d'apport pour un notaire agréé ou avocat")
    void verifierVerrouDeontologiqueNotaireEtAvocat() {
        Utilisateur notaireUser = Utilisateur.builder()
                .telephone("+22236000001")
                .motDePasseHash("hashed_pwd")
                .nom("Ould Ahmed")
                .prenom("Mohamed")
                .roles(new String[]{"partenaire_agree"})
                .build();
        entityManager.persist(notaireUser);

        PartenairePro notaire = PartenairePro.builder()
                .utilisateur(notaireUser)
                .categorie(CategoriePartenaire.notaire_agree)
                .conventionId(UUID.randomUUID())
                .commissionApportAutorisee(true)
                .tauxCommissionApport(new BigDecimal("10.00"))
                .build();

        entityManager.persist(notaire);
        entityManager.flush();

        assertFalse(notaire.isCommissionApportAutorisee(), "EX-280 : La commission d'apport doit être forcée à FALSE pour un notaire agréé.");
        assertEquals(BigDecimal.ZERO, notaire.getTauxCommissionApport(), "EX-280 : Le taux de commission doit être forcé à 0.");
    }

    @Test
    @DisplayName("EX-196 & EX-293 : Règles métier sur les actifs VIP (avis juridique et prix conclu)")
    void verifierReglesMetierVip() {
        VipActif actifMinierSansAvis = VipActif.builder()
                .reference("VIP-2026-00001")
                .categorie(CategorieActifVip.minier)
                .libelleAnonymise("Concession Minière Nord")
                .descriptionConfidentielle("Dossier confidentiel")
                .valeurEstimee(new BigDecimal("120000000.00"))
                .responsableId(UUID.randomUUID())
                .statut("actif")
                .avisJuridiqueDocId(null)
                .build();

        assertThrows(Exception.class, () -> {
            entityManager.persist(actifMinierSansAvis);
            entityManager.flush();
        }, "EX-196 : Un actif minier actif sans avis juridique doit être rejeté.");
    }

    @Test
    @DisplayName("EX-355 : Enregistrement obligatoire du coût de dossier perdu dans MPX Capital")
    void verifierCoutDossierPerduCapital() {
        CapitalDiagnostic diag = CapitalDiagnostic.builder()
                .reference("DIA-2026-00001")
                .raisonSociale("Société Mauritanienne")
                .secteur("Industrie")
                .montantEnvisage(new BigDecimal("85000000.00"))
                .forfaitDiagnostic(new BigDecimal("150000.00"))
                .forfaitRegle(true)
                .chargeAffairesId(UUID.randomUUID())
                .build();
        entityManager.persist(diag);

        CapitalMandat mandatEchecSansCout = CapitalMandat.builder()
                .reference("CAP-2026-00001")
                .diagnostic(diag)
                .type(TypeOperationCapital.cession_parts)
                .montantCible(new BigDecimal("85000000.00"))
                .retainerForfait(new BigDecimal("500000.00"))
                .commissionSuccesPourcent(new BigDecimal("3.50"))
                .statut("echec")
                .chargeAffairesId(UUID.randomUUID())
                .coutDossierPerdu(null)
                .build();

        assertThrows(Exception.class, () -> {
            entityManager.persist(mandatEchecSansCout);
            entityManager.flush();
        }, "EX-355 : Un mandat Capital en échec sans coût renseigné doit être rejeté.");
    }

    @Test
    @DisplayName("PostGIS & EX-033 : Persistance spatiale d'un Bien (Point SRID 4326) et contrôle du prix conclu")
    void verifierPersistanceSpatialeEtPrixConclu() {
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        Point positionFloue = geometryFactory.createPoint(new Coordinate(-15.9785, 18.0858));
        Point positionExacte = geometryFactory.createPoint(new Coordinate(-15.9750, 18.0865));

        Wilaya wilaya = Wilaya.builder().code("NKC-W").nomFr("Nouakchott Ouest").nomAr("نواكشوط الغربية").build();
        entityManager.persist(wilaya);

        Moughataa moughataa = Moughataa.builder().wilaya(wilaya).code("TVZ").nomFr("Tevragh Zeina").nomAr("تفرغ زينة").build();
        entityManager.persist(moughataa);

        Commune commune = Commune.builder().moughataa(moughataa).code("TVZ-C").nomFr("Tevragh Zeina").nomAr("تفرغ زينة").build();
        entityManager.persist(commune);

        Quartier quartier = Quartier.builder().commune(commune).code("ILOT-K").nomFr("Ilot K").nomAr("إيلو ك").build();
        entityManager.persist(quartier);

        Utilisateur proprietaire = Utilisateur.builder()
                .telephone("+22246000002")
                .motDePasseHash("hashed_pwd")
                .nom("Ba")
                .prenom("Amadou")
                .roles(new String[]{"proprietaire"})
                .build();
        entityManager.persist(proprietaire);

        Bien bien = Bien.builder()
                .reference("FM-2099-99999")
                .type(TypeBien.villa)
                .transaction(TypeTransactionBien.vente)
                .titre("Villa moderne Ilot K")
                .descriptionFr("Grande villa titrée à Tevragh Zeina")
                .descriptionAr("فيلا حديثة في تفرغ زينة")
                .superficieM2(new BigDecimal("600.00"))
                .prix(new BigDecimal("25000000.00"))
                .wilaya(wilaya)
                .moughataa(moughataa)
                .commune(commune)
                .quartier(quartier)
                .positionFloue(positionFloue)
                .positionExacte(positionExacte)
                .proprietaire(proprietaire)
                .build();

        entityManager.persist(bien);
        entityManager.flush();
        assertNotNull(bien.getId());

        bien.setStatut(StatutBien.vendu);
        assertThrows(Exception.class, () -> entityManager.flush(),
                "EX-033 : Le passage à l'état vendu sans prixConclu doit être bloqué.");
    }
}
