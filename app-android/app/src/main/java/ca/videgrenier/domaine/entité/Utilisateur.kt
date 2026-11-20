package ca.videgrenier.domaine.entité

/**
 * Utilisateur tel que l'API le décrit (vue publique) avec son état du mode vacances.
 */
data class Utilisateur(
    val identifiant: Long,
    val prenom: String,
    val photo: String?,
    val modeVacances: Boolean
)