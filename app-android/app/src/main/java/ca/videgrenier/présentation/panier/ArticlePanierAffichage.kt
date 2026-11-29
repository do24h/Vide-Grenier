package ca.videgrenier.présentation.panier

import ca.videgrenier.domaine.entité.Taille

data class ArticlePanierAffichage(
    val titre: String,
    val taille: Taille,
    val prix: Long,
    val prixLivraison: Long,
    val photoUri: String? = null
)
