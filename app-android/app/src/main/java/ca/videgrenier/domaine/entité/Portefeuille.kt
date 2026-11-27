package ca.videgrenier.domaine.entité

/**
 * Portefeuille d'un utilisateur : son solde disponible et le montant de ses ventes encore en attente.
 */
data class Portefeuille(
    val solde: Double,
    val montantEnAttente: Double
)