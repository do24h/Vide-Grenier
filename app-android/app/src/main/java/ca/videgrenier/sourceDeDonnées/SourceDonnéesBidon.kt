package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.OptionsPublication
import ca.videgrenier.domaine.entité.Publication
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.entité.Utilisateur

class SourceDonnéesBidon(
    private val optionsPublication: OptionsPublication,
    private val marqueParDefaut: String,
    private val nomVendeur: String
) : SourceDonnées {

    private val verrou = Mutex()

    private val articles = créerArticlesFictifs().toMutableList()

    private val identifiantsFavoris = mutableSetOf<Long>()

    private val identifiantsPanier = mutableSetOf<Long>()


    private val utilisateurs = listOf(
        Utilisateur(
            identifiant = 1,
            prenom = nomVendeur,
            photo = null,
            modeVacances = false
        )
    )

    private val portefeuilles = mutableListOf(
        Portefeuille(utilisateurId = 1, solde = 48.0)
    )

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


        /** Retourne l'utilisateur correspondant (GET /utilisateurs/{utilisateurId}). */
        public override suspend fun obtenirUtilisateur(identifiant: Long): Utilisateur {
            delay(200)
            return utilisateurs.first { utilisateur -> utilisateur.identifiant == identifiant }
        }

        /** Retourne le portefeuille de l'utilisateur (GET /utilisateurs/{utilisateurId}/portefeuille). */
        public override suspend fun obtenirPortefeuille(utilisateurId: Long): Portefeuille {
            delay(200)
            return verrou.withLock {
                portefeuilles.first { portefeuille -> portefeuille.utilisateurId == utilisateurId }
            }
        }
    }
}