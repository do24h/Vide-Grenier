package ca.videgrenier.présentateur.détails

import ca.videgrenier.modèle.Article
import ca.videgrenier.présentateur.détails.ArticleDetail
import ca.videgrenier.modèle.DepotArticles
import java.util.Locale

/**
 * Présentateur de l'écran de détail d'un article : lit l'article dans le dépôt et pilote la vue,
 * sans aucune dépendance à Android.
 */
class DetailPresenter(
    private val depot: DepotArticles = DepotArticles
) : DetailContract.Presenter {

    private var vue: DetailContract.View? = null
    private var identifiantArticle = 0L

    override fun attacherVue(vue: DetailContract.View) {
        this.vue = vue
    }

    override fun demarrer() {
        val vueActuelle = vue ?: return
        identifiantArticle = vueActuelle.obtenirIdentifiantArticleDemande()
        afficherArticleCourant()
    }

    /**
     * Charge l'article courant et l'affiche. Si l'article n'existe pas, affiche un message et ferme l'écran.
     */
    fun afficherArticleCourant() {
        val article = depot.trouverArticleParIdentifiant(identifiantArticle)
        if (article == null) {
            vue?.afficherMessage("Article introuvable")
            vue?.fermerEcran()
            return
        }
        vue?.afficherArticle(construireDetail(article))
    }

    /**
     * Transforme un article en textes prêts à afficher.
     */
    fun construireDetail(article: Article): ArticleDetail = ArticleDetail(
        titre = article.titre,
        prix = formaterPrix(article.prix),
        attributs = "Taille : ${article.taille}  •  État : ${article.etat}\n" +
                "Genre : ${article.genre}  •  Marque : ${article.marque}",
        description = article.description,
        dimensions = "Largeur : ${article.largeurCm} cm  •  Longueur : ${article.longueurCm} cm",
        livraison = "En personne : ${article.quartier}, Montréal\n" +
                "Livraison : ${formaterPrix(article.prixLivraison)} (simulation)",
        vendeur = "${article.vendeur} · 4,8 / 5 (12 avis)",
        libelleFavori = if (depot.estFavori(article.identifiant)) {
            "♥  Retirer des favoris"
        } else {
            "♡  Ajouter aux favoris"
        }
    )

    /**
     * Formate un montant en dollars canadiens, par exemple « 12,00 $ ».
     */
    fun formaterPrix(montant: Double): String =
        String.format(Locale.CANADA_FRENCH, "%.2f $", montant)

    override fun acheter() {
        depot.ajouterAuPanier(identifiantArticle)
        vue?.afficherMessage("Article ajouté au panier. Achat simulé, aucun paiement.")
    }

    override fun basculerFavori() {
        depot.basculerFavori(identifiantArticle)
        afficherArticleCourant()
    }

    override fun contacterVendeur() {
        val nomVendeur = depot.trouverArticleParIdentifiant(identifiantArticle)?.vendeur ?: "le vendeur"
        vue?.afficherMessage("Messagerie simulée : contactez $nomVendeur lors d'un prochain sprint.")
    }

    override fun ouvrirArticleSimilaire() {
        val articleSimilaire = depot.trouverArticleSimilaire(identifiantArticle) ?: return
        vue?.ouvrirArticle(articleSimilaire.identifiant)
    }

    override fun detacherVue() {
        vue = null
    }
}