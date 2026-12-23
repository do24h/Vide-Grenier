package ca.videgrenier.présentation.modevacances

import ca.videgrenier.présentation.modèle.ModèleModeVacances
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
class TestPrésentateurModeVacances {
    private val planificateurPrincipal = TestCoroutineScheduler()
    private val planificateurArrièrePlan = TestCoroutineScheduler()
    private val principal = StandardTestDispatcher(planificateurPrincipal)
    private val arrièrePlan = StandardTestDispatcher(planificateurArrièrePlan)
    private lateinit var modèle: FauxModèle
    private lateinit var vue: FausseVue
    private lateinit var présentateur: PrésentateurModeVacances

    /** Prépare une vue, un modèle et deux répartiteurs contrôlés sans Android. */
    @Before
    fun préparer() {
        modèle = FauxModèle(arrièrePlan)
        vue = FausseVue()
        présentateur = PrésentateurModeVacances(vue, modèle, principal, arrièrePlan)
    }

    /** Annule les tâches restantes. */
    @After
    fun terminer() {
        présentateur.détacherVue()
        exécuterTâches()
    }

    /** Exécute les étapes prêtes des deux répartiteurs. */
    fun exécuterTâches() {
        repeat(4) { planificateurPrincipal.runCurrent(); planificateurArrièrePlan.runCurrent() }
    }

    /** Charge l'état initial avant de modifier le réglage. */
    fun chargerÉtat() {
        présentateur.traiterDémarrage()
        exécuterTâches()
    }

    /** Vérifie la lecture initiale et la désactivation temporaire du contrôle. */
    @Test
    fun `étant donné un mode désactivé lorsque lécran démarre alors la vue affiche faux après chargement`() {
        chargerÉtat()
        Assert.assertEquals(listOf(false), vue.états)
        Assert.assertEquals(listOf(true, false), vue.chargements)
        Assert.assertEquals(0, vue.erreurs)
    }

    /** Vérifie la restauration d'un état déjà activé. */
    @Test
    fun `étant donné des vacances enregistrées lorsque lécran démarre alors la vue affiche vrai`() {
        modèle.état = true
        chargerÉtat()
        Assert.assertEquals(listOf(true), vue.états)
    }

    /** Vérifie l'enregistrement et la confirmation des deux valeurs. */
    @Test
    fun `étant donné un état chargé lorsquon active puis désactive alors le modèle et la vue reçoivent les choix`() {
        chargerÉtat()
        présentateur.traiterModificationÉtat(true)
        exécuterTâches()
        présentateur.traiterModificationÉtat(false)
        exécuterTâches()
        Assert.assertEquals(listOf(true, false), modèle.modifications)
        Assert.assertEquals(listOf(false, true, false), vue.états)
        Assert.assertEquals(0, vue.erreurs)
    }

    /** Vérifie qu'une modification avant la lecture initiale est ignorée. */
    @Test
    fun `étant donné un état inconnu lorsquon demande une modification alors rien nest sauvegardé`() {
        présentateur.traiterModificationÉtat(true)
        exécuterTâches()
        Assert.assertTrue(modèle.modifications.isEmpty())
    }

    /** Vérifie l'erreur de lecture sans afficher un état supposé. */
    @Test
    fun `étant donné une lecture en erreur lorsque lécran démarre alors la vue affiche une erreur sans état`() {
        modèle.erreurLecture = true
        chargerÉtat()
        Assert.assertTrue(vue.états.isEmpty())
        Assert.assertEquals(1, vue.erreurs)
        Assert.assertEquals(listOf(true, false), vue.chargements)
    }

    /** Vérifie le retour à l'état précédent après une sauvegarde échouée. */
    @Test
    fun `étant donné une sauvegarde en erreur lorsquon active alors le contrôle revient à létat confirmé`() {
        chargerÉtat()
        modèle.erreurÉcriture = true
        présentateur.traiterModificationÉtat(true)
        exécuterTâches()
        Assert.assertEquals(listOf(false, false), vue.états)
        Assert.assertEquals(1, vue.erreurs)
        Assert.assertFalse(modèle.état)
        Assert.assertFalse(vue.chargements.last())
    }

