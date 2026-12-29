package shop.collector.catalogue.vitrine;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** US6 : consultation du catalogue sans compte. Seuls les articles publiés existent ici. */
@RestController
@RequestMapping("/api/catalogue")
public class CatalogueController {

    private static final int TAILLE_MAX = 50;

    /** Le vendeur n'apparaît que comme « particulier » : aucune donnée personnelle n'est exposée. */
    public record ArticleVue(UUID id, UUID categorieId, String categorie, String titre, String description,
                             BigDecimal prix, BigDecimal fraisPort, List<String> photos, String vendeur,
                             Instant publieLe) {
        static ArticleVue de(ArticleCatalogue a) {
            return new ArticleVue(a.getId(), a.getCategorieId(), a.getCategorie(), a.getTitre(), a.getDescription(),
                a.getPrix(), a.getFraisPort(), a.getPhotos(), "particulier", a.getPublieLe());
        }
    }

    public record PageVue(List<ArticleVue> articles, int page, int taille, long total) {
    }

    public record CategorieVue(UUID id, String nom, long nombreArticles) {
    }

    private final ArticleCatalogueRepository articles;

    public CatalogueController(ArticleCatalogueRepository articles) {
        this.articles = articles;
    }

    @GetMapping("/articles")
    @Transactional(readOnly = true)
    public PageVue lister(@RequestParam(required = false) UUID categorieId,
                          @RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "20") int taille) {
        PageRequest demande = PageRequest.of(Math.max(page, 0), Math.clamp(taille, 1, TAILLE_MAX),
            Sort.by(Sort.Direction.DESC, "publieLe"));
        Page<ArticleCatalogue> resultat = categorieId == null
            ? articles.findAll(demande)
            : articles.findByCategorieId(categorieId, demande);
        return new PageVue(resultat.map(ArticleVue::de).getContent(), resultat.getNumber(), resultat.getSize(),
            resultat.getTotalElements());
    }

    @GetMapping("/articles/{id}")
    @Transactional(readOnly = true)
    public ArticleVue consulter(@PathVariable UUID id) {
        return articles.findById(id).map(ArticleVue::de)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article introuvable"));
    }

    @GetMapping("/categories")
    @Transactional(readOnly = true)
    public List<CategorieVue> categories() {
        return articles.categories().stream().map(c -> new CategorieVue(c.getId(), c.getNom(), c.getNombre())).toList();
    }
}
