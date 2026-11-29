package ca.videgrenier.présentation.portemonnaie

import ca.videgrenier.présentation.modèle.ModèlePortefeuille
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PrésentateurPorteMonnaie(
    private var vue: ContratPorteMonnaie.Vue?,
    private val modèlePortefeuille: ModèlePortefeuille,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratPorteMonnaie.Présentateur {

    private val portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    private var explicationVisible = false

    /** Charge le porte-monnaie en arrière-plan, puis affiche les montants et l'historique, ou l'erreur. */
    public override fun traiterDémarrage() {
        portée.launch {
            try {
                val porteMonnaie = withContext(répartiteurArrièrePlan) {
                    modèlePortefeuille.obtenirPorteMonnaie()
                }
                val mouvements = porteMonnaie.mouvements.map { mouvement ->
                    MouvementAffichage(
                        titre = mouvement.titre,
                        date = mouvement.date,
                        montantSigné = modèlePortefeuille.montantSigné(mouvement)
                    )
                }
                vue?.afficherMontants(porteMonnaie.solde, porteMonnaie.montantEnAttente)
                vue?.afficherMouvements(mouvements)
                vue?.afficherAucunMouvement(mouvements.isEmpty())
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                vue?.afficherErreurChargement()
            }
        }
    }

    /** Affiche l'explication du montant en attente, ou la cache si elle est déjà affichée. */
    public override fun traiterSélectionInformationEnAttente() {
        explicationVisible = !explicationVisible
        vue?.afficherExplicationEnAttente(explicationVisible)
    }

    /** Demande à la vue d'ouvrir le catalogue. */
    public override fun traiterAchat() {
        vue?.ouvrirCatalogue()
    }

    /** Demande à la vue de fermer l'écran. */
    public override fun traiterRetour() {
        vue?.fermerÉcran()
    }

    /** Annule les tâches en cours et libère la référence à la vue. */
    public override fun détacherVue() {
        portée.cancel()
        vue = null
    }
}