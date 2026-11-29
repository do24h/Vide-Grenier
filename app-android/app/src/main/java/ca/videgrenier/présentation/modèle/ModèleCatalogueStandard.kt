package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.sourceDeDonnées.SourceArticles
import ca.videgrenier.sourceDeDonnées.SourceFavoris
import ca.videgrenier.sourceDeDonnées.SourcePanier
import ca.videgrenier.sourceDeDonnées.SourceUtilisateurs

/**
 * Applique les règles du catalogue aux articles fournis par la source de données.
 */
class ModèleCatalogueStandard(
    private val sourceArticles: SourceArticles,
    private val sourceFavoris: SourceFavoris,
    private val sourcePanier: SourcePanier,
    private val sourceUtilisateurs: SourceUtilisateurs
) : ModèleCatalogue {


    /**
     * Retourne les articles qui respectent tous les filtres, classés par critère,
     * puis triés par prix si un ordre est demandé, chacun avec son état de favori et de baisse de prix.
     */
    public override suspend fun listerArticles(
        critère: CritèreClassement?,
        ordrePrix: OrdrePrix?,
        filtres: List<FiltreCatalogue>
    ): List<ArticleCatalogue> {
        val articles = listerArticlesVisibles().filter { article ->
            filtres.all { filtre -> correspond(article, filtre) }
        }

        val comparateurCritère: Comparator<Article> = when (critère) {
            CritèreClassement.CATÉGORIE -> compareBy<Article> { it.catégorie }
            CritèreClassement.TAILLE -> compareBy<Article> { it.taille }
            CritèreClassement.MARQUE -> compareBy<Article> { it.marque }
            CritèreClassement.GENRE -> compareBy<Article> { it.genre }
            null -> compareBy<Article> { 0 }
        }

        val comparateurPrix: Comparator<Article> = when (ordrePrix) {
            OrdrePrix.CROISSANT -> compareBy<Article> { it.prix }
            OrdrePrix.DÉCROISSANT -> compareByDescending<Article> { it.prix }
            null -> compareBy<Article> { 0 }
        }

        val favoris = sourceFavoris.listerFavoris().toSet()

        val articlesDuPanier = sourcePanier.listerPanier().toSet()

        return articles
            .sortedWith(comparateurCritère.then(comparateurPrix))
            .map { article ->
                ArticleCatalogue(
                    article = article,
                    estFavori = article in favoris,
                    aBaisseDePrix = aBaisseDePrix(article),
                    estDansPanier = article in articlesDuPanier
                )
            }
    }

    /**
     * Retourne les valeurs possibles d'un critère, chacune avec le nombre d'articles qui y correspondent.
     * Les marques sont celles des articles du catalogue, en ordre alphabétique.
     */
    public override suspend fun listerValeursFiltre(critère: CritèreClassement): List<ValeurFiltre> {
        val articles = listerArticlesVisibles()

        val filtres: List<FiltreCatalogue> = when (critère) {
            CritèreClassement.CATÉGORIE -> Catégorie.entries.map { FiltreCatalogue.ParCatégorie(it) }
            CritèreClassement.TAILLE -> Taille.entries.map { FiltreCatalogue.ParTaille(it) }
            CritèreClassement.MARQUE -> articles.map { it.marque }.distinct().sorted()
                .map { FiltreCatalogue.ParMarque(it) }
            CritèreClassement.GENRE -> Genre.entries.map { FiltreCatalogue.ParGenre(it) }
        }

        return filtres.map { filtre ->
            ValeurFiltre(
                filtre = filtre,
                nombreArticles = articles.count { article -> correspond(article, filtre) }
            )
        }
    }

    /**
     * Indique si l'article a la valeur demandée par le filtre.
     */
    public fun correspond(article: Article, filtre: FiltreCatalogue): Boolean = when (filtre) {
        is FiltreCatalogue.ParCatégorie -> article.catégorie == filtre.catégorie
        is FiltreCatalogue.ParTaille -> article.taille == filtre.taille
        is FiltreCatalogue.ParMarque -> article.marque == filtre.marque
        is FiltreCatalogue.ParGenre -> article.genre == filtre.genre
    }

    /**
     * Indique si le prix de l'article a diminué.
     */
    public override fun aBaisseDePrix(article: Article): Boolean =
        article.prixPrécédent != null && article.prixPrécédent > article.prix

    /** Exclut les articles du vendeur connecté en vacances sans les supprimer de la source. */
    public suspend fun listerArticlesVisibles(): List<Article> {
        val utilisateur = sourceUtilisateurs.obtenirUtilisateurConnecté()
        return sourceArticles.listerArticles(false).filter { article ->
            !utilisateur.modeVacances || article.vendeur != utilisateur.prénom
        }
    }
}