package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État

/**
 * Crée les articles fictifs du catalogue initial.
 */
public fun créerArticlesFictifs(): List<Article> {
    return listOf(
        Article(
            titre = "T-shirt côtelé",
            prix = 12.0, taille = Taille.S,
            catégorie = Catégorie.HAUTS, état = État.TRÈS_BON,
            marque = "Simons", genre = Genre.FEMME,
            description = "T-shirt côtelé blanc, porté quelques fois. Aucun défaut.",
            vendeur = "Camille",
            quartier = "Rosemont · La Petite-Patrie",
            largeurCm = 45, longueurCm = 60,
            prixLivraison = 5.0
        ),
        Article(
            titre = "T-shirt terracotta",
            prix = 28.0, taille = Taille.M,
            catégorie = Catégorie.HAUTS, état = État.NEUF,
            marque = "Simons", genre = Genre.FEMME,
            description = "Couleur terracotta, jamais porté, étiquette encore attachée.",
            vendeur = "Sophie",
            quartier = "Plateau-Mont-Royal",
            largeurCm = 48, longueurCm = 62,
            prixLivraison = 5.0, prixPrécédent = 35.0
        ),
        Article(
            titre = "Haut de saison",
            prix = 16.0, taille = Taille.L,
            catégorie = Catégorie.HAUTS, état = État.TRÈS_BON,
            marque = "Uniqlo", genre = Genre.UNISEXE,
            description = "Haut léger, idéal pour l'automne.",
            vendeur = "Marc", quartier = "Villeray",
            largeurCm = 52, longueurCm = 68,
            prixLivraison = 6.0
        ),
        Article(
            titre = "T-shirt décontracté",
            prix = 10.0, taille = Taille.S,
            catégorie = Catégorie.HAUTS, état = État.BON,
            marque = "H&M", genre = Genre.FEMME,
            description = "T-shirt confortable, légères traces d'usure au col.",
            vendeur = "Léa", quartier = "Hochelaga",
            largeurCm = 44, longueurCm = 59,
            prixLivraison = 5.0
        ),
        Article(
            titre = "Haut léger",
            prix = 18.0, taille = Taille.M,
            catégorie = Catégorie.HAUTS, état = État.TRÈS_BON,
            marque = "Zara", genre = Genre.FEMME,
            description = "Haut fluide en viscose, parfait pour le printemps.",
            vendeur = "Inès", quartier = "Côte-des-Neiges",
            largeurCm = 47, longueurCm = 61,
            prixLivraison = 5.0, prixPrécédent = 22.0
        ),
        Article(
            titre = "T-shirt classique",
            prix = 14.0, taille = Taille.L,
            catégorie = Catégorie.HAUTS, état = État.TRÈS_BON,
            marque = "Gap", genre = Genre.HOMME,
            description = "T-shirt en coton, coupe droite, bleu marine.",
            vendeur = "Samuel", quartier = "Verdun",
            largeurCm = 54, longueurCm = 70,
            prixLivraison = 6.0
        )
    )
}