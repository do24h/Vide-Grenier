package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Annonce
import ca.videgrenier.sourceDeDonnées.SourceDonnées

/**
 * Modèle de l'écran Mes annonces : sépare les annonces actives des annonces vendues.
 */
class ModèleAnnoncesStandard(
    private val sourceDonnées: SourceDonnées
) : ModèleAnnonces {

    /**
     * Filtre les annonces de la source selon leur statut sans les modifier.
     */
    public override suspend fun listerAnnonces(vendues: Boolean): List<Annonce> =
        sourceDonnées.listerAnnonces().filter { annonce ->
            annonce.estVendue == vendues
        }
}