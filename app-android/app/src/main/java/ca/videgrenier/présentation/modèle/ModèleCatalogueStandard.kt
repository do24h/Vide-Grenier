package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourceDonnées

/**
 * Applique les règles du catalogue aux articles fournis par la source de données.
 */
class ModèleCatalogueStandard(
    private val sourceDonnées: SourceDonnées
) : ModèleCatalogue {

    private val ordreTailles = listOf("XS", "S", "M", "L", "XL")

    /**
     * Retourne les articles classés par critère, puis triés par prix si un ordre est demandé,
     * chacun avec son état de favori et de baisse de prix.
     */
    public override suspend fun listerArticles(
        critère: CritèreClassement?,
        ordrePrix: OrdrePrix?
    ): List<ArticleCatalogue> {
        val articles = sourceDonnées.listerArticles(false)

        val comparateurCritère: Comparator<Article> = when (critère) {
            CritèreClassement.CATÉGORIE -> compareBy<Article> { it.catégorie }
            CritèreClassement.TAILLE -> compareBy<Article> {
                val position = ordreTailles.indexOf(it.taille)
                if (position == -1) ordreTailles.size else position
            }
            CritèreClassement.MARQUE -> compareBy<Article> { it.marque }
            CritèreClassement.GENRE -> compareBy<Article> { it.genre }
            null -> compareBy<Article> { 0 }
        }

        val comparateurPrix: Comparator<Article> = when (ordrePrix) {
            OrdrePrix.CROISSANT -> compareBy<Article> { it.prix }
            OrdrePrix.DÉCROISSANT -> compareByDescending<Article> { it.prix }
            null -> compareBy<Article> { 0 }
        }

        val identifiantsFavoris = sourceDonnées.listerFavoris()
            .map { it.identifiant }
            .toSet()

        val identifiantsPanier = sourceDonnées.listerPanier()
            .map { it.identifiant }
            .toSet()

        return articles
            .sortedWith(comparateurCritère.then(comparateurPrix))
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
        article.prixPrécédent != null && article.prixPrécédent > article.prix

}