package ca.videgrenier.domaine.entité

data class EntitéCommande(
    val article: Article,
    val prix: Long,
    val rôle: RôleCommande,
    val état: ÉtatCommande
)
