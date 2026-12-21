package ca.videgrenier.présentation.détails

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.présentation.modèle.ModèleDétail
import ca.videgrenier.présentation.modèle.ModèleDétailAffichage
import ca.videgrenier.présentation.modèle.ModèleFavoris
import ca.videgrenier.présentation.modèle.ModèlePanier
import ca.videgrenier.présentation.modèle.RésultatArticle
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.util.Locale
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.présentation.LibellésErreur

/**
 * Présentateur de l'écran de détail : fait le lien entre la vue et les modèles.
 */
class PrésentateurDétail(
    private var vue: ContratDétail.Vue?,
    private val modèleDétail: ModèleDétail,
    private val modèleFavoris: ModèleFavoris,
    private val modèlePanier: ModèlePanier,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher,
    private val messageArticleIntrouvable: String,
    private val formatDimensions: String,
    private val formatLivraison: String,
    private val formatVendeur: String,
    private val texteRetirerFavori: String,
    private val texteAjouterFavori: String,
    private val formatPrix: String
) : ContratDétail.Présentateur {

    private var portée =
        CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    private var articleCourant: Article? = null

    /**
     * Associe la vue au présentateur et renouvelle sa portée de tâches.
     */
    public override fun attacherVue(vue: ContratDétail.Vue) {
        portée.cancel()
        portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
        this.vue = vue
    }

    /**
     * Charge l'article choisi dans l'écran précédent.
     */
    public override fun traiterDémarrage() {
        if (vue == null) return
        afficherArticleCourant()
    }

    /**
     * Lance le chargement et l'affichage de l'article courant.
     */
    public fun afficherArticleCourant() {
        portée.launch {
            try {
                afficherArticleCourantEnCours()
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(
                    LibellésErreur.messageDe(erreur)
                )
            }
        }
    }

    /**
     * Charge l'article en arrière-plan, puis demande à la vue de l'afficher.
     */
    public suspend fun afficherArticleCourantEnCours() {
        val résultat = withContext(répartiteurArrièrePlan) {
            modèleDétail.obtenirArticle()
        }

        when (résultat) {
            is RésultatArticle.Trouve -> {
                articleCourant = résultat.article
                val détail = construireDétail(résultat.article)
                vue?.afficherArticle(détail)
            }

            RésultatArticle.Introuvable -> {
                vue?.afficherMessage(messageArticleIntrouvable)
                vue?.fermerÉcran()
            }
        }
    }

    /**
     * Transforme un article en informations prêtes à afficher.
     */
    public suspend fun construireDétail(
        article: Article
    ): ModèleDétailAffichage {
        val estFavori = withContext(répartiteurArrièrePlan) {
            modèleFavoris.estFavori(article)
        }

        val estDansPanier = withContext(répartiteurArrièrePlan) {
            article in modèlePanier.listerPanier()
        }

        return ModèleDétailAffichage(
            titre = article.titre,
            prix = formaterPrix(article.prix),
            marque = article.marque,
            état = article.état,
            taille = article.taille,
            catégorie = article.catégorie,
            genre = article.genre,
            description = article.description,
            dimensions = String.format(
                Locale.getDefault(),
                formatDimensions,
                article.largeurCm,
                article.longueurCm
            ),
            livraison = String.format(
                Locale.getDefault(),
                formatLivraison,
                article.quartier,
                formaterPrix(article.prixLivraison)
            ),
            vendeur = String.format(
                Locale.getDefault(),
                formatVendeur,
                article.vendeur
            ),
            estFavori = estFavori,
            libelléFavori = if (estFavori) {
                texteRetirerFavori
            } else {
                texteAjouterFavori
            },
            photoUri = article.photoUri,
            estDansPanier = estDansPanier,
            ancienPrix = if (modèleFavoris.aBaisseDePrix(article)) {
                article.prixPrécédent?.let { ancienMontant -> formaterPrix(ancienMontant) }
            } else {
                null
            },
            photosUri = if (article.photosUri.isNotEmpty()) {
                article.photosUri
            } else {
                listOfNotNull(article.photoUri)
            }
        )
    }

    /**
     * Formate un prix selon la langue du téléphone.
     */
    public fun formaterPrix(montant: Long): String =
        String.format(Locale.getDefault(), formatPrix, BigDecimal.valueOf(montant, 2))

    /**
     * Ajoute l'article courant au panier ou l'en retire, puis actualise l'écran.
     */
    public override fun traiterBasculementPanier() {
        val article = articleCourant ?: return

        portée.launch {
            try {
                val estDansPanier = withContext(répartiteurArrièrePlan) {
                    article in modèlePanier.listerPanier()
                }

                withContext(répartiteurArrièrePlan) {
                    if (estDansPanier) {
                        modèlePanier.retirerDuPanier(article)
                    } else {
                        modèlePanier.ajouterAuPanier(article)
                    }
                }

                afficherArticleCourantEnCours()
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(
                    LibellésErreur.messageDe(erreur)
                )
            }
        }
    }

    /**
     * Ajoute ou retire le favori de l'article courant, puis recharge le détail.
     */
    public override fun traiterBasculementFavori() {
        val article = articleCourant ?: return

        portée.launch {
            try {
                withContext(répartiteurArrièrePlan) {
                    modèleFavoris.basculerFavori(article)
                }

                afficherArticleCourantEnCours()
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(
                    LibellésErreur.messageDe(erreur)
                )
            }
        }
    }

    /**
     * Charge l'article en arrière-plan et demande à la vue d'ouvrir son courriel.
     */
    public override fun traiterContactVendeur() {
        portée.launch {
            try {
                val résultat = withContext(répartiteurArrièrePlan) {
                    modèleDétail.obtenirArticle()
                }

                if (résultat is RésultatArticle.Trouve) {
                    vue?.ouvrirCourrielVendeur(
                        résultat.article.courrielVendeur,
                        résultat.article.titre
                    )
                }
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(
                    LibellésErreur.messageDe(erreur)
                )
            }
        }
    }

    /**
     * Annule les tâches en cours et libère la référence à la vue.
     */
    public override fun détacherVue() {
        portée.cancel()
        vue = null
    }
}