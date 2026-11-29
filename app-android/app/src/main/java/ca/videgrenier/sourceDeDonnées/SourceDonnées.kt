package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.entité.Utilisateur
import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.Annonce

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

    /** Ajoute l'article publié au catalogue. */
    suspend fun publierArticle(article: Article)

    /**
     * Retourne l'utilisateur connecté (GET /utilisateurs/{utilisateurId}).
     * La source sait qui est connecté : l'identifiant ne sort pas de la couche des données.
     */
    suspend fun obtenirUtilisateurConnecté(): Utilisateur

    /** Active ou désactive le mode vacances de l'utilisateur connecté. */
    suspend fun modifierModeVacances(estActivé: Boolean)

    /** Retourne le portefeuille de l'utilisateur connecté (GET /utilisateurs/{utilisateurId}/portefeuille). */
    suspend fun obtenirPortefeuille(): Portefeuille
    /** Retourne les ventes et les achats de l'utilisateur connecté. */
    suspend fun listerCommandes(): List<EntitéCommande>

    /** Retourne les mouvements du portefeuille de l'utilisateur connecté. */
    suspend fun listerMouvements(): List<Mouvement>

    /** Enregistre un transfert : retire son montant du solde et l'ajoute en tête des mouvements. */
    suspend fun enregistrerTransfert(mouvement: Mouvement)

    /** Retourne les annonces de l'utilisateur connecté, actives et vendues, avec leurs vues et leurs favoris. */
    suspend fun listerAnnonces(): List<Annonce>
}