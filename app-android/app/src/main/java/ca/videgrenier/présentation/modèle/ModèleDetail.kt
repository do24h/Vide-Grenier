package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article

/**
 * Résultat de la recherche d'un article : trouvé, ou introuvable.
 */
sealed class ResultatArticle {

    /**
     * L'article demandé existe.
     */
    data class Trouve(val article: Article) : ResultatArticle()

    /**
     * Aucun article ne correspond à l'identifiant demandé.
     */
    object Introuvable : ResultatArticle()
}

/**
 * Règles de l'écran de détail : obtenir un article.
 */
interface ModèleDetail {

    /**
     * Retourne l'article correspondant à l'identifiant, ou [ResultatArticle.Introuvable] s'il n'existe pas.
     */
    suspend fun obtenirArticle(identifiant: Long): ResultatArticle
}