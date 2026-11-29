package ca.videgrenier.présentation.annonces

/**
 * Informations d'une annonce telles que la carte les affiche.
 */
data class AnnonceAffichage(
    val titre: String,
    val taille: String,
    val prix: Double,
    val photoUri: String?,
    val nombreVues: Int,
    val nombreFavoris: Int
)