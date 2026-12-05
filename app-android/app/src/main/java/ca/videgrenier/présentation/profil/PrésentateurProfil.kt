package ca.videgrenier.présentation.profil

import ca.videgrenier.R
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.présentation.LibellésErreur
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
) : ContratProfil.Présentateur {

    private val portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    /** Charge le profil en arrière-plan, puis l'affiche, ou affiche l'erreur s'il ne peut pas être chargé. */
    public override fun traiterDémarrage() {
        portée.launch {
            try {
                val profil = withContext(répartiteurArrièrePlan) {
                    modèleProfil.obtenirProfil()
                }
                vue?.afficherProfil(profil)
            } catch (exception: CancellationException) {
                throw exception
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(LibellésErreur.messageDe(erreur))
            } catch (exception: Exception) {
                vue?.afficherMessageErreur(R.string.erreur_imprevue)
            }
        }
    }

    /** Demande à la vue d'ouvrir l'écran Mes annonces. */
    public override fun traiterSélectionMesAnnonces() {
        vue?.ouvrirMesAnnonces()
    }

    /** Demande à la vue d'ouvrir l'écran Mon porte-monnaie. */
    public override fun traiterSélectionPorteMonnaie() {
        vue?.ouvrirPorteMonnaie()
    }

    /** Demande à la vue d'ouvrir l'écran Mes ventes et achats. */
    public override fun traiterSélectionVentesAchats() {
        vue?.ouvrirVentesAchats()
    }

    /** Demande à la vue d'ouvrir l'écran Mode vacances. */
    public override fun traiterSélectionModeVacances() {
        vue?.ouvrirModeVacances()
    }

    /** Demande à la vue de revenir à l'écran précédent. */
    public override fun traiterRetour() {
        vue?.fermerÉcran()
    }

    /** Annule les tâches en cours et libère la référence à la vue. */
    public override fun détacherVue() {
        portée.cancel()
        vue = null
    }

    /** Demande à la vue d'ouvrir la fenêtre de partage. */
    public override fun inviterUnAmi() {
        vue?.ouvrirFenêtrePartage()
    }
}