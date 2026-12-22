package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.entité.Utilisateur
import ca.videgrenier.domaine.entité.Annonce
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ca.videgrenier.domaine.entité.Mouvement

/**
 * Source en mémoire : garde directement les articles dans ses listes de favoris et de panier.
 */
class SourceDonnéesBidon(
    private val nomVendeur: String
) : SourceArticles,
    SourceFavoris,
    SourcePanier,
    SourceUtilisateurs,
    SourcePortefeuille,
    SourceCommandes {

    private val verrou = Mutex()

    private val articles = créerArticlesFictifs().toMutableList()

    private val favoris = mutableListOf<Article>()

    private val panier = mutableListOf<Article>()

    private val commandes = créerCommandesFictives(nomVendeur)

    private var utilisateurConnecté = Utilisateur(
        prénom = nomVendeur,
        photo = null,
        modeVacances = false
    )

    private var portefeuille = Portefeuille(solde = 4800, montantEnAttente = 1900)

    private val mouvements = créerMouvementsFictifs().toMutableList()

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


    /** Ajoute l'article publié en tête du catalogue. */
    public override suspend fun publierArticle(
        article: Article
    ) {
        delay(200)

        verrou.withLock {
            articles.add(0, article)
        }
    }

    /** Retourne l'utilisateur connecté (GET /utilisateurs/{utilisateurId}). */
    public override suspend fun obtenirUtilisateurConnecté(): Utilisateur {
        delay(200)
        return verrou.withLock { utilisateurConnecté }
    }

    /** Modifie le mode vacances en mémoire pour l'utilisateur connecté. */
    public override suspend fun modifierModeVacances(estActivé: Boolean) {
        delay(200)
        verrou.withLock {
            utilisateurConnecté = utilisateurConnecté.copy(modeVacances = estActivé)
        }
    }

    /** Ne télécharge rien : la source bidon n'a pas de photo à fournir. */
    public override suspend fun obtenirPhoto(url: String): ByteArray? = null

    /** Retourne le portefeuille de l'utilisateur connecté (GET /utilisateurs/{utilisateurId}/portefeuille). */
    public override suspend fun obtenirPortefeuille(): Portefeuille {
        delay(200)
        return verrou.withLock { portefeuille }
    }
    /** Retourne une copie des ventes et achats de démonstration après un délai simulé. */
    public override suspend fun listerCommandes(): List<EntitéCommande> {
        delay(200)
        return verrou.withLock { commandes.toList() }
    }

    /** Retourne les mouvements du portefeuille de démonstration. */
    public override suspend fun listerMouvements(): List<Mouvement> {
        delay(200)
        return verrou.withLock { mouvements.toList() }
    }

    /** Retire le montant du transfert du solde et l'ajoute en tête des mouvements. */
    public override suspend fun enregistrerTransfert(mouvement: Mouvement) {
        delay(200)
        verrou.withLock {
            portefeuille = portefeuille.copy(solde = portefeuille.solde - mouvement.montant)
            mouvements.add(0, mouvement)
        }
    }

    /** Retourne les articles publiés par l'utilisateur, puis ses ventes finalisées. */
    public override suspend fun listerAnnonces(): List<Annonce> {
        delay(200)

        return verrou.withLock {
            val annoncesActives = articles
                .filter { it.vendeur == nomVendeur }
                .map { article -> créerAnnonce(article, false) }

            annoncesActives + créerAnnoncesVendues(commandes)
        }
    }
}