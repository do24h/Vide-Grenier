package ca.videgrenier.présentation.détails

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.ModèleArticleDétail
import ca.videgrenier.présentation.modèle.ModèleDetail
import ca.videgrenier.présentation.modèle.ModèleFavoris
import ca.videgrenier.présentation.modèle.ModèlePanier
import ca.videgrenier.présentation.modèle.ResultatArticle
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Présentateur de l'écran de détail : fait le lien entre la vue et les modèles.
 */
class PrésentateurDétail(
    private var vue: ContratDétail.Vue?,
    private val modeleDetail: ModèleDetail,
    private val modèleFavoris: ModèleFavoris,
    private val modèlePanier: ModèlePanier,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher,
    private val messageArticleIntrouvable: String,
    private val formatAttributs: String,
    private val formatDimensions: String,
    private val formatLivraison: String,
    private val formatVendeur: String,
    private val texteRetirerFavori: String,
    private val texteAjouterFavori: String,
    private val formatPrix: String
) : ContratDétail.Presentateur {

    private var portée =
        CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    private var identifiantArticle = 0L

    /**
     * Associe la vue au présentateur et renouvelle sa portée de tâches.
     */
    public override fun attacherVue(vue: ContratDétail.Vue) {
        portée.cancel()
        portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
        this.vue = vue
    }

    /**
     * Récupère l'identifiant demandé et charge l'article.
     */
    public override fun demarrer() {
        val vueActuelle = vue ?: return
        identifiantArticle = vueActuelle.obtenirIdentifiantArticleDemande()
        afficherArticleCourant()
    }

    /**
     * Lance le chargement et l'affichage de l'article courant.
     */
    public fun afficherArticleCourant() {
        portée.launch {
            afficherArticleCourantEnCours()
        }
    }

    /**
     * Charge l'article en arrière-plan, puis demande à la vue de l'afficher.
     */
    public suspend fun afficherArticleCourantEnCours() {
        val resultat = withContext(répartiteurArrièrePlan) {
            modeleDetail.obtenirArticle(identifiantArticle)
        }

        when (resultat) {
            is ResultatArticle.Trouve -> {
                val détail = construireDetail(resultat.article)
                vue?.afficherArticle(détail)
            }

            ResultatArticle.Introuvable -> {
                vue?.afficherMessage(messageArticleIntrouvable)
                vue?.fermerEcran()
            }
        }
    }

    /**
     * Transforme un article en informations prêtes à afficher.
     */
    public suspend fun construireDetail(
        article: Article
    ): ModèleArticleDétail {
        val estFavori = withContext(répartiteurArrièrePlan) {
            modèleFavoris.estFavori(article.identifiant)
        }

        val estDansPanier = withContext(répartiteurArrièrePlan) {
            modèlePanier.listerPanier().any {
                it.identifiant == article.identifiant
            }
        }

        return ModèleArticleDétail(
            titre = article.titre,
            prix = formaterPrix(article.prix),
            attributs = String.format(
                Locale.getDefault(),
                formatAttributs,
                article.taille,
                article.etat,
                article.genre,
                article.marque
            ),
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
            libelleFavori = if (estFavori) {
                texteRetirerFavori
            } else {
                texteAjouterFavori
            },
            photoUri = article.photoUri,
            estDansPanier = estDansPanier
        )
    }

    /**
     * Formate un prix selon la langue du téléphone.
     */
    public fun formaterPrix(montant: Double): String =
        String.format(Locale.getDefault(), formatPrix, montant)

    /**
     * Ajoute l'article courant au panier ou l'en retire, puis actualise l'écran.
     */
    public override fun basculerPanier() {
        portée.launch {
            val estDansPanier = withContext(répartiteurArrièrePlan) {
                modèlePanier.listerPanier().any {
                    it.identifiant == identifiantArticle
                }
            }

            withContext(répartiteurArrièrePlan) {
                if (estDansPanier) {
                    modèlePanier.retirerDuPanier(identifiantArticle)
                } else {
                    modèlePanier.ajouterAuPanier(identifiantArticle)
                }
            }

            afficherArticleCourantEnCours()
        }
    }

    /**
     * Ajoute ou retire le favori, puis recharge le détail.
     */
    public override fun basculerFavori() {
        portée.launch {
            withContext(répartiteurArrièrePlan) {
                modèleFavoris.basculerFavori(identifiantArticle)
            }

            afficherArticleCourantEnCours()
        }
    }

    /**
     * Charge l'article en arrière-plan et demande à la vue d'ouvrir son courriel.
     */
    public override fun contacterVendeur() {
        portée.launch {
            val resultat = withContext(répartiteurArrièrePlan) {
                modeleDetail.obtenirArticle(identifiantArticle)
            }

            if (resultat is ResultatArticle.Trouve) {
                vue?.ouvrirCourrielVendeur(
                    resultat.article.courrielVendeur,
                    resultat.article.titre
                )
            }
        }
    }

    /**
     * Annule les tâches en cours et libère la référence à la vue.
     */
    public override fun detacherVue() {
        portée.cancel()
        vue = null
    }
}