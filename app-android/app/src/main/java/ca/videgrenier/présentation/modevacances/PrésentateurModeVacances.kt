package ca.videgrenier.présentation.modevacances

import ca.videgrenier.présentation.modèle.ModèleModeVacances
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PrésentateurModeVacances(
    private var vue: ContratModeVacances.Vue?,
    private val modèle: ModèleModeVacances,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratModeVacances.Présentateur {
    private val portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
    private var opérationEnCours = false
    private var étatEnregistré: Boolean? = null

    /** Charge l'état initial sur le répartiteur d'arrière-plan. */
    override fun traiterDémarrage() {
        exécuterOpération(null)
    }

    /** Sauvegarde un choix uniquement après la réussite du chargement initial. */
    override fun traiterModificationÉtat(estActivé: Boolean) {
        if (étatEnregistré == null) return
        exécuterOpération(estActivé)
    }

    /** Sérialise les opérations et affiche seulement l'état confirmé par le modèle. */
    fun exécuterOpération(étatDemandé: Boolean?) {
        if (opérationEnCours) return
        opérationEnCours = true
        portée.launch {
            vue?.afficherChargement(true)
            try {
                val état = withContext(répartiteurArrièrePlan) {
                    if (étatDemandé != null) modèle.modifierÉtat(étatDemandé)
                    modèle.obtenirÉtat()
                }
                étatEnregistré = état
                vue?.afficherÉtat(état)
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                étatEnregistré?.let { vue?.afficherÉtat(it) }
                vue?.afficherErreur()
            } finally {
                opérationEnCours = false
                vue?.afficherChargement(false)
            }
        }
    }

    /** Annule les opérations en cours et empêche les appels à la vue détruite. */
    override fun détacherVue() {
        vue = null
        portée.cancel()
    }
}
