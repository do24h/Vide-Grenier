package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.TypeMouvement
import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlin.math.roundToLong

/**
 * Applique les règles du porte-monnaie aux données de la source.
 */
class ModèlePortefeuilleStandard(
    private val sourceDonnées: SourceDonnées
) : ModèlePortefeuille {

    /** Retourne les montants arrondis au cent et les mouvements du plus récent au plus ancien. */
    public override suspend fun obtenirPorteMonnaie(): PorteMonnaie {
        val portefeuille = sourceDonnées.obtenirPortefeuille()
        val mouvements = sourceDonnées.listerMouvements()
            .sortedByDescending { mouvement -> mouvement.date }

        return PorteMonnaie(
            solde = arrondirAuCent(portefeuille.solde),
            montantEnAttente = arrondirAuCent(portefeuille.montantEnAttente),
            mouvements = mouvements
        )
    }

    /** Retourne le montant du mouvement avec son signe : positif pour une vente, négatif pour un achat. */
    public override fun montantSigné(mouvement: Mouvement): Double = when (mouvement.type) {
        TypeMouvement.VENTE -> mouvement.montant
        TypeMouvement.ACHAT -> -mouvement.montant
    }

    /** Arrondit un montant au cent le plus proche. */
    public fun arrondirAuCent(montant: Double): Double =
        (montant * 100).roundToLong() / 100.0
}