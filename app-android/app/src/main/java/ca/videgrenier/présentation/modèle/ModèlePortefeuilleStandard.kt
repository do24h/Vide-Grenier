package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.TypeMouvement
import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlin.math.roundToLong
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Applique les règles du porte-monnaie aux données de la source.
 */
class ModèlePortefeuilleStandard(
    private val sourceDonnées: SourceDonnées,
    private val obtenirDateDuJour: () -> String = {
        SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
    }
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
        TypeMouvement.ACHAT, TypeMouvement.TRANSFERT -> -mouvement.montant
    }

    /** Crée un mouvement de transfert du montant disponible, daté d'aujourd'hui, et le fait enregistrer. */
    public override suspend fun transférerSolde(): RésultatTransfert {
        val solde = arrondirAuCent(sourceDonnées.obtenirPortefeuille().solde)

        if (solde <= 0.0) {
            return RésultatTransfert.SOLDE_VIDE
        }

        sourceDonnées.enregistrerTransfert(
            Mouvement(
                titre = "",
                montant = solde,
                date = obtenirDateDuJour(),
                type = TypeMouvement.TRANSFERT
            )
        )

        return RésultatTransfert.EFFECTUÉ
    }

    /** Arrondit un montant au cent le plus proche. */
    public fun arrondirAuCent(montant: Double): Double =
        (montant * 100).roundToLong() / 100.0
}