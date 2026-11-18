package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourceDonnées

/**
 * Applique les règles du catalogue aux articles fournis par la source de données.
 */
class ModèleCatalogueStandard(
    private val sourceDonnees: SourceDonnées
) : ModèleCatalogue {

    private val ordreTailles = listOf("XS", "S", "M", "L", "XL")

    /**
     * Retourne les articles classés par critère, puis triés par prix si un ordre est demandé,
     * chacun avec son état de favori et de baisse de prix.
     */
    public override suspend fun listerArticles(
        critere: CritereClassement?,
        ordrePrix: OrdrePrix?
    ): List<ArticleCatalogue> {
        val articles = sourceDonnees.listerArticles(false)

        val comparateurCritere: Comparator<Article> = when (critere) {
            CritereClassement.CATEGORIE -> compareBy<Article> { it.categorie }
            CritereClassement.TAILLE -> compareBy<Article> {
                val position = ordreTailles.indexOf(it.taille)
                if (position == -1) ordreTailles.size else position
            }
            CritereClassement.MARQUE -> compareBy<Article> { it.marque }
            CritereClassement.GENRE -> compareBy<Article> { it.genre }
            null -> compareBy<Article> { 0 }
        }

        val comparateurPrix: Comparator<Article> = when (ordrePrix) {
            OrdrePrix.CROISSANT -> compareBy<Article> { it.prix }
            OrdrePrix.DECROISSANT -> compareByDescending<Article> { it.prix }
            null -> compareBy<Article> { 0 }
        }

        val identifiantsFavoris = sourceDonnees.listerFavoris()
            .map { it.identifiant }
            .toSet()

        val identifiantsPanier = sourceDonnees.listerPanier()
            .map { it.identifiant }
            .toSet()

        return articles
            .sortedWith(comparateurCritere.then(comparateurPrix))
            .map { article ->
                ArticleCatalogue(
                    article = article,
                    estFavori = article.identifiant in identifiantsFavoris,
                    aBaisseDePrix = aBaisseDePrix(article),
                    estDansPanier = article.identifiant in identifiantsPanier
                )
            }
    }

    /**
     * Indique si le prix de l'article a diminué.
     */
    public override fun aBaisseDePrix(article: Article): Boolean =
        article.prixPrecedent != null && article.prixPrecedent > article.prix

}