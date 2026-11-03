package ca.videgrenier.présentateur.détails

/**
 * Textes prêts à afficher pour l'écran de détail d'un article.
 */
data class ArticleDetail(
    val titre: String,
    val prix: String,
    val attributs: String,
    val description: String,
    val dimensions: String,
    val livraison: String,
    val vendeur: String,
    val libelleFavori: String,
    val photoUri: String? = null
)
