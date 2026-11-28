package ca.videgrenier.présentation.panier

import ca.videgrenier.domaine.entité.Taille

data class ArticlePanierAffichage(
    val titre: String,
    val taille: Taille,
    val prix: Double,
    val prixLivraison: Double,
    val photoUri: String? = null
)
