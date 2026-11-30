package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article

/** Source du panier, gardé sur le téléphone. */
interface SourcePanier {

    /** Ajoute un article au panier. */
    suspend fun ajouterAuPanier(article: Article)

    /** Retourne les articles du panier. */
    suspend fun listerPanier(): List<Article>

    /** Retire un article du panier s'il y figure. */
    suspend fun retirerDuPanier(article: Article)
}