package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article

/**
 * Critère servant à classer les articles du catalogue.
 */
enum class CritereClassement {
    CATEGORIE,
    TAILLE,
    MARQUE,
    GENRE
}

/**
 * Ordre dans lequel les prix sont triés.
 */
enum class OrdrePrix {
    CROISSANT,
    DECROISSANT
}

/**
 * Article du catalogue avec l'état prêt à afficher.
 */
data class ArticleCatalogue(
    val article: Article,
    val estFavori: Boolean,
    val aBaisseDePrix: Boolean
)

/**
 * Règles du catalogue : lister, classer, trier les prix, détecter les baisses de prix
 * et gérer les favoris et le panier depuis le catalogue.
 */
interface ModeleCatalogue {

    /**
     * Retourne les articles classés par critère, puis triés par prix si un ordre est demandé,
     * chacun avec son état de favori et de baisse de prix.
     */
    suspend fun listerArticles(
        critere: CritereClassement? = null,
        ordrePrix: OrdrePrix? = null
    ): List<ArticleCatalogue>

    /**
     * Indique si le prix de l'article a baissé par rapport à son prix précédent.
     */
    fun aBaisseDePrix(article: Article): Boolean

    /**
     * Ajoute l'article aux favoris, ou l'en retire, et retourne son nouvel état.
     */
    suspend fun basculerFavori(identifiant: Long): Boolean

    /**
     * Ajoute l'article au panier.
     */
    suspend fun ajouterAuPanier(identifiant: Long)
}