package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Annonce
import ca.videgrenier.domaine.entité.Article

/**
 * Source des articles : catalogue, publication et annonces de l'utilisateur connecté.
 * Les articles n'ont pas d'identifiant : la source retrouve sa propre clé à partir de l'article reçu.
 */
interface SourceArticles {

    /** Retourne les articles, triés par prix si demandé. */
    suspend fun listerArticles(trierParPrix: Boolean): List<Article>

    /** Ajoute l'article publié au catalogue. */
    suspend fun publierArticle(article: Article)

    /** Retourne les annonces de l'utilisateur connecté, actives et vendues, avec leurs favoris. */
    suspend fun listerAnnonces(): List<Annonce>
}