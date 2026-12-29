package shop.collector.catalogue.vitrine;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ArticleCatalogueRepository extends JpaRepository<ArticleCatalogue, UUID> {

    Page<ArticleCatalogue> findByCategorieId(UUID categorieId, Pageable page);

    interface CategorieResume {
        UUID getId();

        String getNom();

        long getNombre();
    }

    @Query("select a.categorieId as id, a.categorie as nom, count(a) as nombre from ArticleCatalogue a "
        + "group by a.categorieId, a.categorie order by a.categorie")
    List<CategorieResume> categories();
}
