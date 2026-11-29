package ca.videgrenier.domaine.entité

/**
 * Article publié par l'utilisateur connecté, avec son statut de vente et ses statistiques.
 */
data class Annonce(
    val article: Article,
    val estVendue: Boolean,
    val nombreVues: Int,
    val nombreFavoris: Int
)