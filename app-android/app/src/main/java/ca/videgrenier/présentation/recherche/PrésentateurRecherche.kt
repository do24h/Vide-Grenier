package ca.videgrenier.présentation.recherche

import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.présentation.modèle.FiltreCatalogue
import ca.videgrenier.présentation.modèle.ModèleDétail
import ca.videgrenier.présentation.modèle.ModèleFavoris
import ca.videgrenier.présentation.modèle.ModèlePanier
import ca.videgrenier.présentation.modèle.ModèleRecherche
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.présentation.LibellésErreur

class PrésentateurRecherche(
    private var vue: ContratRecherche.Vue?,
    private val modèleRecherche: ModèleRecherche,
    private val modèleFavoris: ModèleFavoris,
    private val modèlePanier: ModèlePanier,
    private val modèleDétail: ModèleDétail,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratRecherche.Présentateur {

    private val portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    private var motCléActif: String = ""

    private var filtreActif: FiltreCatalogue? = null

    private var tâcheRecherche: Job? = null

    private var articlesAffichés: List<ArticleCatalogue> = emptyList()

    public override fun traiterDémarrage() {
        tâcheRecherche?.cancel()
        articlesAffichés = emptyList()
        motCléActif = ""
        filtreActif = null
    }

    public override fun traiterModificationMotClé(motClé: String) {
        motCléActif = motClé

        if (motCléActif.isBlank() && filtreActif == null) {
            viderRésultats()
        } else {
            chargerArticles()
        }
    }

    public override fun traiterSélectionFiltre(filtre: FiltreCatalogue?) {
        filtreActif = filtre

        if (motCléActif.isBlank() && filtreActif == null) {
            viderRésultats()
        } else {
            chargerArticles()
        }
    }

    public override fun traiterSélectionArticle(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return

        modèleDétail.sélectionnerArticle(article)
        vue?.ouvrirDétailArticle()
    }

    public override fun traiterFavori(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return

        lancer {
            withContext(répartiteurArrièrePlan) {
                modèleFavoris.basculerFavori(article)
            }

            if (motCléActif.isNotBlank() || filtreActif != null) {
                chargerArticles()
            }
        }
    }

    public override fun traiterAjoutPanier(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return

        lancer {
            withContext(répartiteurArrièrePlan) {
                modèlePanier.ajouterAuPanier(article)
            }

            if (motCléActif.isNotBlank() || filtreActif != null) {
                chargerArticles()
            }
        }
    }

    public override fun traiterRetour() {
        tâcheRecherche?.cancel()
        vue?.revenirAuCatalogue()
    }

    public fun viderRésultats() {
        tâcheRecherche?.cancel()
        articlesAffichés = emptyList()

        vue?.afficherArticles(emptyList())
        vue?.afficherNombreRésultats(0)
        vue?.afficherFiltreActif(null)
        vue?.afficherAucunArticle(false)
    }

    public fun chargerArticles() {
        tâcheRecherche?.cancel()

        val motClé = motCléActif.trim()
        val filtre = filtreActif

        if (motClé.isBlank() && filtre == null) {
            viderRésultats()
            return
        }

        tâcheRecherche = lancer {
            val articles = withContext(répartiteurArrièrePlan) {
                modèleRecherche.rechercherArticles(
                    motClé = motClé,
                    filtre = filtre
                )
            }

            articlesAffichés = articles

            vue?.afficherArticles(articles)
            vue?.afficherNombreRésultats(articles.size)
            vue?.afficherFiltreActif(filtre)
            vue?.afficherAucunArticle(articles.isEmpty())
        }
    }

    /**
     * Lance une tâche dans la portée du présentateur. Si une source lève une erreur du domaine,
     * la vue affiche son message au lieu que l'application plante.
     */
    private fun lancer(tâche: suspend CoroutineScope.() -> Unit): Job =
        portée.launch {
            try {
                tâche()
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(LibellésErreur.messageDe(erreur))
            }
        }

    public override fun détacherVue() {
        portée.cancel()
        vue = null
    }
}
