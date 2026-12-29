package shop.collector.catalogue.vitrine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import shop.collector.catalogue.evenements.ArticlePublie;
import shop.collector.catalogue.evenements.PrixModifie;
import shop.collector.catalogue.evenements.PublieurEvenements;
import shop.collector.catalogue.evenements.Topics;

/**
 * Tient à jour la copie de lecture du catalogue à partir des événements.
 * Le catalogue reste consultable même si les services articles ou moderation sont arrêtés.
 */
@Component
public class AlimentationCatalogue {

    private static final Logger LOG = LoggerFactory.getLogger(AlimentationCatalogue.class);

    private final ArticleCatalogueRepository articles;
    private final PublieurEvenements evenements;

    public AlimentationCatalogue(ArticleCatalogueRepository articles, PublieurEvenements evenements) {
        this.articles = articles;
        this.evenements = evenements;
    }

    @KafkaListener(topics = Topics.ARTICLE_PUBLIE)
    @Transactional
    public void publie(String message) {
        ArticlePublie evenement = evenements.lire(message, ArticlePublie.class);
        articles.save(ArticleCatalogue.de(evenement));
        LOG.info("Article {} ajouté au catalogue", evenement.articleId());
    }

    @KafkaListener(topics = Topics.PRIX_MODIFIE)
    @Transactional
    public void prixModifie(String message) {
        PrixModifie evenement = evenements.lire(message, PrixModifie.class);
        articles.findById(evenement.articleId()).ifPresent(a -> a.changerPrix(evenement.nouveauPrix()));
    }
}
