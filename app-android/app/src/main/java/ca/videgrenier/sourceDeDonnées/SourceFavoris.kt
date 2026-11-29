package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article

/** Source des favoris de l'utilisateur connecté. */
interface SourceFavoris {

    /** Indique si l'article est dans les favoris. */
    suspend fun estFavori(article: Article): Boolean

    /** Ajoute ou retire un favori et retourne son nouvel état. */
    suspend fun basculerFavori(article: Article): Boolean

    /** Retourne les articles favoris. */
    suspend fun listerFavoris(): List<Article>
}