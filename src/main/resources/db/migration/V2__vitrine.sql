-- US6 : copie de lecture des articles publiés, alimentée par Kafka.
-- Aucune donnée du vendeur n'est stockée ici : le catalogue ne peut pas en exposer.
CREATE TABLE article_publie (
    id            UUID           PRIMARY KEY,
    categorie_id  UUID           NOT NULL,
    categorie     VARCHAR(80)    NOT NULL,
    titre         VARCHAR(120)   NOT NULL,
    description   VARCHAR(4000)  NOT NULL,
    prix          NUMERIC(10, 2) NOT NULL,
    frais_port    NUMERIC(10, 2) NOT NULL,
    publie_le     TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX article_publie_categorie ON article_publie (categorie_id, publie_le DESC);
CREATE INDEX article_publie_date ON article_publie (publie_le DESC);

CREATE TABLE article_publie_photo (
    article_id UUID         NOT NULL REFERENCES article_publie (id) ON DELETE CASCADE,
    position   INT          NOT NULL,
    url        VARCHAR(500) NOT NULL,
    PRIMARY KEY (article_id, position)
);
