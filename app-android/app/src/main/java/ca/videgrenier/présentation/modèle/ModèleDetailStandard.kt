package ca.videgrenier.présentation.modèle

import ca.videgrenier.sourceDeDonnées.SourceDonnées

/**
 * Implémentation du modèle de l'écran de détail, construite sur une source de données.
 */
class ModèleDetailStandard(
    private val sourceDonnees: SourceDonnées
) : ModèleDetail {

    /**
     * Cherche l'article et traduit son absence en [ResultatArticle.Introuvable].
     */
    public override suspend fun obtenirArticle(identifiant: Long): ResultatArticle {
        val article = sourceDonnees.trouverArticleParIdentifiant(identifiant)
        return if (article == null) {
            ResultatArticle.Introuvable
        } else {
            ResultatArticle.Trouve(article)
        }
    }

    /**
     * Demande à la source si l'article est dans les favoris.
     */
    public override suspend fun estFavori(identifiant: Long): Boolean =
        sourceDonnees.estFavori(identifiant)

    /**
     * Inverse l'état favori de l'article.
     */
    public override suspend fun basculerFavori(identifiant: Long): Boolean =
        sourceDonnees.basculerFavori(identifiant)

    /**
     * Ajoute l'article au panier.
     */
    public override suspend fun ajouterAuPanier(identifiant: Long) {
        sourceDonnees.ajouterAuPanier(identifiant)
    }
}