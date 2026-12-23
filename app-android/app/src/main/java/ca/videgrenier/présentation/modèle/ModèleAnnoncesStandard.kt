package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Annonce
import ca.videgrenier.sourceDeDonnées.SourceArticles

/**
 * Modèle de l'écran Mes annonces : retourne seulement les annonces actives.
 */
class ModèleAnnoncesStandard(
    private val sourceArticles: SourceArticles
) : ModèleAnnonces {

    /**
     * Exclut les annonces vendues sans modifier les annonces de la source.
     */
    public override suspend fun listerAnnonces(): List<Annonce> =
        sourceArticles.listerAnnonces().filter { annonce ->
            !annonce.estVendue
        }
}