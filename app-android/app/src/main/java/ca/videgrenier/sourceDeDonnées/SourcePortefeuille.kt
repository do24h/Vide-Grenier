package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.Portefeuille

/** Source du porte-monnaie de l'utilisateur connecté. Tous les montants sont en cents. */
interface SourcePortefeuille {

    /** Retourne le portefeuille de l'utilisateur connecté. */
    suspend fun obtenirPortefeuille(): Portefeuille

    /** Retourne les mouvements du portefeuille de l'utilisateur connecté. */
    suspend fun listerMouvements(): List<Mouvement>

    /** Enregistre un transfert : retire son montant du solde et l'ajoute en tête des mouvements. */
    suspend fun enregistrerTransfert(mouvement: Mouvement)
}