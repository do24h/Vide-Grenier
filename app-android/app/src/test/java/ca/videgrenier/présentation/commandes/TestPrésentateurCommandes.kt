package ca.videgrenier.présentation.commandes

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.domaine.entité.ÉtatCommande
import ca.videgrenier.présentation.modèle.ModèleCommandes
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlin.coroutines.ContinuationInterceptor
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TestPrésentateurCommandes {
    private val planificateurPrincipal = TestCoroutineScheduler()
    private val planificateurArrièrePlan = TestCoroutineScheduler()
    private val répartiteurPrincipal = StandardTestDispatcher(planificateurPrincipal)
    private val répartiteurArrièrePlan = StandardTestDispatcher(planificateurArrièrePlan)
    private lateinit var modèle: FauxModèle
    private lateinit var vue: FausseVue
    private lateinit var présentateur: PrésentateurCommandes

    /** Prépare les doubles et deux files d'exécution indépendantes. */
    @Before
    fun préparer() {
        modèle = FauxModèle(répartiteurArrièrePlan)
        vue = FausseVue()
        présentateur = PrésentateurCommandes(vue, modèle, répartiteurPrincipal, répartiteurArrièrePlan)
    }

    /** Annule les tâches restantes. */
    @After
    fun terminer() {
        présentateur.détacherVue()
        exécuterTâches()
    }

    /** Vérifie le rôle et le filtre initiaux ainsi que les cartes complètes. */
    @Test
    fun `étant donné un premier démarrage lorsque les commandes chargent alors Ventes et Toutes sont sélectionnés`() {
        val commande = créerCommande()
        modèle.résultat = listOf(commande)
        présentateur.traiterDémarrage()
        exécuterTâches()
        Assert.assertEquals(listOf(RôleCommande.VENTE to null), modèle.demandes)
        Assert.assertEquals(modèle.demandes, vue.sélections)
        Assert.assertEquals(listOf(listOf(commande)), vue.listes)
        Assert.assertEquals(listOf(false), vue.étatsVides)
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie le changement de rôle. */
    @Test
    fun `étant donné longlet Ventes lorsquon choisit Achats alors le modèle reçoit le rôle Achat`() {
        présentateur.traiterSélectionRôle(RôleCommande.ACHAT)
        exécuterTâches()
        Assert.assertEquals(listOf(RôleCommande.ACHAT to null), modèle.demandes)
        Assert.assertEquals(modèle.demandes, vue.sélections)
    }

    /** Vérifie que chaque capsule transmet son état au modèle. */
    @Test
    fun `étant donné les capsules lorsquon choisit chaque état alors le modèle reçoit le bon filtre`() {
        for (état in ÉtatCommande.entries) {
            présentateur.traiterSélectionÉtat(état)
            exécuterTâches()
            Assert.assertEquals(RôleCommande.VENTE to état, modèle.demandes.last())
            Assert.assertEquals(modèle.demandes.last(), vue.sélections.last())
        }
    }

    /** Vérifie la conservation du filtre lors du changement d'onglet. */
    @Test
    fun `étant donné Finalisées sélectionné lorsquon choisit Achats alors le filtre est conservé`() {
        présentateur.traiterSélectionÉtat(ÉtatCommande.FINALISÉE)
        exécuterTâches()
        présentateur.traiterSélectionRôle(RôleCommande.ACHAT)
        exécuterTâches()
        Assert.assertEquals(RôleCommande.ACHAT to ÉtatCommande.FINALISÉE, modèle.demandes.last())
    }

    /** Vérifie le retour à tous les états du rôle courant. */
    @Test
    fun `étant donné un filtre actif lorsquon choisit Toutes alors le filtre devient nul`() {
        présentateur.traiterSélectionRôle(RôleCommande.ACHAT)
        exécuterTâches()
        présentateur.traiterSélectionÉtat(ÉtatCommande.ANNULÉE)
        exécuterTâches()
        présentateur.traiterSélectionÉtat(null)
        exécuterTâches()
        Assert.assertEquals(RôleCommande.ACHAT to null, modèle.demandes.last())
    }

    /** Vérifie la demande d'affichage du message vide. */
    @Test
    fun `étant donné aucune commande lorsque le chargement termine alors la vue affiche létat vide`() {
        présentateur.traiterDémarrage()
        exécuterTâches()
        Assert.assertEquals(listOf(emptyList<EntitéCommande>()), vue.listes)
        Assert.assertEquals(listOf(true), vue.étatsVides)
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie une erreur de chargement sans la confondre avec une liste vide. */
    @Test
    fun `étant donné un modèle en erreur lorsque le chargement termine alors la vue reçoit une erreur`() {
        modèle.erreur = IllegalStateException()
        présentateur.traiterDémarrage()
        exécuterTâches()
        Assert.assertEquals(1, vue.nombreErreurs)
        Assert.assertTrue(vue.listes.isEmpty())
        Assert.assertTrue(vue.étatsVides.isEmpty())
    }

    /** Vérifie que la vue peut retrouver des résultats après une erreur. */
    @Test
    fun `étant donné une erreur passée lorsquon change la sélection alors les commandes peuvent charger`() {
        modèle.erreur = IllegalStateException()
        présentateur.traiterDémarrage()
        exécuterTâches()
        modèle.erreur = null
        modèle.résultat = listOf(créerCommande())
        présentateur.traiterSélectionÉtat(null)
        exécuterTâches()
        Assert.assertEquals(1, vue.listes.single().size)
        Assert.assertEquals(listOf(false), vue.étatsVides)
    }

    /** Vérifie l'accès au modèle en arrière-plan et le retour des résultats sur la file principale. */
    @Test
    fun `étant donné deux répartiteurs lorsque le chargement démarre alors chaque étape utilise sa file`() {
        modèle.résultat = listOf(créerCommande())
        présentateur.traiterDémarrage()
        planificateurPrincipal.runCurrent()
        Assert.assertTrue(modèle.demandes.isEmpty())
        Assert.assertTrue(vue.listes.isEmpty())
        planificateurArrièrePlan.runCurrent()
        Assert.assertEquals(1, modèle.demandes.size)
        Assert.assertTrue(vue.listes.isEmpty())
        planificateurPrincipal.runCurrent()
        Assert.assertEquals(1, vue.listes.size)
    }

    /** Vérifie l'annulation avant le premier accès aux données. */
    @Test
    fun `étant donné une tâche planifiée lorsquon détache la vue alors le modèle nest pas appelé`() {
        présentateur.traiterDémarrage()
        présentateur.détacherVue()
        exécuterTâches()
        Assert.assertTrue(modèle.demandes.isEmpty())
        Assert.assertTrue(vue.sélections.isEmpty())
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie qu'un chargement suspendu ne livre rien après détachement. */
    @Test
    fun `étant donné un chargement suspendu lorsquon détache la vue alors aucun résultat ni erreur nest reçu`() {
        val attente = CompletableDeferred<Unit>()
        modèle.attente = attente
        présentateur.traiterDémarrage()
        exécuterTâches()
        présentateur.détacherVue()
        attente.complete(Unit)
        exécuterTâches()
        Assert.assertEquals(1, modèle.nombreAnnulations)
        Assert.assertTrue(vue.listes.isEmpty())
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie que le dernier choix remplace un ancien chargement encore suspendu. */
    @Test
    fun `étant donné un chargement suspendu lorsquon choisit Achats alors seul le dernier résultat est affiché`() {
        val attente = CompletableDeferred<Unit>()
        modèle.attente = attente
        présentateur.traiterDémarrage()
        exécuterTâches()
        modèle.attente = null
        val achat = créerCommande().copy(rôle = RôleCommande.ACHAT)
        modèle.résultat = listOf(achat)
        présentateur.traiterSélectionRôle(RôleCommande.ACHAT)
        exécuterTâches()
        attente.complete(Unit)
        exécuterTâches()
        Assert.assertEquals(1, modèle.nombreAnnulations)
        Assert.assertEquals(listOf(listOf(achat)), vue.listes)
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie la reprise du chargement avec une nouvelle vue et le rôle conservé. */
    @Test
    fun `étant donné une vue détachée lorsquon en attache une nouvelle alors la sélection courante recharge`() {
        présentateur.traiterSélectionRôle(RôleCommande.ACHAT)
        exécuterTâches()
        présentateur.détacherVue()
        val nouvelleVue = FausseVue()
        présentateur.attacherVue(nouvelleVue)
        présentateur.traiterDémarrage()
        exécuterTâches()
        Assert.assertEquals(listOf(RôleCommande.ACHAT to null), nouvelleVue.sélections)
        Assert.assertEquals(1, vue.listes.size)
        Assert.assertEquals(1, nouvelleVue.listes.size)
    }

    /** Vide les étapes prêtes des deux files sans attendre de délai réel. */
    fun exécuterTâches() {
        repeat(4) {
            planificateurPrincipal.runCurrent()
            planificateurArrièrePlan.runCurrent()
        }
    }

    /** Crée une commande indépendante d'Android. */
    fun créerCommande() = EntitéCommande(
        Article("Veste", 2000L, Taille.M, Catégorie.HAUTS, État.BON, "Simons",
            Genre.UNISEXE, "Veste bleue", "Camille", "Verdun", 45, 60, 500L),
        1500L, RôleCommande.VENTE, ÉtatCommande.EN_COURS
    )

    class FausseVue : ContratCommandes.Vue {
        val listes = mutableListOf<List<EntitéCommande>>()
        val sélections = mutableListOf<Pair<RôleCommande, ÉtatCommande?>>()
        val étatsVides = mutableListOf<Boolean>()
        var nombreErreurs = 0

        /** Retient les cartes transmises par le présentateur. */
        override fun afficherCommandes(commandes: List<EntitéCommande>) { listes.add(commandes) }
        /** Retient les onglets et filtres demandés. */
        override fun afficherSélection(rôle: RôleCommande, état: ÉtatCommande?) { sélections.add(rôle to état) }
        /** Retient les changements du message vide. */
        override fun afficherÉtatVide(estVide: Boolean) { étatsVides.add(estVide) }
        /** Compte les erreurs à afficher. */
        override fun afficherErreurCommandes() { nombreErreurs++ }
    }

    class FauxModèle(private val répartiteurAttendu: CoroutineDispatcher) : ModèleCommandes {
        val demandes = mutableListOf<Pair<RôleCommande, ÉtatCommande?>>()
        var résultat = emptyList<EntitéCommande>()
        var erreur: Exception? = null
        var attente: CompletableDeferred<Unit>? = null
        var nombreAnnulations = 0

        /** Vérifie le répartiteur et simule une réponse, une attente ou une erreur. */
        override suspend fun listerCommandes(rôle: RôleCommande, état: ÉtatCommande?): List<EntitéCommande> {
            Assert.assertSame(répartiteurAttendu, currentCoroutineContext()[ContinuationInterceptor])
            demandes.add(rôle to état)
            try {
                attente?.await()
            } catch (annulation: kotlinx.coroutines.CancellationException) {
                nombreAnnulations++
                throw annulation
            }
            erreur?.let { throw it }
            return résultat
        }
    }
}
