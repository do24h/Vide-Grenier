package ca.videgrenier.présentation.portemonnaie

import ca.videgrenier.domaine.entité.TypeMouvement
import ca.videgrenier.présentation.modèle.ModèlePortefeuille
import ca.videgrenier.présentation.modèle.RésultatTransfert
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

    private var soldeAffiché = 0.0

    /** Charge le porte-monnaie au démarrage de l'écran. */
    public override fun traiterDémarrage() {
        chargerPorteMonnaie()
    }

    /** Affiche l'explication du montant en attente, ou la cache si elle est déjà affichée. */
    public override fun traiterSélectionInformationEnAttente() {
        explicationVisible = !explicationVisible
        vue?.afficherExplicationEnAttente(explicationVisible)
    }

    /** Demande à la vue de confirmer le transfert du solde affiché, s'il est positif. */
    public override fun traiterTransfert() {
        if (soldeAffiché <= 0.0) {
            return
        }
        vue?.afficherConfirmationTransfert(soldeAffiché)
    }

    /** Fait le transfert en arrière-plan, affiche le résultat, puis recharge le porte-monnaie. */
    public override fun traiterConfirmationTransfert() {
        portée.launch {
            try {
                val résultat = withContext(répartiteurArrièrePlan) {
                    modèlePortefeuille.transférerSolde()
                }
                when (résultat) {
                    RésultatTransfert.EFFECTUÉ -> vue?.afficherTransfertEffectué()
                    RésultatTransfert.SOLDE_VIDE -> vue?.afficherErreurTransfert()
                }
                chargerPorteMonnaie()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                vue?.afficherErreurTransfert()
            }
        }
    }

    /** Ne transfère rien : la vue ferme simplement la confirmation. */
    public override fun traiterAnnulationTransfert() = Unit

    /** Demande à la vue d'ouvrir le catalogue. */
    public override fun traiterAchat() {
        vue?.ouvrirCatalogue()
    }

    /** Demande à la vue de fermer l'écran. */
    public override fun traiterRetour() {
        vue?.fermerÉcran()
    }

    /**
     * Charge le porte-monnaie en arrière-plan, retient le solde, puis affiche les montants,
     * l'historique et si le transfert est possible, ou l'erreur.
     */
    public fun chargerPorteMonnaie() {
        portée.launch {
            try {
                val porteMonnaie = withContext(répartiteurArrièrePlan) {
                    modèlePortefeuille.obtenirPorteMonnaie()
                }
                val mouvements = porteMonnaie.mouvements.map { mouvement ->
                    MouvementAffichage(
                        titre = mouvement.titre,
                        date = mouvement.date,
                        montantSigné = modèlePortefeuille.montantSigné(mouvement),
                        estTransfert = mouvement.type == TypeMouvement.TRANSFERT
                    )
                }
                soldeAffiché = porteMonnaie.solde
                vue?.afficherMontants(porteMonnaie.solde, porteMonnaie.montantEnAttente)
                vue?.afficherMouvements(mouvements)
                vue?.afficherAucunMouvement(mouvements.isEmpty())
                vue?.afficherTransfertPossible(porteMonnaie.solde > 0.0)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                vue?.afficherErreurChargement()
            }
        }
    }

    /** Annule les tâches en cours et libère la référence à la vue. */
    public override fun détacherVue() {
        portée.cancel()
        vue = null
    }
}