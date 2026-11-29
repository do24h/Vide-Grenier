package ca.videgrenier.présentation.annonces

import ca.videgrenier.domaine.entité.Annonce
import ca.videgrenier.présentation.modèle.ModèleAnnonces
import ca.videgrenier.présentation.modèle.ModèleDétail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ca.videgrenier.présentation.modèle.ModèleProfil

/**
 * Présentateur de l'écran Mes annonces : fait le lien entre la vue et les modèles.
 */
class PrésentateurAnnonces(
    private var vue: ContratAnnonces.Vue?,
    private val modèleAnnonces: ModèleAnnonces,
    private val modèleDétail: ModèleDétail,
    private val modèleProfil: ModèleProfil,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratAnnonces.Présentateur {

    private var portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
    private var tâcheChargement: Job? = null
    private var vendues = false
    private var annoncesAffichées: List<Annonce> = emptyList()

    /**
     * Associe la vue et renouvelle la portée des tâches en conservant la sélection courante.
     */
    public override fun attacherVue(vue: ContratAnnonces.Vue) {
        portée.cancel()
        portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
        tâcheChargement = null
        this.vue = vue
    }

    /**
     * Charge la sélection courante, initialisée sur les annonces actives.
     */
    /**
     * Charge le nom de l'utilisateur et les annonces actives.
     */
    public override fun traiterDémarrage() {
        chargerNomUtilisateur()
        chargerAnnonces()
    }

    /**
     * Charge le nom de l'utilisateur en arrière-plan ; l'en-tête reste vide si le profil est indisponible.
     */
    public fun chargerNomUtilisateur() {
        portée.launch {
            try {
                val profil = withContext(répartiteurArrièrePlan) {
                    modèleProfil.obtenirProfil()
                }
                vue?.afficherNomUtilisateur(profil.prénom)
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                vue?.afficherNomUtilisateur("")
            }
        }
    }

    /**
     * Change la capsule sélectionnée et recharge les annonces.
     */
    public override fun traiterSélectionStatut(vendues: Boolean) {
        this.vendues = vendues
        chargerAnnonces()
    }

    /**
     * Annule le chargement précédent, charge les annonces en arrière-plan puis actualise la vue.
     */
    public fun chargerAnnonces() {
        tâcheChargement?.cancel()
        val venduesDemandées = vendues

        tâcheChargement = portée.launch {
            vue?.afficherSélection(venduesDemandées)

            try {
                val annonces = withContext(répartiteurArrièrePlan) {
                    modèleAnnonces.listerAnnonces(venduesDemandées)
                }

                annoncesAffichées = annonces
                vue?.afficherAnnonces(annonces.map { annonce -> construireAffichage(annonce) })
                vue?.afficherNombreAnnonces(annonces.size)
                vue?.afficherÉtatVide(annonces.isEmpty())
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                vue?.afficherErreurAnnonces()
            }
        }
    }

    /**
     * Transforme une annonce en informations prêtes à afficher sur une carte.
     */
    public fun construireAffichage(annonce: Annonce): AnnonceAffichage =
        AnnonceAffichage(
            titre = annonce.article.titre,
            taille = annonce.article.taille.name,
            prix = annonce.article.prix,
            photoUri = annonce.article.photoUri,
            nombreVues = annonce.nombreVues,
            nombreFavoris = annonce.nombreFavoris
        )

    /**
     * Retient l'article de l'annonce affichée à cette position, puis demande l'ouverture du détail.
     */
    public override fun traiterSélectionAnnonce(position: Int) {
        val annonce = annoncesAffichées.getOrNull(position) ?: return
        modèleDétail.sélectionnerArticle(annonce.article)
        vue?.ouvrirDétailArticle()
    }

    /**
     * Annule les tâches en cours et libère la référence à la vue.
     */
    public override fun détacherVue() {
        portée.cancel()
        tâcheChargement = null
        vue = null
    }
}