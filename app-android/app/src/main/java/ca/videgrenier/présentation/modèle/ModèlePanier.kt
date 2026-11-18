package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article

/**
 * Règles du panier : ajouter et retirer des articles, lister son contenu et calculer son total.
 */
interface ModèlePanier {

    /** Ajoute l'article au panier. */
    suspend fun ajouterAuPanier(identifiant: Long)

    /** Retire l'article du panier s'il y figure. */
    suspend fun retirerDuPanier(identifiant: Long)

    /** Retourne les articles du panier. */
    suspend fun listerPanier(): List<Article>

    /** Calcule le total des articles et de leurs frais de livraison. */
    suspend fun calculerTotal(): Double
}