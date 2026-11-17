package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article

interface ModèleFavoris {
    /** Indique si l’article figure dans les favoris. */
    suspend fun estFavori(identifiant: Long): Boolean

    /** Inverse l’état du favori et retourne son nouvel état. */
    suspend fun basculerFavori(identifiant: Long): Boolean

    /** Retourne les articles favoris. */
    suspend fun listerFavoris(): List<Article>

    /** Retire l’article des favoris s’il y figure. */
    suspend fun retirerFavori(identifiant: Long)

    /** Indique si le prix actuel est inférieur au prix précédent. */
    fun aBaisseDePrix(article: Article): Boolean
}