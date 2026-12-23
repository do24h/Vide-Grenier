package ca.videgrenier.présentation.profil

import ca.videgrenier.R
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.présentation.LibellésErreur
import ca.videgrenier.présentation.modèle.ModèleProfil
import ca.videgrenier.présentation.modèle.ProfilUtilisateur
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Présentateur de l'écran Profil : charge le profil et sa photo en arrière-plan, puis les remet à la vue.
 */
class PrésentateurProfil(
    private var vue: ContratProfil.Vue?,
    private val modèleProfil: ModèleProfil,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratProfil.Présentateur {

    private val portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    /** Charge le profil en arrière-plan et l'affiche, puis charge sa photo ; affiche l'erreur si le profil échoue. */
    public override fun traiterDémarrage() {
        portée.launch {
            try {
                val profil = withContext(répartiteurArrièrePlan) {
                    modèleProfil.obtenirProfil()
                }
                vue?.afficherProfil(profil)
                chargerPhoto(profil)
            } catch (exception: CancellationException) {
                throw exception
            } catch (erreur: ErreurDonnées) {
                vue?.afficherMessageErreur(LibellésErreur.messageDe(erreur))
            } catch (exception: Exception) {
                vue?.afficherMessageErreur(R.string.erreur_imprevue)
            }
        }
    }

    /**
     * Télécharge la photo en arrière-plan et la remet à la vue sous forme d'octets.
     * Sans photo, ou si le téléchargement échoue, la vue affiche l'initiale, sans message d'erreur.
     */
    public suspend fun chargerPhoto(profil: ProfilUtilisateur) {
        val octets = try {
            withContext(répartiteurArrièrePlan) {
                modèleProfil.obtenirPhoto(profil)
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            null
        }

        if (octets == null) {
            vue?.afficherInitiale()
        } else {
            vue?.afficherPhoto(octets)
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