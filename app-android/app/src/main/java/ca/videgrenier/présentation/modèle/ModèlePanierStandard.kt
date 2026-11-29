package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourcePanier

/**
 * Applique les règles du panier aux articles fournis par la source de données.
 */
class ModèlePanierStandard(
    private val sourcePanier: SourcePanier
) : ModèlePanier {

    /** Ajoute l'article au panier. */
    public override suspend fun ajouterAuPanier(article: Article) {
        sourcePanier.ajouterAuPanier(article)
    }

    /** Retire l'article du panier s'il y figure. */
    public override suspend fun retirerDuPanier(article: Article) {
        sourcePanier.retirerDuPanier(article)
    }

    /** Retourne les articles du panier. */
    public override suspend fun listerPanier(): List<Article> =
        sourcePanier.listerPanier()

    /** Calcule le total des articles et de leurs frais de livraison. */
    public override suspend fun calculerTotal(): Long =
        sourcePanier.listerPanier().sumOf { article ->
            article.prix + article.prixLivraison
        }
}