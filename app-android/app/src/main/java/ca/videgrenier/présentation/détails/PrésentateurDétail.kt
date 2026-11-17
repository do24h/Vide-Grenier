package ca.videgrenier.présentation.détails

import ca.videgrenier.présentation.modèle.ModèleFavoris
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.présentation.modèle.ModèleArticleDétail
import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Locale


class PrésentateurDétail(
    private val depot: SourceDonnées,
    private val modèleFavoris: ModèleFavoris,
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

    private var portee =
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var vue: ContratDétail.Vue? = null
    private var identifiantArticle = 0L
    /** Associe la vue et renouvelle les tâches du Présentateur. */
    override fun attacherVue(vue: ContratDétail.Vue) {
        portee.cancel()
        portee = CoroutineScope(
            SupervisorJob() + Dispatchers.Main.immediate
        )
        this.vue = vue
    }
    /** Récupère l'identifiant demandé et charge l'article. */
    override fun demarrer() {
        val vueActuelle = vue ?: return
        identifiantArticle = vueActuelle.obtenirIdentifiantArticleDemande()
        afficherArticleCourant()
    }

    /**
     * Charge l'article courant et l'affiche. Si l'article n'existe pas, affiche un message et ferme l'écran.
     */
    fun afficherArticleCourant() {
        portee.launch {
            val article = depot.trouverArticleParIdentifiant(identifiantArticle)
            if (article == null) {
                vue?.afficherMessage(messageArticleIntrouvable)
                vue?.fermerEcran()
                return@launch
            }
            val detail = construireDetail(article)
            vue?.afficherArticle(detail)
        }
    }

    /**
     * Transforme un article en textes prêts à afficher.
     */
    suspend fun construireDetail(article: Article): ModèleArticleDétail =
        ModèleArticleDétail(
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
            libelleFavori = if (modèleFavoris.estFavori(article.identifiant)) {
                texteRetirerFavori
            } else {
                texteAjouterFavori
            },
            photoUri = article.photoUri
        )

    /**
     * Formate un montant en dollars canadiens, par exemple « 12,00 $ ».
     */
    fun formaterPrix(montant: Double): String =
        String.format(Locale.CANADA_FRENCH, formatPrix, montant)

    /** Ajoute l'article courant au panier et confirme son ajout. */
    override fun acheter() {
        portee.launch {
            depot.ajouterAuPanier(identifiantArticle)
            vue?.afficherMessage(messageAjoutPanier)
        }
    }
    /** Ajoute ou retire un favori et actualise le détail. */
    override fun basculerFavori() {
        portee.launch {
            modèleFavoris.basculerFavori(identifiantArticle)
            afficherArticleCourant()
        }
    }
    /**
     * Demande à la vue d'ouvrir le courriel du vendeur. Ne fait rien si l'article n'existe pas.
     */
    override fun contacterVendeur() {
        portee.launch {
            val article = depot.trouverArticleParIdentifiant(identifiantArticle) ?: return@launch
            vue?.ouvrirCourrielVendeur(article.courrielVendeur, article.titre)
        }
    }
    /** Annule les tâches et libère la référence à la vue. */
    override fun detacherVue() {
        portee.cancel()
        vue = null
    }
}