package ca.videgrenier.présentation.détails

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.ModèleArticleDétail
import ca.videgrenier.présentation.modèle.ModèleDetail
import ca.videgrenier.présentation.modèle.ResultatArticle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Présentateur de l'écran de détail : fait le lien entre la vue et le modèle.
 */
class PrésentateurDétail(
    private val modele: ModèleDetail,
    private val titresArticlesFictifs: List<String>,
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
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var vue: ContratDétail.Vue? = null
    private var identifiantArticle = 0L

    /**
     * Associe la vue au présentateur et renouvelle les tâches.
     */
    public override fun attacherVue(vue: ContratDétail.Vue) {
        portée.cancel()
        portée = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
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
     * Charge l'article courant et demande à la vue de l'afficher.
     */
    public fun afficherArticleCourant() {
        portée.launch {
            when (val resultat = modele.obtenirArticle(identifiantArticle)) {
                is ResultatArticle.Trouve -> {
                    vue?.afficherArticle(construireDetail(resultat.article))
                }

                ResultatArticle.Introuvable -> {
                    vue?.afficherMessage(messageArticleIntrouvable)
                    vue?.fermerEcran()
                }
            }
        }
    }

    /**
     * Transforme un article en informations prêtes à afficher.
     */
    public suspend fun construireDetail(
        article: Article
    ): ModèleArticleDétail =
        ModèleArticleDétail(
            titre = obtenirTitreAffiché(article),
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
            libelleFavori = if (modele.estFavori(article.identifiant)) {
                texteRetirerFavori
            } else {
                texteAjouterFavori
            },
            photoUri = article.photoUri
        )

    /**
     * Retourne le titre traduit pour un article fictif ou son titre d'origine.
     */
    public fun obtenirTitreAffiché(article: Article): String {
        val indice = article.identifiant - 1L

        return if (indice >= 0L && indice < titresArticlesFictifs.size) {
            titresArticlesFictifs[indice.toInt()]
        } else {
            article.titre
        }
    }

    /**
     * Formate un prix selon la langue du téléphone.
     */
    public fun formaterPrix(montant: Double): String =
        String.format(Locale.getDefault(), formatPrix, montant)

    /**
     * Ajoute l'article courant au panier et confirme son ajout.
     */
    public override fun acheter() {
        portée.launch {
            modele.ajouterAuPanier(identifiantArticle)
            vue?.afficherMessage(messageAjoutPanier)
        }
    }

    /**
     * Ajoute ou retire un favori, puis actualise le détail.
     */
    public override fun basculerFavori() {
        portée.launch {
            modele.basculerFavori(identifiantArticle)
            afficherArticleCourant()
        }
    }

    /**
     * Demande à la vue d'écrire au vendeur de l'article.
     */
    public override fun contacterVendeur() {
        portée.launch {
            val resultat = modele.obtenirArticle(identifiantArticle)

            if (resultat is ResultatArticle.Trouve) {
                vue?.ouvrirCourrielVendeur(
                    resultat.article.courrielVendeur,
                    obtenirTitreAffiché(resultat.article)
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