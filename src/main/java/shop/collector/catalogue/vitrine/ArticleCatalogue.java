package shop.collector.catalogue.vitrine;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import shop.collector.catalogue.evenements.ArticlePublie;

@Entity
@Table(name = "article_publie")
public class ArticleCatalogue {

    @Id
    private UUID id;

    @Column(name = "categorie_id", nullable = false)
    private UUID categorieId;

    @Column(nullable = false)
    private String categorie;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false, length = 4000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    @Column(name = "frais_port", nullable = false, precision = 10, scale = 2)
    private BigDecimal fraisPort;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "article_publie_photo", joinColumns = @JoinColumn(name = "article_id"))
    @OrderColumn(name = "position")
    @Column(name = "url")
    private List<String> photos = new ArrayList<>();

    @Column(name = "publie_le", nullable = false)
    private Instant publieLe;

    protected ArticleCatalogue() {
    }

    public static ArticleCatalogue de(ArticlePublie e) {
        ArticleCatalogue a = new ArticleCatalogue();
        a.id = e.articleId();
        a.categorieId = e.categorieId();
        a.categorie = e.categorie();
        a.titre = e.titre();
        a.description = e.description();
        a.prix = e.prix();
        a.fraisPort = e.fraisPort();
        a.photos = new ArrayList<>(e.photos() == null ? List.of() : e.photos());
        a.publieLe = e.publieLe() == null ? Instant.now() : e.publieLe();
        return a;
    }

    public void changerPrix(BigDecimal nouveauPrix) {
        this.prix = nouveauPrix;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCategorieId() {
        return categorieId;
    }

    public String getCategorie() {
        return categorie;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public BigDecimal getFraisPort() {
        return fraisPort;
    }

    public List<String> getPhotos() {
        return List.copyOf(photos);
    }

    public Instant getPublieLe() {
        return publieLe;
    }
}
