package ca.videgrenier.domaine.entité

data class EntitéCommande(
    val article: Article,
    val prix: Double,
    val rôle: RôleCommande,
    val état: ÉtatCommande
)
