package shop.collector.catalogue.evenements;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Champs lus dans article.publie. Le vendeurId de l'événement est volontairement ignoré. */
public record ArticlePublie(
    UUID articleId,
    UUID categorieId,
    String categorie,
    String titre,
    String description,
    BigDecimal prix,
    BigDecimal fraisPort,
    List<String> photos,
    Instant publieLe) {
}
