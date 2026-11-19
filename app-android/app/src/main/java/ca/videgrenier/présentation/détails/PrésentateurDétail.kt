package ca.videgrenier.présentation.détails

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.présentation.modèle.ModèleArticleDétail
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
    private val messageAjoutPanier: String,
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
     * Charge l'article en arrière-plan, puis demande à la vue de l'afficher.
     */
    public fun afficherArticleCourant() {
        portée.launch {
            afficherArticleCourantEnCours()
        }
    }

    /**
     * Charge et affiche l'article dans la coroutine en cours.
     */
    public suspend fun afficherArticleCourantEnCours() {
        when (
            val resultat = withContext(répartiteurArrièrePlan) {
                modeleDetail.obtenirArticle(identifiantArticle)
            }
        ) {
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
     * Transforme un article en textes prêts à afficher.
     */
    public suspend fun construireDetail(
        article: Article
    ): ModèleArticleDétail {
        val estFavori = withContext(répartiteurArrièrePlan) {
            modèleFavoris.estFavori(article.identifiant)
        }

        return ModèleArticleDétail(
            titre = article.titre,
            prix = formaterPrix(article.prix),
            attributs = String.format(
                Locale.CANADA_FRENCH,
                formatAttributs,
                article.taille,
                article.etat,
                article.genre,
                article.marque
            ),
            description = article.description,
            dimensions = String.format(
                Locale.CANADA_FRENCH,
                formatDimensions,
                article.largeurCm,
                article.longueurCm
            ),
            livraison = String.format(
                Locale.CANADA_FRENCH,
                formatLivraison,
                article.quartier,
                formaterPrix(article.prixLivraison)
            ),
            vendeur = String.format(
                Locale.CANADA_FRENCH,
                formatVendeur,
                article.vendeur
            ),
            libelleFavori = if (estFavori) {
                texteRetirerFavori
            } else {
                texteAjouterFavori
            },
            photoUri = article.photoUri
        )
    }

    /**
     * Formate un montant en dollars canadiens, par exemple « 12,00 $ ».
     */
    public fun formaterPrix(montant: Double): String =
        String.format(Locale.CANADA_FRENCH, formatPrix, montant)

    /**
     * Ajoute l'article courant au panier en arrière-plan et confirme son ajout.
     */
    public override fun acheter() {
        portée.launch {
            withContext(répartiteurArrièrePlan) {
                modèlePanier.ajouterAuPanier(identifiantArticle)
            }
            vue?.afficherMessage(messageAjoutPanier)
        }
    }

    /**
     * Modifie le favori en arrière-plan, puis recharge le détail.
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
     * Charge l'article en arrière-plan et demande à la vue d'ouvrir le courriel du vendeur.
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