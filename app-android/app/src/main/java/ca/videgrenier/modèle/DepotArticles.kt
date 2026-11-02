package ca.videgrenier.modèle
/**
 * Source de données simulée : tout est gardé en mémoire, sans réseau, fichier ni base de données.
 */
object DepotArticles {

    private val articles = mutableListOf(
        Article(
            identifiant = 1, titre = "T-shirt côtelé", prix = 12.0, taille = "S",
            categorie = "Hauts", etat = "Très bon", marque = "Simons", genre = "Femme",
            description = "T-shirt côtelé blanc, porté quelques fois. Aucun défaut.",
            vendeur = "Camille", quartier = "Rosemont · La Petite-Patrie",
            largeurCm = 45, longueurCm = 60, prixLivraison = 5.0
        ),
        Article(
            identifiant = 2, titre = "T-shirt terracotta", prix = 28.0, taille = "M",
            categorie = "Hauts", etat = "Neuf", marque = "Simons", genre = "Femme",
            description = "Couleur terracotta, jamais porté, étiquette encore attachée.",
            vendeur = "Sophie", quartier = "Plateau-Mont-Royal",
            largeurCm = 48, longueurCm = 62, prixLivraison = 5.0,
            prixPrecedent = 35.0
        ),
        Article(
            identifiant = 3, titre = "Haut de saison", prix = 16.0, taille = "L",
            categorie = "Hauts", etat = "Très bon", marque = "Uniqlo", genre = "Unisexe",
            description = "Haut léger, idéal pour l'automne.",
            vendeur = "Marc", quartier = "Villeray",
            largeurCm = 52, longueurCm = 68, prixLivraison = 6.0
        ),
        Article(
            identifiant = 4, titre = "T-shirt décontracté", prix = 10.0, taille = "S",
            categorie = "Hauts", etat = "Bon", marque = "H&M", genre = "Femme",
            description = "T-shirt confortable, légères traces d'usure au col.",
            vendeur = "Léa", quartier = "Hochelaga",
            largeurCm = 44, longueurCm = 59, prixLivraison = 5.0
        ),
        Article(
            identifiant = 5, titre = "Haut léger", prix = 18.0, taille = "M",
            categorie = "Hauts", etat = "Très bon", marque = "Zara", genre = "Femme",
            description = "Haut fluide en viscose, parfait pour le printemps.",
            vendeur = "Inès", quartier = "Côte-des-Neiges",
            largeurCm = 47, longueurCm = 61, prixLivraison = 5.0,
            prixPrecedent = 22.0
        ),
        Article(
            identifiant = 6, titre = "T-shirt classique", prix = 14.0, taille = "L",
            categorie = "Hauts", etat = "Très bon", marque = "Gap", genre = "Homme",
            description = "T-shirt en coton, coupe droite, bleu marine.",
            vendeur = "Samuel", quartier = "Verdun",
            largeurCm = 54, longueurCm = 70, prixLivraison = 6.0
        )
    )
    private val identifiantsFavoris = mutableSetOf<Long>()

    private val identifiantsPanier = mutableSetOf<Long>()

    /**
     * Retourne tous les articles, triés du moins cher au plus cher si demandé.
     */
    fun listerArticles(trierParPrix: Boolean): List<Article> =
        if (trierParPrix) articles.sortedBy { it.prix } else articles.toList()

    /**
     * Retourne l'article correspondant à l'identifiant, ou null s'il n'existe pas.
     */
    fun trouverArticleParIdentifiant(identifiant: Long): Article? =
        articles.find { it.identifiant == identifiant }

    /**
     * Indique si l'article fait partie des favoris.
     */
    fun estFavori(identifiant: Long): Boolean = identifiant in identifiantsFavoris

    /**
     * Ajoute l'article aux favoris s'il n'y est pas, sinon l'en retire.
     * Retourne true si l'article est favori après l'opération.
     */
    fun basculerFavori(identifiant: Long): Boolean {
        if (estFavori(identifiant)) {
            identifiantsFavoris.remove(identifiant)
        } else {
            identifiantsFavoris.add(identifiant)
        }
        return estFavori(identifiant)
    }

    /**
     * Retourne les articles marqués comme favoris.
     */
    fun listerFavoris(): List<Article> =
        articles.filter { it.identifiant in identifiantsFavoris }

    /**
     * Ajoute l'article au panier.
     */
    fun ajouterAuPanier(identifiant: Long) {
        identifiantsPanier.add(identifiant)
    }

    /**
     * Retourne un article similaire à celui demandé, ou null s'il n'y en a pas.
     */
    fun trouverArticleSimilaire(identifiant: Long): Article? =
        articles.firstOrNull { it.identifiant != identifiant }

    /**
     * Retourne les choix proposés pour la publication d'un article.
     */
    fun obtenirOptionsPublication(): OptionsPublication = OptionsPublication(
        categories = listOf("Hauts", "Pantalons", "Robes", "Accessoires"),
        tailles = listOf("XS", "S", "M", "L", "XL"),
        etats = listOf("Neuf", "Très bon", "Bon"),
        genres = listOf("Femme", "Homme", "Unisexe")
    )

    /**
     * Publie un nouvel article en tête du catalogue, avec un identifiant généré.
     */
    fun publierArticle(publication: Publication) {
        val nouvelIdentifiant = (articles.maxOfOrNull { it.identifiant } ?: 0) + 1
        val nouvelArticle = Article(
            identifiant = nouvelIdentifiant,
            titre = publication.titre,
            prix = publication.prix,
            taille = publication.taille,
            categorie = publication.categorie,
            etat = publication.etat,
            marque = publication.marque.ifBlank { "Sans marque" },
            genre = publication.genre,
            description = publication.description,
            vendeur = "Vous",
            quartier = "Rosemont · La Petite-Patrie",
            largeurCm = 45,
            longueurCm = 60,
            prixLivraison = 5.0
        )
        articles.add(0, nouvelArticle)
    }
}