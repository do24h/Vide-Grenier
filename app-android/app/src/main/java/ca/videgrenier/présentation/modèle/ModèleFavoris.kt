package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article

interface ModèleFavoris {
    /** Indique si l’article figure dans les favoris. */
    suspend fun estFavori(article: Article): Boolean

    /** Inverse l’état du favori et retourne son nouvel état. */
    suspend fun basculerFavori(article: Article): Boolean

    /** Retourne les articles favoris. */
    suspend fun listerFavoris(): List<Article>

    /** Retire l’article des favoris s’il y figure. */
    suspend fun retirerFavori(article: Article)

    /** Indique si le prix actuel est inférieur au prix précédent. */
    fun aBaisseDePrix(article: Article): Boolean
}