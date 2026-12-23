package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.TypeMouvement

/**
 * Crée les mouvements fictifs du portefeuille de démonstration.
 */
public fun créerMouvementsFictifs(): List<Mouvement> {
    return listOf(
        Mouvement(titre = "T-shirt côtelé", montant = 1200, date = "2026-11-18", type = TypeMouvement.VENTE),
        Mouvement(titre = "Jean droit", montant = 2500, date = "2026-11-12", type = TypeMouvement.ACHAT),
        Mouvement(titre = "Chemise en lin", montant = 1900, date = "2026-11-21", type = TypeMouvement.VENTE),
        Mouvement(titre = "Haut léger", montant = 1800, date = "2026-11-05", type = TypeMouvement.ACHAT)
    )
}