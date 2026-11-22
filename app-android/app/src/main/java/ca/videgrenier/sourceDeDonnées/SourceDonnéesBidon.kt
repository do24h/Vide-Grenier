package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.OptionsPublication
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.entité.Publication
import ca.videgrenier.domaine.entité.Utilisateur
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Source en mémoire : garde directement les articles dans ses listes de favoris et de panier.
 */
class SourceDonnéesBidon(
    private val optionsPublication: OptionsPublication,
    private val marqueParDéfaut: String,
    private val nomVendeur: String
) : SourceDonnées {

    private val verrou = Mutex()

    private val articles = créerArticlesFictifs().toMutableList()

    private val favoris = mutableListOf<Article>()

    private val panier = mutableListOf<Article>()

    private val utilisateurConnecté = Utilisateur(
        prénom = nomVendeur,
        photo = null,
        modeVacances = false
    )

    private val portefeuille = Portefeuille(solde = 48.0)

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

    /** Indique si un article est dans les favoris. */
    public override suspend fun estFavori(
        article: Article
    ): Boolean {
        delay(200)

        return verrou.withLock {
            article in favoris
        }
    }

    /** Ajoute ou retire un favori et retourne son nouvel état. */
    public override suspend fun basculerFavori(
        article: Article
    ): Boolean {
        delay(200)

        return verrou.withLock {
            if (article in favoris) {
                favoris.remove(article)
            } else {
                favoris.add(article)
            }

            article in favoris
        }
    }

    /** Retourne les articles favoris, dans l'ordre du catalogue. */
    public override suspend fun listerFavoris(): List<Article> {
        delay(200)

        return verrou.withLock {
            articles.filter { it in favoris }
        }
    }

    /** Ajoute un article au panier sans doublon. */
    public override suspend fun ajouterAuPanier(
        article: Article
    ) {
        delay(200)

        verrou.withLock {
            if (article !in panier) {
                panier.add(article)
            }
        }
    }

    /** Retire un article du panier s'il y figure. */
    public override suspend fun retirerDuPanier(
        article: Article
    ) {
        delay(200)

        verrou.withLock {
            panier.remove(article)
        }
    }

    /** Retourne les articles du panier, dans l'ordre du catalogue. */
    public override suspend fun listerPanier(): List<Article> {
        delay(200)

        return verrou.withLock {
            articles.filter { it in panier }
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
            val photos = publication.photosUri.ifEmpty {
                listOfNotNull(publication.photoUri)
            }

            val nouvelArticle = Article(
                titre = publication.titre,
                prix = publication.prix,
                taille = publication.taille,
                catégorie = publication.catégorie,
                état = publication.état,
                marque = publication.marque.ifBlank { marqueParDéfaut },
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

    /** Retourne l'utilisateur connecté (GET /utilisateurs/{utilisateurId}). */
    public override suspend fun obtenirUtilisateurConnecté(): Utilisateur {
        delay(200)
        return utilisateurConnecté
    }

    /** Retourne le portefeuille de l'utilisateur connecté (GET /utilisateurs/{utilisateurId}/portefeuille). */
    public override suspend fun obtenirPortefeuille(): Portefeuille {
        delay(200)
        return verrou.withLock { portefeuille }
    }
}