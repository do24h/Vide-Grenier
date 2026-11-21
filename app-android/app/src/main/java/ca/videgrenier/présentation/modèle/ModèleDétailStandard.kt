package ca.videgrenier.présentation.modèle

import ca.videgrenier.sourceDeDonnées.SourceDonnées

/**
 * Implémentation du modèle de l'écran de détail, construite sur une source de données.
 */
class ModèleDétailStandard(
    private val sourceDonnées: SourceDonnées
) : ModèleDétail {

    /**
     * Cherche l'article et traduit son absence en [RésultatArticle.Introuvable].
     */
    public override suspend fun obtenirArticle(identifiant: Long): RésultatArticle {
        val article = sourceDonnées.trouverArticleParIdentifiant(identifiant)
        return if (article == null) {
            RésultatArticle.Introuvable
        } else {
            RésultatArticle.Trouve(article)
        }
    }

    /**
     * Demande à la source si l'article est dans les favoris.
     */
    public override suspend fun estFavori(identifiant: Long): Boolean =
        sourceDonnées.estFavori(identifiant)

    /**
     * Inverse l'état favori de l'article.
     */
    public override suspend fun basculerFavori(identifiant: Long): Boolean =
        sourceDonnées.basculerFavori(identifiant)

    /**
     * Ajoute l'article au panier.
     */
    public override suspend fun ajouterAuPanier(identifiant: Long) {
        sourceDonnées.ajouterAuPanier(identifiant)
    }
}