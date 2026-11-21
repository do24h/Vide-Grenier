package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article

/**
 * Résultat de la recherche d'un article : trouvé, ou introuvable.
 */
sealed class RésultatArticle {

    /**
     * L'article demandé existe.
     */
    data class Trouve(val article: Article) : RésultatArticle()

    /**
     * Aucun article ne correspond à l'identifiant demandé.
     */
    object Introuvable : RésultatArticle()
}

/**
 * Règles de l'écran de détail : obtenir un article, gérer ses favoris et l'ajouter au panier.
 */
interface ModèleDétail {

    /**
     * Retourne l'article demandé, ou [RésultatArticle.Introuvable] s'il n'existe pas.
     */
    suspend fun obtenirArticle(identifiant: Long): RésultatArticle

    /**
     * Indique si l'article figure dans les favoris.
     */
    suspend fun estFavori(identifiant: Long): Boolean

    /**
     * Ajoute l'article aux favoris ou l'en retire.
     */
    suspend fun basculerFavori(identifiant: Long): Boolean

    /**
     * Ajoute l'article au panier.
     */
    suspend fun ajouterAuPanier(identifiant: Long)
}