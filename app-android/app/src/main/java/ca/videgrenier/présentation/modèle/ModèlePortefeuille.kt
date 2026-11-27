package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Mouvement

/**
 * Contenu du porte-monnaie : les montants arrondis au cent et les mouvements du plus récent au plus ancien.
 */
data class PorteMonnaie(
    val solde: Double,
    val montantEnAttente: Double,
    val mouvements: List<Mouvement>
)

/**
 * Résultat d'une demande de transfert du solde.
 */
enum class RésultatTransfert {
    EFFECTUÉ,
    SOLDE_VIDE
}

/**
 * Règles du porte-monnaie : rassembler le solde, le montant en attente et l'historique des mouvements.
 */
interface ModèlePortefeuille {

    /** Retourne le porte-monnaie de l'utilisateur connecté. */
    suspend fun obtenirPorteMonnaie(): PorteMonnaie

    /** Retourne le montant du mouvement avec son signe : positif pour une vente, négatif pour un achat. */
    fun montantSigné(mouvement: Mouvement): Double

    /** Transfère tout le montant disponible vers le compte bancaire, ou refuse si le solde est nul. */
    suspend fun transférerSolde(): RésultatTransfert
}