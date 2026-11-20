package ca.videgrenier.domaine.entité

/**
 * Informations formatées à afficher sur l'écran de détail d'un article.
 */
data class ModèleArticleDétail(
    val titre: String,
    val prix: String,
    val attributs: String,
    val description: String,
    val dimensions: String,
    val livraison: String,
    val vendeur: String,
    val estFavori: Boolean,
    val libelleFavori: String,
    val photoUri: String? = null,
    val estDansPanier: Boolean = false
)