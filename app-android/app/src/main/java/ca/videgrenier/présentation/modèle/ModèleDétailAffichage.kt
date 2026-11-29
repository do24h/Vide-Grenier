package ca.videgrenier.présentation.modèle

/**
 * Informations formatées que l'écran de détail affiche pour un article.
 */
data class `ModèleDétailAffichage`(
    val titre: String,
    val prix: String,
    val attributs: String,
    val description: String,
    val dimensions: String,
    val livraison: String,
    val vendeur: String,
    val estFavori: Boolean,
    val libelléFavori: String,
    val photoUri: String? = null,
    val estDansPanier: Boolean = false,
    val ancienPrix: String? = null,
    val photosUri: List<String> = emptyList()
)