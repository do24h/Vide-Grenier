package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.OptionsPublication
import ca.videgrenier.domaine.entité.Publication
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SourceDonnéesBidon(
    private val optionsPublication: OptionsPublication,
    private val marqueParDefaut: String,
    private val nomVendeur: String
) : SourceDonnées {
    private val verrou = Mutex()

    private val articles = mutableListOf(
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

    private val identifiantsFavoris = mutableSetOf<Long>()

    private val identifiantsPanier = mutableSetOf<Long>()

    /** Retourne les articles, triés par prix si demandé. */
    public override suspend fun listerArticles(
        trierParPrix: Boolean
    ): List<Article> {
        delay(200)

        return verrou.withLock {
            if (trierParPrix) {
                articles.sortedBy { it.prix }
            } else {
                articles.toList()
            }
        }
    }

    /** Retourne un article selon son identifiant. */
    public override suspend fun trouverArticleParIdentifiant(
        identifiant: Long
    ): Article? {
        delay(200)

        return verrou.withLock {
            articles.find { it.identifiant == identifiant }
        }
    }

    /** Indique si un article est dans les favoris. */
    public override suspend fun estFavori(
        identifiant: Long
    ): Boolean {
        delay(200)

        return verrou.withLock {
            identifiant in identifiantsFavoris
        }
    }

    /** Ajoute ou retire un favori et retourne son nouvel état. */
    public override suspend fun basculerFavori(
        identifiant: Long
    ): Boolean {
        delay(200)

        return verrou.withLock {
            if (identifiant in identifiantsFavoris) {
                identifiantsFavoris.remove(identifiant)
            } else {
                identifiantsFavoris.add(identifiant)
            }

            identifiant in identifiantsFavoris
        }
    }

    /** Retourne les articles favoris. */
    public override suspend fun listerFavoris(): List<Article> {
        delay(200)

        return verrou.withLock {
            articles.filter {
                it.identifiant in identifiantsFavoris
            }
        }
    }

    /** Ajoute un article au panier sans doublon. */
    public override suspend fun ajouterAuPanier(
        identifiant: Long
    ) {
        delay(200)

        verrou.withLock {
            identifiantsPanier.add(identifiant)
        }
    }

    /** Retire un article du panier s'il y figure. */
    public override suspend fun retirerDuPanier(
        identifiant: Long
    ) {
        delay(200)

        verrou.withLock {
            identifiantsPanier.remove(identifiant)
        }
    }

    /** Retourne les articles du panier. */
    public override suspend fun listerPanier(): List<Article> {
        delay(200)

        return verrou.withLock {
            articles.filter {
                it.identifiant in identifiantsPanier
            }
        }
    }

    /** Retourne les choix disponibles pour la publication. */
    public override suspend fun obtenirOptionsPublication(): OptionsPublication {
        delay(200)

        return optionsPublication
    }

    /** Ajoute l'article publié en tête du catalogue. */
    public override suspend fun publierArticle(
        publication: Publication
    ) {
        delay(200)

        verrou.withLock {
            val nouvelIdentifiant =
                (articles.maxOfOrNull { it.identifiant } ?: 0L) + 1L

            val photos = publication.photosUri.ifEmpty {
                listOfNotNull(publication.photoUri)
            }

            val nouvelArticle = Article(
                identifiant = nouvelIdentifiant,
                titre = publication.titre,
                prix = publication.prix,
                taille = publication.taille,
                categorie = publication.categorie,
                etat = publication.etat,
                marque = publication.marque.ifBlank { marqueParDefaut },
                genre = publication.genre,
                description = publication.description,
                vendeur = nomVendeur,
                quartier = "Rosemont · La Petite-Patrie",
                largeurCm = 45,
                longueurCm = 60,
                prixLivraison = 5.0,
                photoUri = photos.firstOrNull(),
                photosUri = photos
            )

            articles.add(0, nouvelArticle)
        }
    }
}
