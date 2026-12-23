package ca.videgrenier.présentation.commandes

import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.ÉtatCommande
import ca.videgrenier.présentation.modèle.ModèleCommandes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PrésentateurCommandes(
    private var vue: ContratCommandes.Vue?,
    private val modèle: ModèleCommandes,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratCommandes.Présentateur {
    private var portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
    private var tâcheChargement: Job? = null
    private var rôleSélectionné = RôleCommande.VENTE
    private var étatSélectionné: ÉtatCommande? = null

    /** Associe la vue et recrée la portée en conservant la sélection courante. */
    override fun attacherVue(vue: ContratCommandes.Vue) {
        portée.cancel()
        portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
        tâcheChargement = null
        this.vue = vue
    }

    /** Charge la sélection courante, initialisée sur les ventes de tous les états. */
    override fun traiterDémarrage() {
        chargerCommandes()
    }

    /** Change le rôle et recharge les commandes avec le filtre d'état courant. */
    override fun traiterSélectionRôle(rôle: RôleCommande) {
        rôleSélectionné = rôle
        chargerCommandes()
    }

    /** Change le filtre d'état et recharge les commandes du rôle courant. */
    override fun traiterSélectionÉtat(état: ÉtatCommande?) {
        étatSélectionné = état
        chargerCommandes()
    }

    /**
     * Annule le chargement précédent pour conserver le résultat de la dernière sélection.
     * Interroge le modèle en arrière-plan et actualise la vue sur le répartiteur principal.
     */
    fun chargerCommandes() {
        tâcheChargement?.cancel()
        val rôleDemandé = rôleSélectionné
        val étatDemandé = étatSélectionné
        tâcheChargement = portée.launch {
            vue?.afficherSélection(rôleDemandé, étatDemandé)
            try {
                val commandes = withContext(répartiteurArrièrePlan) {
                    modèle.listerCommandes(rôleDemandé, étatDemandé)
                }
                vue?.afficherCommandes(commandes)
                vue?.afficherÉtatVide(commandes.isEmpty())
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                vue?.afficherErreurCommandes()
            }
        }
    }

    /** Annule tous les chargements et libère la référence à la vue. */
    override fun détacherVue() {
        portée.cancel()
        tâcheChargement = null
        vue = null
    }
}
