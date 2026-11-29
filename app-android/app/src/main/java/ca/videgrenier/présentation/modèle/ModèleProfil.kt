package ca.videgrenier.présentation.modèle

/**
 * Informations du profil prêtes à afficher : prénom, photo, solde et mode vacances.
 */
data class ProfilUtilisateur(
    val prénom: String,
    val photo: String?,
    val solde: Long,
    val modeVacances: Boolean
)

/**
 * Règles du profil : rassembler les informations de l'utilisateur connecté et son solde.
 */
interface ModèleProfil {

    /** Retourne le profil de l'utilisateur connecté avec son solde en cents. */
    suspend fun obtenirProfil(): ProfilUtilisateur
}