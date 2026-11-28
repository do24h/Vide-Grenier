package ca.videgrenier.présentation.panier

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.présentation.modèle.ModèleDétail
import ca.videgrenier.présentation.modèle.ModèlePanier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PrésentateurPanier(
    private var vue: ContratPanier.Vue?,
    private val modèlePanier: ModèlePanier,
    private val modèleDétail: ModèleDétail,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratPanier.Présentateur {

    private var portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
    private var articlesAffichés: List<Article> = emptyList()

    /** Associe la vue et renouvelle la portée de ses tâches. */
    override fun attacherVue(vue: ContratPanier.Vue) {
        portée.cancel()
        portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
        articlesAffichés = emptyList()
        this.vue = vue
    }

    /** Charge le panier et son total lorsque l'écran devient actif. */
    override fun traiterDémarrage() {
        portée.launch {
            actualiserPanier()
        }
    }

    /** Charge les données en arrière-plan, puis actualise la vue sur le répartiteur principal. */
    suspend fun actualiserPanier() {
        try {
            val (articles, total) = withContext(répartiteurArrièrePlan) {
                modèlePanier.listerPanier() to modèlePanier.calculerTotal()
            }
            val cartes = articles.map { article ->
                ArticlePanierAffichage(
                    titre = article.titre,
                    taille = article.taille,
                    prix = article.prix,
                    prixLivraison = article.prixLivraison,
                    photoUri = article.photoUri
                )
            }
            articlesAffichés = articles.toList()
            vue?.afficherArticles(cartes)
            if (articles.isNotEmpty()) {
                vue?.afficherTotal(total)
            }
            vue?.afficherÉtatVide(articles.isEmpty())
        } catch (annulation: CancellationException) {
            throw annulation
        } catch (erreur: Exception) {
            vue?.afficherErreurPanier()
        }
    }

    /** Retire l'article choisi en arrière-plan, puis recharge les articles et le total. */
    override fun traiterRetrait(position: Int) {
        val article = articlesAffichés.getOrNull(position) ?: return
        portée.launch {
            try {
                withContext(répartiteurArrièrePlan) {
                    modèlePanier.retirerDuPanier(article)
                }
                actualiserPanier()
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                vue?.afficherErreurPanier()
            }
        }
    }

    /** Retient l'article choisi dans le modèle Détail, puis demande son ouverture à la vue. */
    override fun traiterSélection(position: Int) {
        val article = articlesAffichés.getOrNull(position) ?: return
        portée.launch {
            try {
                withContext(répartiteurArrièrePlan) {
                    modèleDétail.sélectionnerArticle(article)
                }
                vue?.ouvrirDétailArticle()
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                vue?.afficherErreurPanier()
            }
        }
    }

    /** Annule les tâches en cours et libère la vue ainsi que les articles affichés. */
    override fun détacherVue() {
        portée.cancel()
        vue = null
        articlesAffichés = emptyList()
    }
}
