package shop.collector.catalogue.vitrine;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.test.web.servlet.MockMvc;

import shop.collector.catalogue.EnvoiKafka;
import shop.collector.catalogue.TestDeService;
import shop.collector.catalogue.evenements.Topics;

/** Critères d'acceptation de l'US6 (Mathys97459/collector-app#13). */
@TestDeService
class CatalogueApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    EmbeddedKafkaBroker broker;

    @Autowired
    ArticleCatalogueRepository articles;

    final UUID vinyles = UUID.randomUUID();
    final UUID timbres = UUID.randomUUID();

    @BeforeEach
    void vider() {
        articles.deleteAll();
    }

    private UUID publier(UUID categorieId, String categorie, String titre) throws Exception {
        UUID id = UUID.randomUUID();
        EnvoiKafka.envoyer(broker, Topics.ARTICLE_PUBLIE, id.toString(), """
            {"articleId":"%s","vendeurId":"v-secret","categorieId":"%s","categorie":"%s","titre":"%s",
             "description":"Très bel objet de collection en parfait état","prix":42.0,"fraisPort":5.0,
             "photos":["https://img.collector.test/1.jpg"],"publieLe":"2026-12-29T10:00:00Z"}"""
            .formatted(id, categorieId, categorie, titre));
        await().atMost(Duration.ofSeconds(15)).until(() -> articles.existsById(id));
        return id;
    }

    @Test
    void leCatalogueSeConsulteSansJeton() throws Exception {
        UUID id = publier(vinyles, "Vinyles", "Vinyle Pink Floyd");

        mvc.perform(get("/api/catalogue/articles")).andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(1));
        mvc.perform(get("/api/catalogue/articles/" + id)).andExpect(status().isOk())
            .andExpect(jsonPath("$.titre").value("Vinyle Pink Floyd"));
    }

    @Test
    void leFiltreParCategorieNeRendQueSesArticles() throws Exception {
        publier(vinyles, "Vinyles", "Vinyle Pink Floyd");
        publier(timbres, "Timbres", "Timbre Marianne 1945");

        mvc.perform(get("/api/catalogue/articles").param("categorieId", timbres.toString()))
            .andExpect(jsonPath("$.articles.length()").value(1))
            .andExpect(jsonPath("$.articles[0].categorie").value("Timbres"));
        mvc.perform(get("/api/catalogue/categories"))
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].nom").value("Timbres"))
            .andExpect(jsonPath("$[0].nombreArticles").value(1));
    }

    @Test
    void unArticleNonPublieEstIntrouvable() throws Exception {
        mvc.perform(get("/api/catalogue/articles/" + UUID.randomUUID())).andExpect(status().isNotFound());
    }

    @Test
    void aucuneDonneePersonnelleDuVendeurNEstExposee() throws Exception {
        UUID id = publier(vinyles, "Vinyles", "Vinyle Pink Floyd");

        mvc.perform(get("/api/catalogue/articles/" + id))
            .andExpect(jsonPath("$.vendeur").value("particulier"))
            .andExpect(jsonPath("$.vendeurId").doesNotExist());
    }

    @Test
    void leNouveauPrixEstRepercute() throws Exception {
        UUID id = publier(vinyles, "Vinyles", "Vinyle Pink Floyd");
        EnvoiKafka.envoyer(broker, Topics.PRIX_MODIFIE, id.toString(),
            "{\"articleId\":\"" + id + "\",\"ancienPrix\":42.0,\"nouveauPrix\":35.5}");

        await().atMost(Duration.ofSeconds(15))
            .until(() -> articles.findById(id).orElseThrow().getPrix().doubleValue() == 35.5);
    }

    @Test
    void laTailleDePageEstPlafonnee() throws Exception {
        mvc.perform(get("/api/catalogue/articles").param("taille", "10000")).andExpect(jsonPath("$.taille").value(50));
    }

    @Test
    void leCatalogueEstEnLectureSeule() throws Exception {
        mvc.perform(post("/api/catalogue/articles")).andExpect(status().isUnauthorized());
    }
}
