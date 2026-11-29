package ca.videgrenier.présentation.portemonnaie

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.TypeMouvement
import ca.videgrenier.présentation.modèle.ModèlePortefeuille
import ca.videgrenier.présentation.modèle.PorteMonnaie
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.coroutines.ContinuationInterceptor

@OptIn(ExperimentalCoroutinesApi::class)
class TestPrésentateurPorteMonnaie {

    /** Crée le porte-monnaie de démonstration : une vente récente et un achat plus ancien. */
    fun créerPorteMonnaie(mouvements: List<Mouvement> = créerMouvements()): PorteMonnaie =
        PorteMonnaie(
            solde = 48.0,
            montantEnAttente = 19.0,
            mouvements = mouvements
        )

    /** Crée les mouvements de démonstration, déjà du plus récent au plus ancien. */
    fun créerMouvements(): List<Mouvement> = listOf(
        Mouvement(titre = "Chemise en lin", montant = 19.0, date = "2026-11-21", type = TypeMouvement.VENTE),
        Mouvement(titre = "Jean droit", montant = 25.0, date = "2026-11-12", type = TypeMouvement.ACHAT)
    )

    /** Vérifie que la vue reçoit les montants et l'historique avec une vente positive et un achat négatif. */
    @Test
    fun `étant donné un porte-monnaie lorsque l'écran se charge alors la vue affiche les montants et l'historique`() = runTest {
        val environnement = EnvironnementPorteMonnaie(this, FauxModèlePortefeuille(créerPorteMonnaie()))

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(48.0 to 19.0), environnement.vue.montantsAffichés)
        assertEquals(
            listOf(
                listOf(
                    MouvementAffichage(titre = "Chemise en lin", date = "2026-11-21", montantSigné = 19.0),
                    MouvementAffichage(titre = "Jean droit", date = "2026-11-12", montantSigné = -25.0)
                )
            ),
            environnement.vue.mouvementsAffichés
        )
        assertEquals(listOf(false), environnement.vue.étatsAucunMouvement)
        assertEquals(0, environnement.vue.nombreErreurs)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le modèle est appelé sur le répartiteur d'arrière-plan. */
    @Test
    fun `étant donné un chargement lorsque l'écran se charge alors le modèle tourne en arrière-plan`() = runTest {
        val environnement = EnvironnementPorteMonnaie(this, FauxModèlePortefeuille(créerPorteMonnaie()))

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(
            listOf<ContinuationInterceptor?>(environnement.répartiteurArrièrePlan),
            environnement.modèle.répartiteursUtilisés
        )
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le message s'affiche quand l'historique est vide. */
    @Test
    fun `étant donné aucun mouvement lorsque l'écran se charge alors la vue affiche le message aucun mouvement`() = runTest {
        val environnement = EnvironnementPorteMonnaie(
            this,
            FauxModèlePortefeuille(créerPorteMonnaie(mouvements = emptyList()))
        )

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(true), environnement.vue.étatsAucunMouvement)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie qu'une erreur du modèle affiche l'erreur sans afficher de montant. */
    @Test
    fun `étant donné une erreur du modèle lorsque l'écran se charge alors la vue affiche l'erreur`() = runTest {
        val environnement = EnvironnementPorteMonnaie(
            this,
            FauxModèlePortefeuille(créerPorteMonnaie(), enÉchec = true)
        )

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(1, environnement.vue.nombreErreurs)
        assertTrue(environnement.vue.montantsAffichés.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que l'icône d'information affiche puis cache l'explication. */
    @Test
    fun `étant donné l'icône d'information lorsque l'on la touche deux fois alors l'explication s'affiche puis se cache`() = runTest {
        val environnement = EnvironnementPorteMonnaie(this, FauxModèlePortefeuille(créerPorteMonnaie()))

        environnement.présentateur.traiterSélectionInformationEnAttente()
        environnement.présentateur.traiterSélectionInformationEnAttente()

        assertEquals(listOf(true, false), environnement.vue.étatsExplication)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le bouton Acheter ouvre le catalogue. */
    @Test
    fun `étant donné le porte-monnaie lorsque l'on touche Acheter alors la vue ouvre le catalogue`() = runTest {
        val environnement = EnvironnementPorteMonnaie(this, FauxModèlePortefeuille(créerPorteMonnaie()))

        environnement.présentateur.traiterAchat()

        assertEquals(1, environnement.vue.nombreOuverturesCatalogue)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la flèche de retour ferme l'écran. */
    @Test
    fun `étant donné le porte-monnaie lorsque l'on touche la flèche de retour alors la vue ferme l'écran`() = runTest {
        val environnement = EnvironnementPorteMonnaie(this, FauxModèlePortefeuille(créerPorteMonnaie()))

        environnement.présentateur.traiterRetour()

        assertEquals(1, environnement.vue.nombreFermetures)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie qu'aucune tâche n'appelle la vue après son détachement. */
    @Test
    fun `étant donné un chargement en cours lorsque la vue est détachée alors la vue ne reçoit rien`() = runTest {
        val environnement = EnvironnementPorteMonnaie(this, FauxModèlePortefeuille(créerPorteMonnaie()))

        environnement.présentateur.traiterDémarrage()
        environnement.présentateur.détacherVue()
        advanceUntilIdle()

        assertTrue(environnement.vue.montantsAffichés.isEmpty())
        assertTrue(environnement.vue.mouvementsAffichés.isEmpty())
        assertEquals(0, environnement.vue.nombreErreurs)
    }
}

/**
 * Réunit le Présentateur, ses faux objets et deux répartiteurs de test qui partagent la même horloge.
 */
class EnvironnementPorteMonnaie(portéeTest: TestScope, val modèle: FauxModèlePortefeuille) {
    val répartiteurPrincipal = StandardTestDispatcher(portéeTest.testScheduler)
    val répartiteurArrièrePlan = StandardTestDispatcher(portéeTest.testScheduler)
    val vue = FausseVuePorteMonnaie()
    val présentateur = PrésentateurPorteMonnaie(
        vue = vue,
        modèlePortefeuille = modèle,
        répartiteurPrincipal = répartiteurPrincipal,
        répartiteurArrièrePlan = répartiteurArrièrePlan
    )
}

/**
 * Fausse vue qui retient tous les appels reçus du Présentateur.
 */
class FausseVuePorteMonnaie : ContratPorteMonnaie.Vue {
    val montantsAffichés = mutableListOf<Pair<Double, Double>>()
    val mouvementsAffichés = mutableListOf<List<MouvementAffichage>>()
    val étatsAucunMouvement = mutableListOf<Boolean>()
    val étatsExplication = mutableListOf<Boolean>()
    var nombreErreurs = 0
    var nombreOuverturesCatalogue = 0
    var nombreFermetures = 0

    /** Retient le montant disponible et le montant en attente. */
    public override fun afficherMontants(solde: Double, montantEnAttente: Double) {
        montantsAffichés.add(solde to montantEnAttente)
    }

    /** Retient les mouvements affichés. */
    public override fun afficherMouvements(mouvements: List<MouvementAffichage>) {
        mouvementsAffichés.add(mouvements)
    }

    /** Retient si le message « aucun mouvement » est affiché. */
    public override fun afficherAucunMouvement(visible: Boolean) {
        étatsAucunMouvement.add(visible)
    }

    /** Retient si l'explication du montant en attente est affichée. */
    public override fun afficherExplicationEnAttente(visible: Boolean) {
        étatsExplication.add(visible)
    }

    /** Compte les erreurs de chargement affichées. */
    public override fun afficherErreurChargement() {
        nombreErreurs += 1
    }

    /** Compte les ouvertures du catalogue. */
    public override fun ouvrirCatalogue() {
        nombreOuverturesCatalogue += 1
    }

    /** Compte les fermetures de l'écran. */
    public override fun fermerÉcran() {
        nombreFermetures += 1
    }
}

/**
 * Faux modèle du portefeuille qui retourne le porte-monnaie prévu, ou une erreur,
 * et retient le répartiteur utilisé.
 */
class FauxModèlePortefeuille(
    private val porteMonnaie: PorteMonnaie,
    private val enÉchec: Boolean = false
) : ModèlePortefeuille {
    val répartiteursUtilisés = mutableListOf<ContinuationInterceptor?>()

    /** Retient le répartiteur, puis retourne le porte-monnaie prévu ou lance une erreur. */
    public override suspend fun obtenirPorteMonnaie(): PorteMonnaie {
        répartiteursUtilisés.add(currentCoroutineContext()[ContinuationInterceptor])
        if (enÉchec) {
            throw IllegalStateException()
        }
        return porteMonnaie
    }

    /** Retourne le montant positif pour une vente et négatif pour un achat. */
    public override fun montantSigné(mouvement: Mouvement): Double =
        if (mouvement.type == TypeMouvement.VENTE) mouvement.montant else -mouvement.montant
}