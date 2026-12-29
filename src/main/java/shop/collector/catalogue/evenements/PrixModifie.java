package shop.collector.catalogue.evenements;

import java.math.BigDecimal;
import java.util.UUID;

/** Champs lus dans article.prix-modifie. */
public record PrixModifie(UUID articleId, BigDecimal nouveauPrix) {
}
