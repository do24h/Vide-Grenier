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

    /** Charge les articles au démarrage de l'écran. */
    public override fun traiterDémarrage() {
        chargerArticles()
    }

    /** Retient le mot-clé saisi, puis recharge les articles. */
    public override fun traiterModificationMotClé(motClé: String) {
        motCléActif = motClé
        chargerArticles()
    }

    /** Retient le filtre sélectionné, puis recharge les articles. */
    public override fun traiterSélectionFiltre(filtre: FiltreCatalogue?) {
        filtreActif = filtre
        chargerArticles()
    }

    /** Sélectionne un article et demande l'ouverture de sa fiche détaillée. */
    public override fun traiterSélectionArticle(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return

        modèleDétail.sélectionnerArticle(article)
        vue?.ouvrirDétailArticle()
    }

    /** Ajoute ou retire un article des favoris, puis recharge les résultats. */
    public override fun traiterFavori(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return

        portée.launch {
            withContext(répartiteurArrièrePlan) {
                modèleFavoris.basculerFavori(article)
            }

            chargerArticles()
        }
    }

    /** Ajoute un article au panier, puis recharge les résultats. */
    public override fun traiterAjoutPanier(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return

        portée.launch {
            withContext(répartiteurArrièrePlan) {
                modèlePanier.ajouterAuPanier(article)
            }

            chargerArticles()
        }
    }

    /** Annule la recherche en cours et demande le retour au catalogue. */
    public override fun traiterRetour() {
        tâcheRecherche?.cancel()
        vue?.revenirAuCatalogue()
    }

    /**
     * Annule la recherche précédente, charge les articles en arrière-plan,
     * puis affiche les résultats, leur nombre et le filtre sélectionné.
     */
    public fun chargerArticles() {
        tâcheRecherche?.cancel()

        val motClé = motCléActif
        val filtre = filtreActif

        tâcheRecherche = portée.launch {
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

    /** Annule les tâches en cours et libère la référence à la vue. */
    public override fun détacherVue() {
        portée.cancel()
        vue = null
    }
}