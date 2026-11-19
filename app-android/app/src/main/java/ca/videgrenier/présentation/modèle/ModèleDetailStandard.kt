package ca.videgrenier.présentation.modèle

import ca.videgrenier.sourceDeDonnées.SourceDonnées

/**
 * Implémentation du modèle de l'écran de détail, construite sur une source de données.
 */
class ModèleDetailStandard(
    private val sourceDonnees: SourceDonnées
) : ModèleDetail {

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
}