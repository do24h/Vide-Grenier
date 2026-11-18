package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article

/**
 * Crée les articles fictifs du catalogue initial.
 */
public fun créerArticlesFictifs(): List<Article> {
    return listOf(
        Article(
            identifiant = 1, titre = "T-shirt côtelé",
            prix = 12.0, taille = "S",
            categorie = "Hauts", etat = "Très bon",
            marque = "Simons", genre = "Femme",
            description = "T-shirt côtelé blanc, porté quelques fois. Aucun défaut.",
            vendeur = "Camille",
            quartier = "Rosemont · La Petite-Patrie",
            largeurCm = 45, longueurCm = 60,
            prixLivraison = 5.0
        ),
        Article(
            identifiant = 2, titre = "T-shirt terracotta",
            prix = 28.0, taille = "M",
            categorie = "Hauts", etat = "Neuf",
            marque = "Simons", genre = "Femme",
            description = "Couleur terracotta, jamais porté, étiquette encore attachée.",
            vendeur = "Sophie",
            quartier = "Plateau-Mont-Royal",
            largeurCm = 48, longueurCm = 62,
            prixLivraison = 5.0, prixPrecedent = 35.0
        ),
        Article(
            identifiant = 3, titre = "Haut de saison",
            prix = 16.0, taille = "L",
            categorie = "Hauts", etat = "Très bon",
            marque = "Uniqlo", genre = "Unisexe",
            description = "Haut léger, idéal pour l'automne.",
            vendeur = "Marc", quartier = "Villeray",
            largeurCm = 52, longueurCm = 68,
            prixLivraison = 6.0
        ),
        Article(
            identifiant = 4, titre = "T-shirt décontracté",
            prix = 10.0, taille = "S",
            categorie = "Hauts", etat = "Bon",
            marque = "H&M", genre = "Femme",
            description = "T-shirt confortable, légères traces d'usure au col.",
            vendeur = "Léa", quartier = "Hochelaga",
            largeurCm = 44, longueurCm = 59,
            prixLivraison = 5.0
        ),
        Article(
            identifiant = 5, titre = "Haut léger",
            prix = 18.0, taille = "M",
            categorie = "Hauts", etat = "Très bon",
            marque = "Zara", genre = "Femme",
            description = "Haut fluide en viscose, parfait pour le printemps.",
            vendeur = "Inès", quartier = "Côte-des-Neiges",
            largeurCm = 47, longueurCm = 61,
            prixLivraison = 5.0, prixPrecedent = 22.0
        ),
        Article(
            identifiant = 6, titre = "T-shirt classique",
            prix = 14.0, taille = "L",
            categorie = "Hauts", etat = "Très bon",
            marque = "Gap", genre = "Homme",
            description = "T-shirt en coton, coupe droite, bleu marine.",
            vendeur = "Samuel", quartier = "Verdun",
            largeurCm = 54, longueurCm = 70,
            prixLivraison = 6.0
        )
    )
}