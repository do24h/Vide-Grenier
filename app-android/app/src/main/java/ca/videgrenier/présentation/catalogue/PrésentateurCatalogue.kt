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

class PrésentateurCatalogue(
    private var vue: ContratCatalogue.Vue?,
    private val modèleCatalogue: ModèleCatalogue,
    private val modèleFavoris: ModèleFavoris,
    private val modèlePanier: ModèlePanier,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratCatalogue.Presentateur {

    private val portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    private var triParPrixActif = false

    /** Charge les articles en arrière-plan, puis les affiche sur le fil principal. */
    public override fun chargerArticles() {
        portée.launch {
            val ordrePrix = if (triParPrixActif) OrdrePrix.CROISSANT else null
            val articles = withContext(répartiteurArrièrePlan) {
                modèleCatalogue.listerArticles(ordrePrix = ordrePrix)
            }
            vue?.afficherArticles(articles)
        }
    }

    /** Active ou désactive le tri par prix croissant et l'indique à la vue. */
    public override fun basculerTriParPrix() {
        triParPrixActif = !triParPrixActif
        vue?.afficherTriParPrix(triParPrixActif)
        chargerArticles()
    }

    /** Demande à la vue d'ouvrir le détail de l'article choisi. */
    public override fun choisirArticle(identifiant: Long) {
        vue?.ouvrirDetailArticle(identifiant)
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