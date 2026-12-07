package mr.foncier_api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mr.foncier_api.entity.Utilisateur;
import mr.foncier_api.enums.StatutKyc;
import mr.foncier_api.repository.AuditLogRepository;
import mr.foncier_api.repository.UtilisateurRepository;
import mr.foncier_api.service.JwtService;
import mr.foncier_api.service.OtpAndTokenStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class BackofficeAndEnhancementsIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private OtpAndTokenStore otpAndTokenStore;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private JwtService jwtService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc mockMvc;

    private Utilisateur adminUser;
    private Utilisateur superAdminUser;
    private Utilisateur verifiedOwner;
    private Utilisateur unverifiedUser;

    private String adminToken;
    private String superAdminToken;
    private String verifiedOwnerToken;
    private String unverifiedUserToken;

    @BeforeEach
    void setUp() {
        otpAndTokenStore.clearAll();
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        adminUser = utilisateurRepository.saveAndFlush(Utilisateur.builder()
                .telephone("+22238000001")
                .nom("Admin")
                .prenom("Principal")
                .email("admin.bo@foncier.mr")
                .role("admin")
                .roles(new String[]{"admin"})
                .kycVerifie(true)
                .statutKyc(StatutKyc.approuve)
                .build());
        adminToken = jwtService.generateAccessToken(adminUser);

        superAdminUser = utilisateurRepository.saveAndFlush(Utilisateur.builder()
                .telephone("+22238000002")
                .nom("Super")
                .prenom("Admin")
                .email("superadmin.bo@foncier.mr")
                .role("super_admin")
                .roles(new String[]{"super_admin"})
                .kycVerifie(true)
                .statutKyc(StatutKyc.approuve)
                .build());
        superAdminToken = jwtService.generateAccessToken(superAdminUser);

        verifiedOwner = utilisateurRepository.saveAndFlush(Utilisateur.builder()
                .telephone("+22238000003")
                .nom("Ould Vall")
                .prenom("Ely")
                .email("ely.owner@foncier.mr")
                .role("proprietaire")
                .roles(new String[]{"proprietaire"})
                .plan("premium")
                .kycVerifie(true)
                .statutKyc(StatutKyc.approuve)
                .build());
        verifiedOwnerToken = jwtService.generateAccessToken(verifiedOwner);

        unverifiedUser = utilisateurRepository.saveAndFlush(Utilisateur.builder()
                .telephone("+22238000004")
                .nom("Mint Salem")
                .prenom("Amina")
                .email("amina.unverified@foncier.mr")
                .role("particulier")
                .roles(new String[]{"particulier"})
                .kycVerifie(false)
                .statutKyc(StatutKyc.non_verifie)
                .build());
        unverifiedUserToken = jwtService.generateAccessToken(unverifiedUser);
    }

    @Test
    @DisplayName("Sécurité & §A : RBAC /v1/admin/*, gestion utilisateurs, propriétés admin et stats dashboard")
    void verifierSecuriteEtEndpointsAdminTransversaux() throws Exception {
        // Non-admin -> 403
        mockMvc.perform(get("/v1/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + verifiedOwnerToken))
                .andExpect(status().isForbidden());

        // Super admin -> 200 + filtres
        mockMvc.perform(get("/v1/admin/users")
                        .param("role", "proprietaire")
                        .param("q", "Ould Vall")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.data[0].nom").value("Ould Vall"));

        // Détail utilisateur
        mockMvc.perform(get("/v1/admin/users/" + unverifiedUser.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(unverifiedUser.getId().toString()));

        // Modification utilisateur (role + plan + statut)
        mockMvc.perform(put("/v1/admin/users/" + unverifiedUser.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "role": "proprietaire", "statut": "actif", "plan": "basic" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("proprietaire"))
                .andExpect(jsonPath("$.plan").value("basic"))
                .andExpect(jsonPath("$.est_actif").value(true));

        // Désactivation utilisateur
        mockMvc.perform(delete("/v1/admin/users/" + unverifiedUser.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());
        assertFalse(utilisateurRepository.findById(unverifiedUser.getId()).orElseThrow().isEstActif());

        // Liste propriétés admin & stats dashboard
        mockMvc.perform(get("/v1/admin/properties")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());

        mockMvc.perform(get("/v1/admin/dashboard/stats")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_users").isNumber())
                .andExpect(jsonPath("$.total_properties").isNumber())
                .andExpect(jsonPath("$.total_subscriptions_actives").isNumber())
                .andExpect(jsonPath("$.revenus_mois").isNumber())
                .andExpect(jsonPath("$.kyc_en_attente").isNumber())
                .andExpect(jsonPath("$.annonces_en_attente").isNumber());
    }

    @Test
    @DisplayName("§1, §3, §4 & §10 : Types de biens dynamiques, Villes AR, Caractéristiques terrains & Titre foncier")
    void verifierTypesBiensVillesTerrainsEtTitreFoncier() throws Exception {
        // 1. Créer un type de bien dynamique via admin
        MvcResult ptRes = mockMvc.perform(post("/v1/admin/property-types")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nom_fr": "Riad Traditionnel", "nom_ar": "رياض تقليدي", "icone": "palace", "actif": true }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("riad_traditionnel"))
                .andReturn();
        String propertyTypeId = objectMapper.readTree(ptRes.getResponse().getContentAsString()).get("id").asText();

        // 2. Créer une ville bilingue via admin & vérifier endpoint public GET /v1/cities
        MvcResult cityRes = mockMvc.perform(post("/v1/admin/cities")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nom_fr": "Boutilimit", "nom_ar": "بوتلميت" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom_ar").value("بوتلميت"))
                .andReturn();
        String cityId = objectMapper.readTree(cityRes.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/v1/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nom_ar", hasItem("بوتلميت")));

        // 3. Créer un bien avec le nouveau type, ville AR auto-résolue, champs terrain (§3) et titre foncier (§10)
        MvcResult propRes = mockMvc.perform(post("/v1/properties")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + verifiedOwnerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titre": "Parcelle angle Boutilimit",
                                  "description": "Grand terrain titré sur deux rues",
                                  "type": "riad_traditionnel",
                                  "transaction": "vente",
                                  "prix": 12000000,
                                  "surface_m2": 800,
                                  "ville": "Boutilimit",
                                  "quartier": "Centre",
                                  "localisation": { "latitude": 17.5480, "longitude": -14.6960 },
                                  "est_bati": false,
                                  "rues_adjacentes": ["Rue Ahmed Ould Mohamed", "Avenue Gamal"],
                                  "nombre_etages": 0,
                                  "titre_foncier": "TF-99887-BTL",
                                  "type_titre": "titre_foncier"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("riad_traditionnel"))
                .andExpect(jsonPath("$.ville_ar").value("بوتلميت"))
                .andExpect(jsonPath("$.est_bati").value(false))
                .andExpect(jsonPath("$.rues_adjacentes.length()").value(2))
                .andExpect(jsonPath("$.nombre_etages").value(0))
                .andExpect(jsonPath("$.titre_foncier").value("TF-99887-BTL"))
                .andExpect(jsonPath("$.type_titre").value("titre_foncier"))
                .andReturn();
        String propertyId = objectMapper.readTree(propRes.getResponse().getContentAsString()).get("id").asText();

        // Publier le bien pour le rechercher publiquement
        mockMvc.perform(patch("/v1/properties/" + propertyId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"publie\"}"))
                .andExpect(status().isOk());

        // Filtres GET /v1/properties?est_bati=false&titre_foncier=TF-99887
        mockMvc.perform(get("/v1/properties")
                        .param("est_bati", "false")
                        .param("titre_foncier", "TF-99887"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.data[0].id").value(propertyId))
                .andExpect(jsonPath("$.data[0].ville_ar").value("بوتلميت"));

        // Endpoints Admin Titres Fonciers (§10)
        mockMvc.perform(get("/v1/admin/titres-fonciers")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].titre_foncier", hasItem("TF-99887-BTL")));

        mockMvc.perform(get("/v1/admin/titres-fonciers/TF-99887-BTL")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bien_id").value(propertyId))
                .andExpect(jsonPath("$.type_titre").value("titre_foncier"));

        // Suppression d'un type utilisé -> 409 CONFLICT
        mockMvc.perform(delete("/v1/admin/property-types/" + propertyTypeId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isConflict());

        // Mise à jour & suppression ville
        mockMvc.perform(put("/v1/admin/cities/" + cityId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom_fr\": \"Boutilimit\", \"nom_ar\": \"بوتلميت\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/v1/admin/cities/" + cityId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("§2 : Groupes de favoris (CRUD + ajout/retrait de bien + nombre_biens)")
    void verifierGroupesDeFavoris() throws Exception {
        // Créer un bien
        MvcResult propRes = mockMvc.perform(post("/v1/properties")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + verifiedOwnerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titre": "Terrain TVZ Favori",
                                  "description": "Parcelle bien située",
                                  "type": "terrain",
                                  "transaction": "vente",
                                  "prix": 15000000,
                                  "ville": "Nouakchott",
                                  "localisation": { "latitude": 18.09, "longitude": -15.97 }
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String propertyId = objectMapper.readTree(propRes.getResponse().getContentAsString()).get("id").asText();

        // Créer groupe
        MvcResult groupRes = mockMvc.perform(post("/v1/users/me/favorite-groups")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + verifiedOwnerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\": \"Terrains Tevragh Zeina\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Terrains Tevragh Zeina"))
                .andExpect(jsonPath("$.nombre_biens").value(0))
                .andReturn();
        String groupId = objectMapper.readTree(groupRes.getResponse().getContentAsString()).get("id").asText();

        // Ajouter un bien au groupe
        mockMvc.perform(post("/v1/users/me/favorite-groups/" + groupId + "/properties/" + propertyId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + verifiedOwnerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre_biens").value(1));

        // Lister les groupes
        mockMvc.perform(get("/v1/users/me/favorite-groups")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + verifiedOwnerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(groupId))
                .andExpect(jsonPath("$[0].nombre_biens").value(1));

        // Renommer le groupe
        mockMvc.perform(put("/v1/users/me/favorite-groups/" + groupId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + verifiedOwnerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\": \"Mes Terrains Prioritaires\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Mes Terrains Prioritaires"));

        // Retirer le bien du groupe
        mockMvc.perform(delete("/v1/users/me/favorite-groups/" + groupId + "/properties/" + propertyId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + verifiedOwnerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre_biens").value(0));

        // Supprimer le groupe
        mockMvc.perform(delete("/v1/users/me/favorite-groups/" + groupId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + verifiedOwnerToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("§6 : Blocage KYC sur POST /v1/properties (403) + workflow complet soumission / refus / approbation + audit")
    void verifierBlocageEtModerationKyc() throws Exception {
        String propertyPayload = """
                {
                  "titre": "Bien test KYC",
                  "description": "Doit être bloqué tant que KYC non vérifié",
                  "type": "terrain",
                  "transaction": "vente",
                  "prix": 5000000,
                  "ville": "Nouakchott",
                  "localisation": { "latitude": 18.08, "longitude": -15.96 }
                }
                """;

        // 1. Utilisateur non vérifié -> 403 FORBIDDEN
        mockMvc.perform(post("/v1/properties")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + unverifiedUserToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(propertyPayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        // 2. Soumission KYC
        MockMultipartFile recto = new MockMultipartFile("recto", "r.jpg", "image/jpeg", "recto".getBytes(StandardCharsets.UTF_8));
        MockMultipartFile verso = new MockMultipartFile("verso", "v.jpg", "image/jpeg", "verso".getBytes(StandardCharsets.UTF_8));
        MockMultipartFile selfie = new MockMultipartFile("selfie", "s.jpg", "image/jpeg", "selfie".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/v1/users/me/kyc")
                        .file(recto).file(verso).file(selfie)
                        .param("nni", "9876543210")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + unverifiedUserToken))
                .andExpect(status().isOk());

        // 3. Consultation mobile /v1/users/me/kyc-status -> en_attente
        mockMvc.perform(get("/v1/users/me/kyc-status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + unverifiedUserToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("en_attente"))
                .andExpect(jsonPath("$.date_soumission").isNotEmpty());

        // 4. Liste et détail KYC côté admin
        mockMvc.perform(get("/v1/admin/kyc")
                        .param("statut", "en_attente")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].user_id", hasItem(unverifiedUser.getId().toString())));

        mockMvc.perform(get("/v1/admin/kyc/" + unverifiedUser.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nni").value("9876543210"))
                .andExpect(jsonPath("$.statut").value("en_attente"));

        // 5. Refus avec motif
        mockMvc.perform(patch("/v1/admin/kyc/" + unverifiedUser.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\": \"refuse\", \"motif_refus\": \"Photo floue\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("refuse"))
                .andExpect(jsonPath("$.motif_refus").value("Photo floue"));

        // 6. Approbation KYC -> débloque POST /v1/properties
        mockMvc.perform(patch("/v1/admin/kyc/" + unverifiedUser.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\": \"approuve\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("approuve"));

        mockMvc.perform(post("/v1/properties")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + unverifiedUserToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(propertyPayload))
                .andExpect(status().isCreated());

        // Vérifier présence dans audit_log
        assertTrue(auditLogRepository.count() >= 2);
    }

    @Test
    @DisplayName("§7 : Authentification OTP par Email seul + rejet si ni email ni téléphone")
    void verifierAuthOtpParEmail() throws Exception {
        // 1. Ni telephone ni email -> 400
        mockMvc.perform(post("/v1/auth/request-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        // 2. Request OTP par email
        String email = "nouveau.client@foncier.mr";
        mockMvc.perform(post("/v1/auth/request-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"" + email + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("OTP envoyé"));

        // 3. Verify OTP par email -> auto-création utilisateur avec telephone null
        MvcResult res = mockMvc.perform(post("/v1/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"" + email + "\", \"otp\": \"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value(email))
                .andReturn();

        JsonNode userJson = objectMapper.readTree(res.getResponse().getContentAsString()).get("user");
        assertTrue(userJson.get("telephone").isNull());
        Utilisateur saved = utilisateurRepository.findByEmailIgnoreCase(email).orElseThrow();
        assertNull(saved.getTelephone());
    }

    @Test
    @DisplayName("§8 & §9 : Retrait self-service agent, CRUD Agents + Stats, CRUD Rôles + Assignation + Utilisateur test")
    void verifierAgentsEtRolesDynamiques() throws Exception {
        // 1. Self-service PUT /v1/users/me/role vers agent_terrain -> 403 FORBIDDEN (§8)
        mockMvc.perform(put("/v1/users/me/role")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + verifiedOwnerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\": \"agent_terrain\"}"))
                .andExpect(status().isForbidden());

        // 2. Créer un agent via admin (§8)
        MvcResult agentRes = mockMvc.perform(post("/v1/admin/agents")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                { "user_id": "%s", "zone": "Tevragh Zeina", "type": "terrain" }
                                """, unverifiedUser.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.zone").value("Tevragh Zeina"))
                .andExpect(jsonPath("$.type").value("terrain"))
                .andReturn();
        String agentId = objectMapper.readTree(agentRes.getResponse().getContentAsString()).get("id").asText();

        // Liste, missions, stats, update & désactivation agent
        mockMvc.perform(get("/v1/admin/agents")
                        .param("type", "terrain")
                        .param("zone", "Tevragh")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(greaterThanOrEqualTo(1)));

        mockMvc.perform(get("/v1/admin/agents/" + agentId + "/missions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());

        mockMvc.perform(get("/v1/admin/agents/" + agentId + "/stats")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missions_total").value(0))
                .andExpect(jsonPath("$.taux_completion").value(0.0));

        mockMvc.perform(put("/v1/admin/agents/" + agentId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"zone\": \"Ksar\", \"type\": \"negociateur\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zone").value("Ksar"))
                .andExpect(jsonPath("$.type").value("negociateur"));

        mockMvc.perform(delete("/v1/admin/agents/" + agentId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());

        // 3. CRUD Rôles + Assignation + Utilisateur fictif (§9)
        MvcResult roleRes = mockMvc.perform(post("/v1/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "geometre_agree",
                                  "description": "Validation des plans cadastraux",
                                  "permissions": ["view_documents", "validate_plans"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("geometre_agree"))
                .andReturn();
        String roleId = objectMapper.readTree(roleRes.getResponse().getContentAsString()).get("id").asText();

        // Assigner le rôle personnalisé à un utilisateur
        mockMvc.perform(put("/v1/admin/users/" + verifiedOwner.getId() + "/role")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role_id\": \"" + roleId + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("geometre_agree"))
                .andExpect(jsonPath("$.role_id").value(roleId))
                .andExpect(jsonPath("$.permissions.length()").value(2));

        // Créer un utilisateur fictif de test
        mockMvc.perform(post("/v1/admin/users/test")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "TestNotaire",
                                  "prenom": "Khalil",
                                  "telephone": "+22238991122",
                                  "role": "notaire",
                                  "kyc_verifie": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("notaire"))
                .andExpect(jsonPath("$.kyc_verifie").value(true))
                .andExpect(jsonPath("$.statut_kyc").value("approuve"));

        // Vérifier que les rôles initiaux contiennent notaire, expert_foncier, avocat
        mockMvc.perform(get("/v1/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nom", hasItem("notaire")))
                .andExpect(jsonPath("$[*].nom", hasItem("expert_foncier")))
                .andExpect(jsonPath("$[*].nom", hasItem("avocat")));

        assertEquals("geometre_agree", utilisateurRepository.findById(verifiedOwner.getId()).orElseThrow().getRole());
    }
}
