package ca.videgrenier.présentation.catalogue

import ca.videgrenier.présentation.modèle.ModèleCatalogue
import ca.videgrenier.présentation.modèle.ModèleFavoris
import ca.videgrenier.présentation.modèle.ModèlePanier
import ca.videgrenier.présentation.modèle.OrdrePrix
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ca.videgrenier.présentation.modèle.CritereClassement

class PrésentateurCatalogue(
    private var vue: ContratCatalogue.Vue?,
    private val modèleCatalogue: ModèleCatalogue,
    private val modèleFavoris: ModèleFavoris,
    private val modèlePanier: ModèlePanier,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratCatalogue.Presentateur {

    private val portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    private var critereActif: CritereClassement? = null

    private var ordrePrixActif: OrdrePrix? = null

    /** Charge les articles en arrière-plan selon le classement choisi, puis les affiche. */
    public override fun chargerArticles() {
        portée.launch {
            val articles = withContext(répartiteurArrièrePlan) {
                modèleCatalogue.listerArticles(
                    critere = critereActif,
                    ordrePrix = ordrePrixActif
                )
            }
            vue?.afficherArticles(articles)
            vue?.afficherClassementActif(critereActif != null || ordrePrixActif != null)
        }
    }

    /** Retient le critère de classement choisi, puis recharge les articles. */
    public override fun classerPar(critere: CritereClassement) {
        critereActif = critere
        chargerArticles()
    }

    /** Retient l'ordre des prix choisi, puis recharge les articles. */
    public override fun trierPrix(ordre: OrdrePrix) {
        ordrePrixActif = ordre
        chargerArticles()
    }

    /** Oublie le classement et le tri des prix, puis recharge les articles. */
    public override fun reinitialiserClassement() {
        critereActif = null
        ordrePrixActif = null
        chargerArticles()
    }

    /** Demande à la vue d'ouvrir le détail de l'article choisi. */
    public override fun choisirArticle(identifiant: Long) {
        vue?.ouvrirDetailArticle(identifiant)
    }

    /** Demande à la vue d'ouvrir l'écran Profil. */
    public override fun choisirProfil() {
        vue?.ouvrirProfil()
    }

    /** Ajoute ou retire le favori en arrière-plan, puis actualise le catalogue. */
    public override fun basculerFavori(identifiant: Long) {
        portée.launch {
            withContext(répartiteurArrièrePlan) {
                modèleFavoris.basculerFavori(identifiant)
            }
            chargerArticles()
        }
    }

    /** Ajoute l'article au panier en arrière-plan, puis actualise le catalogue. */
    public override fun ajouterAuPanier(identifiant: Long) {
        portée.launch {
            withContext(répartiteurArrièrePlan) {
                modèlePanier.ajouterAuPanier(identifiant)
            }
            chargerArticles()
        }
    }

    /** Annule les tâches en cours et libère la référence à la vue. */
    public override fun detacherVue() {
        portée.cancel()
        vue = null
    }
}