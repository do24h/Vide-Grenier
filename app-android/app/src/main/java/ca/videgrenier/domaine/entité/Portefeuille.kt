package ca.videgrenier.domaine.entité

/**
 * Portefeuille d'un utilisateur et son solde disponible.
 */
data class Portefeuille(
    val utilisateurId: Long,
    val solde: Double
)