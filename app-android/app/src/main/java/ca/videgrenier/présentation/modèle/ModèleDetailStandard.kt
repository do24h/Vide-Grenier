package ca.videgrenier.présentation.modèle

import ca.videgrenier.sourceDeDonnées.SourceDonnées

/**
 * Implémentation du modèle de l'écran de détail, construite sur une source de données.
 */
class ModeleDetailStandard(
    private val sourceDonnees: SourceDonnées
) : ModeleDetail {

    /**
     * Cherche l'article dans la source et traduit son absence en [ResultatArticle.Introuvable].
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
     * Ajoute ou retire le favori dans la source et retourne son nouvel état.
     */
    public override suspend fun basculerFavori(identifiant: Long): Boolean =
        sourceDonnees.basculerFavori(identifiant)

    /**
     * Ajoute l'article au panier de la source.
     */
    public override suspend fun ajouterAuPanier(identifiant: Long) {
        sourceDonnees.ajouterAuPanier(identifiant)
    }
}