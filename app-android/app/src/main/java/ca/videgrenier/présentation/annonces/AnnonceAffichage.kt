package ca.videgrenier.présentation.annonces

/**
 * Informations d'une annonce telles que la carte les affiche.
 */
data class AnnonceAffichage(
    val titre: String,
    val taille: String,
    val prix: Long,
    val photoUri: String?,
    val nombreFavoris: Int
)