    /** Vérifie la protection contre deux changements concurrents. */
    @Test
    fun `étant donné une sauvegarde suspendue lorsquun second choix arrive alors une seule écriture a lieu`() {
        chargerÉtat()
        modèle.attenteÉcriture = CompletableDeferred()
        présentateur.traiterModificationÉtat(true)
        exécuterTâches()
        présentateur.traiterModificationÉtat(false)
        exécuterTâches()
        Assert.assertEquals(listOf(true), modèle.modifications)
        modèle.attenteÉcriture?.complete(Unit)
        exécuterTâches()
        Assert.assertTrue(vue.états.last())
    }

    /** Vérifie les accès en arrière-plan et l'affichage sur le répartiteur principal. */
    @Test
    fun `étant donné deux répartiteurs lorsque létat charge alors le modèle puis la vue utilisent leur file`() {
        présentateur.traiterDémarrage()
        planificateurPrincipal.runCurrent()
        Assert.assertEquals(0, modèle.lectures)
        planificateurArrièrePlan.runCurrent()
        Assert.assertEquals(1, modèle.lectures)
        Assert.assertTrue(vue.états.isEmpty())
        planificateurPrincipal.runCurrent()
        Assert.assertEquals(listOf(false), vue.états)
    }

    /** Vérifie l'annulation avant l'accès au modèle. */
    @Test
    fun `étant donné une tâche planifiée lorsquon détache la vue alors aucun accès ni affichage na lieu`() {
        présentateur.traiterDémarrage()
        présentateur.détacherVue()
        exécuterTâches()
        Assert.assertEquals(0, modèle.lectures)
        Assert.assertTrue(vue.chargements.isEmpty())
    }

    /** Vérifie qu'un chargement suspendu ne rappelle pas une vue détruite. */
    @Test
    fun `étant donné une lecture suspendue lorsquon détache la vue alors aucun résultat ni erreur nest affiché`() {
        modèle.attenteLecture = CompletableDeferred()
        présentateur.traiterDémarrage()
        exécuterTâches()
        présentateur.détacherVue()
        modèle.attenteLecture?.complete(Unit)
        exécuterTâches()
        Assert.assertTrue(vue.états.isEmpty())
        Assert.assertEquals(0, vue.erreurs)
        Assert.assertEquals(listOf(true), vue.chargements)
    }

    class FausseVue : ContratModeVacances.Vue {
        val états = mutableListOf<Boolean>()
        val chargements = mutableListOf<Boolean>()
        var erreurs = 0
        /** Retient les états confirmés reçus. */
        override fun afficherÉtat(estActivé: Boolean) { états.add(estActivé) }
        /** Retient les périodes de chargement. */
        override fun afficherChargement(enCours: Boolean) { chargements.add(enCours) }
        /** Compte les erreurs. */
        override fun afficherErreur() { erreurs++ }
    }

    class FauxModèle(private val répartiteurAttendu: CoroutineDispatcher) : ModèleModeVacances {
        var état = false
        var lectures = 0
        var erreurLecture = false
        var erreurÉcriture = false
        var attenteLecture: CompletableDeferred<Unit>? = null
        var attenteÉcriture: CompletableDeferred<Unit>? = null
        val modifications = mutableListOf<Boolean>()
        /** Vérifie le répartiteur lors de chaque accès aux données. */
        suspend fun vérifierRépartiteur() {
            Assert.assertSame(répartiteurAttendu, currentCoroutineContext()[ContinuationInterceptor])
        }
        /** Simule une lecture suspendue ou en erreur. */
        override suspend fun obtenirÉtat(): Boolean {
            vérifierRépartiteur()
            lectures++
            attenteLecture?.await()
            if (erreurLecture) throw IllegalStateException()
            return état
        }
        /** Simule un enregistrement suspendu ou en erreur. */
        override suspend fun modifierÉtat(estActivé: Boolean) {
            vérifierRépartiteur()
            modifications.add(estActivé)
            attenteÉcriture?.await()
            if (erreurÉcriture) throw IllegalStateException()
            état = estActivé
        }
    }
}
