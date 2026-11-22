package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.OptionsPublication
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.entité.Publication
import ca.videgrenier.domaine.entité.Utilisateur

/**
 * Source des données de l'application : articles, favoris, panier et publication.
 * Les modèles ne connaissent que cette interface. Les articles n'ont pas d'identifiant :
 * chaque source retrouve sa propre clé interne à partir de l'article reçu.
 */
interface SourceDonnées {

    /** Retourne les articles, triés par prix si demandé. */
    suspend fun listerArticles(trierParPrix: Boolean): List<Article>

    /** Indique si l'article est dans les favoris. */
    suspend fun estFavori(article: Article): Boolean

    /** Ajoute ou retire un favori et retourne son nouvel état. */
    suspend fun basculerFavori(article: Article): Boolean

    /** Retourne les articles favoris. */
    suspend fun listerFavoris(): List<Article>

    /** Ajoute un article au panier. */
    suspend fun ajouterAuPanier(article: Article)

    /** Retourne les articles du panier. */
    suspend fun listerPanier(): List<Article>

    /** Retire un article du panier s'il y figure. */
    suspend fun retirerDuPanier(article: Article)

    /** Retourne les choix disponibles pour la publication. */
    suspend fun obtenirOptionsPublication(): OptionsPublication

    /** Ajoute l'article publié au catalogue. */
    suspend fun publierArticle(publication: Publication)

    /**
     * Retourne l'utilisateur connecté (GET /utilisateurs/{utilisateurId}).
     * La source sait qui est connecté : l'identifiant ne sort pas de la couche des données.
     */
    suspend fun obtenirUtilisateurConnecté(): Utilisateur

    /** Retourne le portefeuille de l'utilisateur connecté (GET /utilisateurs/{utilisateurId}/portefeuille). */
    suspend fun obtenirPortefeuille(): Portefeuille
}