package ca.videgrenier.présentation.catalogue

import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.présentation.modèle.CritèreClassement
import ca.videgrenier.présentation.modèle.ModèleCatalogue
import ca.videgrenier.présentation.modèle.ModèleDétail
import ca.videgrenier.présentation.modèle.ModèleFavoris
import ca.videgrenier.présentation.modèle.ModèlePanier
import ca.videgrenier.présentation.modèle.OrdrePrix
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PrésentateurCatalogue(
    private var vue: ContratCatalogue.Vue?,
    private val modèleCatalogue: ModèleCatalogue,
    private val modèleFavoris: ModèleFavoris,
    private val modèlePanier: ModèlePanier,
    private val modèleDétail: ModèleDétail,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratCatalogue.Présentateur {

    private val portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    private var critèreActif: CritèreClassement? = null

    private var ordrePrixActif: OrdrePrix? = null

    private var articlesAffichés: List<ArticleCatalogue> = emptyList()

    /** Charge les articles au démarrage de l'écran. */
    public override fun traiterDémarrage() {
        chargerArticles()
    }

    /** Retient le critère de classement choisi, puis recharge les articles. */
    public override fun traiterClassement(critère: CritèreClassement) {
        critèreActif = critère
        chargerArticles()
    }

    /** Retient l'ordre des prix choisi, puis recharge les articles. */
    public override fun traiterTri(ordre: OrdrePrix) {
        ordrePrixActif = ordre
        chargerArticles()
    }

    /** Oublie le classement et le tri des prix, puis recharge les articles. */
    public override fun traiterRéinitialisation() {
        critèreActif = null
        ordrePrixActif = null
        chargerArticles()
    }

    /** Retient l'article affiché à cette position, puis demande à la vue d'ouvrir son détail. */
    public override fun traiterSélectionArticle(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return
        modèleDétail.sélectionnerArticle(article)
        vue?.ouvrirDétailArticle()
    }

    /** Demande à la vue d'ouvrir l'écran Profil. */
    public override fun traiterSélectionProfil() {
        vue?.ouvrirProfil()
    }

    /** Ajoute ou retire le favori de l'article à cette position, puis actualise le catalogue. */
    public override fun traiterFavori(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return
        portée.launch {
            withContext(répartiteurArrièrePlan) {
                modèleFavoris.basculerFavori(article)
            }
            chargerArticles()
        }
    }

    /** Ajoute l'article à cette position au panier, puis actualise le catalogue. */
    public override fun traiterAjoutPanier(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return
        portée.launch {
            withContext(répartiteurArrièrePlan) {
                modèlePanier.ajouterAuPanier(article)
            }
            chargerArticles()
        }
    }

    /** Charge les articles en arrière-plan selon le classement choisi, puis les affiche. */
    public fun chargerArticles() {
        portée.launch {
            val articles = withContext(répartiteurArrièrePlan) {
                modèleCatalogue.listerArticles(
                    critère = critèreActif,
                    ordrePrix = ordrePrixActif
                )
            }
            articlesAffichés = articles
            vue?.afficherArticles(articles)
            vue?.afficherClassementActif(critèreActif != null || ordrePrixActif != null)
        }
    }

    /** Annule les tâches en cours et libère la référence à la vue. */
    public override fun détacherVue() {
        portée.cancel()
        vue = null
    }
}