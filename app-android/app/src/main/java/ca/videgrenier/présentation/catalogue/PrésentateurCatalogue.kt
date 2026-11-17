package ca.videgrenier.présentation.catalogue

import ca.videgrenier.présentation.modèle.ModèleFavoris
import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch


class PrésentateurCatalogue(
    private var vue: ContratCatalogue.Vue?,
    private val sourceDonnees: SourceDonnées,
    private val modèleFavoris: ModèleFavoris,
    private val messageTriPrix: String,
    private val messageOrdreInitial: String,
    private val messageAjoutPanier: String
) : ContratCatalogue.Presentateur {

    private val portee =
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var triParPrixActif = false

    /** Charge les articles et les favoris, puis actualise la vue. */
    override fun chargerArticles() {
        portee.launch {
            val articles = sourceDonnees.listerArticles(triParPrixActif)
            val identifiantsFavoris = modèleFavoris.listerFavoris()
                .map { article -> article.identifiant }
                .toSet()
            vue?.afficherArticles(articles, identifiantsFavoris)
        }
    }
    /** Active ou désactive le tri par prix et indique le tri choisi. */
    override fun basculerTriParPrix() {
        triParPrixActif = !triParPrixActif
        chargerArticles()
        val message = if (triParPrixActif)  {
            messageTriPrix
        } else {
                messageOrdreInitial
            }
            vue?.afficherMessage(message)
        }
    /** Ouvre le détail de l'article sélectionné. */
    override fun choisirArticle(identifiant: Long) {
        vue?.ouvrirDetailArticle(identifiant)
    }
    /** Ajoute ou retire un favori, puis actualise le catalogue. */
    override fun basculerFavori(identifiant: Long) {
        portee.launch {
            modèleFavoris.basculerFavori(identifiant)
            chargerArticles()
        }
    }
    /** Ajoute l'article au panier et confirme son ajout. */
    override fun ajouterAuPanier(identifiant: Long) {
        portee.launch {
            sourceDonnees.ajouterAuPanier(identifiant)
            vue?.afficherMessage(messageAjoutPanier)
        }
    }
    /** Annule les tâches et libère la référence à la vue. */
    override fun detacherVue() {
        portee.cancel()
        vue = null
    }
}