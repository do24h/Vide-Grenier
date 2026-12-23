package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille

data class ModèleDétailAffichage(
    val titre: String,
    val prix: String,
    val marque: String,
    val état: État,
    val taille: Taille,
    val catégorie: Catégorie,
    val genre: Genre,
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