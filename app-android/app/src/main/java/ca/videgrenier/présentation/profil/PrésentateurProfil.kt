package ca.videgrenier.présentation.profil

import ca.videgrenier.présentation.modèle.ModèleProfil
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PrésentateurProfil(
    private var vue: ContratProfil.Vue?,
    private val modèleProfil: ModèleProfil,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratProfil.Presentateur {

    private val portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    /** Charge le profil en arrière-plan, puis l'affiche, ou affiche l'erreur s'il ne peut pas être chargé. */
    public override fun chargerProfil() {
        portée.launch {
            try {
                val profil = withContext(répartiteurArrièrePlan) {
                    modèleProfil.obtenirProfil()
                }
                vue?.afficherProfil(profil)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                vue?.afficherErreurChargement()
            }
        }
    }

    /** Demande à la vue d'ouvrir l'écran Mes annonces. */
    public override fun choisirMesAnnonces() {
        vue?.ouvrirMesAnnonces()
    }

    /** Demande à la vue d'ouvrir l'écran Mon porte-monnaie. */
    public override fun choisirPorteMonnaie() {
        vue?.ouvrirPorteMonnaie()
    }

    /** Demande à la vue d'ouvrir l'écran Mes ventes et achats. */
    public override fun choisirVentesAchats() {
        vue?.ouvrirVentesAchats()
    }

    /** Demande à la vue d'ouvrir l'écran Mode vacances. */
    public override fun choisirModeVacances() {
        vue?.ouvrirModeVacances()
    }

    /** Demande à la vue d'ouvrir les paramètres. */
    public override fun choisirParametres() {
        vue?.ouvrirParametres()
    }

    /** Annule les tâches en cours et libère la référence à la vue. */
    public override fun detacherVue() {
        portée.cancel()
        vue = null
    }
}