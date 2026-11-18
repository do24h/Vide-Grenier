package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourceDonnées

/**
 * Applique les règles du panier aux articles fournis par la source de données.
 */
class ModelePanierStandard(
    private val sourceDonnées: SourceDonnées
) : ModèlePanier {

    /** Ajoute l'article au panier. */
    public override suspend fun ajouterAuPanier(identifiant: Long) {
        sourceDonnées.ajouterAuPanier(identifiant)
    }

    /** Retire l'article du panier s'il y figure. */
    public override suspend fun retirerDuPanier(identifiant: Long) {
        sourceDonnées.retirerDuPanier(identifiant)
    }

    /** Retourne les articles du panier. */
    public override suspend fun listerPanier(): List<Article> =
        sourceDonnées.listerPanier()

    /** Calcule le total des articles et de leurs frais de livraison. */
    public override suspend fun calculerTotal(): Double =
        sourceDonnées.listerPanier().sumOf { article ->
            article.prix + article.prixLivraison
        }
}