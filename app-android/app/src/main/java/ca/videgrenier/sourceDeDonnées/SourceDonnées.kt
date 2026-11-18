package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.OptionsPublication
import ca.videgrenier.domaine.entité.Publication
/**
 * Source des données de l'application : articles, favoris, panier et publication.
 * Les Présentateurs et les modèles ne connaissent que cette interface.
 */
interface SourceDonnées  {

    /** Retourne les articles, triés par prix si demandé. */
    suspend fun listerArticles(trierParPrix: Boolean): List<Article>

    /** Retourne l'article correspondant, ou null s'il est introuvable. */
    suspend fun trouverArticleParIdentifiant(identifiant: Long): Article?

    /** Indique si l'article est dans les favoris. */
    suspend fun estFavori(identifiant: Long): Boolean

    /** Ajoute ou retire un favori et retourne son nouvel état. */
    suspend fun basculerFavori(identifiant: Long): Boolean

    /** Retourne les articles favoris. */
    suspend fun listerFavoris(): List<Article>

    /** Ajoute un article au panier. */
    suspend fun ajouterAuPanier(identifiant: Long)

    /** Retourne les articles du panier. */
    suspend fun listerPanier(): List<Article>

    /** Retire un article du panier s'il y figure. */
    suspend fun retirerDuPanier(identifiant: Long)

    /** Retourne les choix disponibles pour la publication. */
    suspend fun obtenirOptionsPublication(): OptionsPublication

    /** Ajoute l'article publié au catalogue. */
    suspend fun publierArticle(publication: Publication)
}
