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

    /**
     * Bascule le favori de l'article sélectionné et actualise les résultats.
     */
    public override fun traiterFavori(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return

        portée.launch {
            try {
                withContext(répartiteurArrièrePlan) {
                    modèleFavoris.basculerFavori(article)
                }

                if (motCléActif.isNotBlank() || filtreActif != null) {
                    chargerArticles()
                }
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(
                    LibellésErreur.messageDe(erreur)
                )
            }
        }
    }

    /**
     * Ajoute l'article sélectionné au panier et actualise les résultats.
     */
    public override fun traiterAjoutPanier(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return

        portée.launch {
            try {
                withContext(répartiteurArrièrePlan) {
                    modèlePanier.ajouterAuPanier(article)
                }

                if (motCléActif.isNotBlank() || filtreActif != null) {
                    chargerArticles()
                }
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(
                    LibellésErreur.messageDe(erreur)
                )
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

    /**
     * Charge les articles correspondant au mot-clé et au filtre actifs.
     */
    public fun chargerArticles() {
        tâcheRecherche?.cancel()

        val motClé = motCléActif.trim()
        val filtre = filtreActif

        if (motClé.isBlank() && filtre == null) {
            viderRésultats()
            return
        }

        tâcheRecherche = portée.launch {
            try {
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
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(
                    LibellésErreur.messageDe(erreur)
                )
            }
        }
    }

    public override fun détacherVue() {
        portée.cancel()
        vue = null
    }
}
