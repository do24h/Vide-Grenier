package ca.videgrenier.présentation.catalogue

import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.présentation.modèle.CritèreClassement
import ca.videgrenier.présentation.modèle.FiltreCatalogue
import ca.videgrenier.présentation.modèle.ModèleCatalogue
import ca.videgrenier.présentation.modèle.ModèleDétail
import ca.videgrenier.présentation.modèle.ModèleFavoris
import ca.videgrenier.présentation.modèle.ModèlePanier
import ca.videgrenier.présentation.modèle.OrdrePrix
import ca.videgrenier.présentation.modèle.ValeurFiltre
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.présentation.LibellésErreur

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

    private val filtresActifs = mutableListOf<FiltreCatalogue>()

    private var valeursFiltreAffichées: List<ValeurFiltre> = emptyList()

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

    /** Oublie le classement, le tri des prix et les filtres, puis recharge les articles. */
    public override fun traiterRéinitialisation() {
        critèreActif = null
        ordrePrixActif = null
        filtresActifs.clear()
        chargerArticles()
    }

    /** Charge en arrière-plan les valeurs du critère, les retient, puis les envoie à la vue. */
    public override fun traiterDemandeValeursFiltre(
        critère: CritèreClassement
    ) {
        portée.launch {
            try {
                val valeurs = withContext(répartiteurArrièrePlan) {
                    modèleCatalogue.listerValeursFiltre(critère)
                }

                valeursFiltreAffichées = valeurs
                vue?.afficherValeursFiltre(valeurs)
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(
                    LibellésErreur.messageDe(erreur)
                )
            }
        }
    }

    /** Remplace le filtre du même critère par la valeur choisie, puis recharge les articles. */
    public override fun traiterSélectionValeurFiltre(position: Int) {
        val valeur = valeursFiltreAffichées.getOrNull(position) ?: return
        filtresActifs.removeAll { filtre -> filtre.critère == valeur.filtre.critère }
        filtresActifs.add(valeur.filtre)
        chargerArticles()
    }

    /** Retire le filtre affiché à cette position, puis recharge les articles. */
    public override fun traiterRetraitFiltre(position: Int) {
        if (position !in filtresActifs.indices) {
            return
        }
        filtresActifs.removeAt(position)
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

    /** Demande à la vue d'ouvrir l'écran de recherche. */
    public override fun traiterSélectionRecherche() {
        vue?.ouvrirRecherche()
    }

    /** Ajoute ou retire le favori de l'article à cette position, puis actualise le catalogue. */
    public override fun traiterFavori(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return

        portée.launch {
            try {
                withContext(répartiteurArrièrePlan) {
                    modèleFavoris.basculerFavori(article)
                }

                chargerArticles()
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(
                    LibellésErreur.messageDe(erreur)
                )
            }
        }
    }

    /** Ajoute l'article à cette position au panier, puis actualise le catalogue. */
    public override fun traiterAjoutPanier(position: Int) {
        val article = articlesAffichés.getOrNull(position)?.article ?: return

        portée.launch {
            try {
                withContext(répartiteurArrièrePlan) {
                    modèlePanier.ajouterAuPanier(article)
                }

                chargerArticles()
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(
                    LibellésErreur.messageDe(erreur)
                )
            }
        }
    }

    /**
     * Charge en arrière-plan les articles qui respectent les filtres, selon le classement choisi,
     * puis affiche les articles, les capsules des filtres et, s'il le faut, le message « aucun article ».
     */
    public fun chargerArticles() {
        val filtres = filtresActifs.toList()

        portée.launch {
            try {
                val articles = withContext(répartiteurArrièrePlan) {
                    modèleCatalogue.listerArticles(
                        critère = critèreActif,
                        ordrePrix = ordrePrixActif,
                        filtres = filtres
                    )
                }

                articlesAffichés = articles
                vue?.afficherArticles(articles)
                vue?.afficherFiltresActifs(filtres)
                vue?.afficherAucunArticle(
                    articles.isEmpty() && filtres.isNotEmpty()
                )
                vue?.afficherClassementActif(
                    critèreActif != null ||
                            ordrePrixActif != null ||
                            filtres.isNotEmpty()
                )
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(
                    LibellésErreur.messageDe(erreur)
                )
            }
        }
    }

    /** Annule les tâches en cours et libère la référence à la vue. */
    public override fun détacherVue() {
        portée.cancel()
        vue = null
    }
}