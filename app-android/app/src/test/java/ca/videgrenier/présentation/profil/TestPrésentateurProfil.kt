package ca.videgrenier.présentation.profil

import ca.videgrenier.R
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.présentation.modèle.ModèleProfil
import ca.videgrenier.présentation.modèle.ProfilUtilisateur
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertArrayEquals
import org.junit.Test
import kotlin.coroutines.ContinuationInterceptor

@OptIn(ExperimentalCoroutinesApi::class)
class TestPrésentateurProfil {

    /** Crée le profil de démonstration utilisé par les tests. */
    fun créerProfil(): ProfilUtilisateur =
        ProfilUtilisateur(
            prénom = "Camille",
            photo = null,
            solde = 4800L,
            modeVacances = false
        )

    /** Vérifie que la vue affiche le profil fourni par le modèle. */
    @Test
    fun `étant donné un profil lorsque l'écran se charge alors la vue l'affiche`() = runTest {
        val profil = créerProfil()
        val environnement = EnvironnementProfil(this, FauxModèleProfil(profil))

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(profil), environnement.vue.profilsAffichés)
        assertTrue(environnement.vue.messagesErreur.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la vue affiche l'erreur quand le modèle échoue. */
    @Test
    fun `étant donné un modèle en erreur lorsque l'écran se charge alors la vue affiche l'erreur`() = runTest {
        val modèle = FauxModèleProfil(créerProfil(), IllegalStateException("source indisponible"))
        val environnement = EnvironnementProfil(this, modèle)

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(R.string.erreur_imprevue), environnement.vue.messagesErreur)
        assertTrue(environnement.vue.profilsAffichés.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché lorsque le serveur est inaccessible. */
    @Test
    fun `étant donné un serveur inaccessible lorsque le profil se charge alors la vue affiche le message correspondant`() = runTest {
        val modèle = FauxModèleProfil(créerProfil(), ErreurDonnées.ServeurInaccessible())
        val environnement = EnvironnementProfil(this, modèle)

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(R.string.erreur_serveur_inaccessible), environnement.vue.messagesErreur)
        assertTrue(environnement.vue.profilsAffichés.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le modèle est appelé sur le répartiteur d'arrière-plan et la vue seulement après. */
    @Test
    fun `étant donné un chargement lorsque les tâches ne sont pas exécutées alors rien n'est affiché et le modèle tourne en arrière-plan`() = runTest {
        val environnement = EnvironnementProfil(this, FauxModèleProfil(créerProfil()))

        environnement.présentateur.traiterDémarrage()

        assertTrue(environnement.vue.profilsAffichés.isEmpty())

        advanceUntilIdle()

        assertEquals(
            listOf(environnement.répartiteurArrièrePlan),
            environnement.modèle.répartiteursUtilisés
        )
        assertEquals(1, environnement.vue.profilsAffichés.size)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le choix de Mes annonces ouvre cet écran. */
    @Test
    fun `étant donné le profil lorsque l'on choisit mes annonces alors la vue ouvre mes annonces`() = runTest {
        val environnement = EnvironnementProfil(this, FauxModèleProfil(créerProfil()))

        environnement.présentateur.traiterSélectionMesAnnonces()

        assertEquals(listOf("mes annonces"), environnement.vue.écransOuverts)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le choix du porte-monnaie ouvre cet écran. */
    @Test
    fun `étant donné le profil lorsque l'on choisit le porte-monnaie alors la vue ouvre le porte-monnaie`() = runTest {
        val environnement = EnvironnementProfil(this, FauxModèleProfil(créerProfil()))

        environnement.présentateur.traiterSélectionPorteMonnaie()

        assertEquals(listOf("porte-monnaie"), environnement.vue.écransOuverts)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le choix des ventes et achats ouvre cet écran. */
    @Test
    fun `étant donné le profil lorsque l'on choisit ventes et achats alors la vue ouvre ventes et achats`() = runTest {
        val environnement = EnvironnementProfil(this, FauxModèleProfil(créerProfil()))

        environnement.présentateur.traiterSélectionVentesAchats()

        assertEquals(listOf("ventes et achats"), environnement.vue.écransOuverts)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le choix du mode vacances ouvre cet écran. */
    @Test
    fun `étant donné le profil lorsque l'on choisit le mode vacances alors la vue ouvre le mode vacances`() = runTest {
        val environnement = EnvironnementProfil(this, FauxModèleProfil(créerProfil()))

        environnement.présentateur.traiterSélectionModeVacances()

        assertEquals(listOf("mode vacances"), environnement.vue.écransOuverts)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la demande d'invitation ouvre la fenêtre de partage. */
    @Test
    fun `étant donné le profil lorsque l'on invite un ami alors la vue ouvre la fenêtre de partage`() = runTest {
        val environnement = EnvironnementProfil(this, FauxModèleProfil(créerProfil()))

        environnement.présentateur.inviterUnAmi()

        assertEquals(listOf("fenêtre de partage"), environnement.vue.écransOuverts)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie qu'aucune tâche n'appelle la vue après son détachement, ni pour le profil ni pour une erreur. */
    @Test
    fun `étant donné un chargement en cours lorsque la vue est détachée alors la vue ne reçoit rien`() = runTest {
        val environnement = EnvironnementProfil(this, FauxModèleProfil(créerProfil()))

        environnement.présentateur.traiterDémarrage()
        environnement.présentateur.détacherVue()
        advanceUntilIdle()

        assertTrue(environnement.vue.profilsAffichés.isEmpty())
        assertTrue(environnement.vue.messagesErreur.isEmpty())
    }

    /** Vérifie qu'après le détachement, les choix de l'utilisateur n'ouvrent plus aucun écran. */
    @Test
    fun `étant donné une vue détachée lorsque l'on choisit un écran alors rien n'est ouvert`() = runTest {
        val environnement = EnvironnementProfil(this, FauxModèleProfil(créerProfil()))

        environnement.présentateur.détacherVue()
        environnement.présentateur.traiterSélectionPorteMonnaie()

        assertTrue(environnement.vue.écransOuverts.isEmpty())
    }

    /** Vérifie que la photo distante est téléchargée en arrière-plan puis transmise à la vue en octets. */
    @Test
    fun `étant donné une photo distante lorsque le profil s'affiche alors la vue reçoit les octets de la photo`() = runTest {
        val octets = byteArrayOf(1, 2, 3)
        val modèle = FauxModèleProfil(créerProfil(), photo = octets)
        val environnement = EnvironnementProfil(this, modèle)

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(1, environnement.vue.profilsAffichés.size)
        assertArrayEquals(octets, environnement.vue.photosAffichées.single())
        assertEquals(0, environnement.vue.nombreInitiales)
        assertEquals(listOf(environnement.répartiteurArrièrePlan), modèle.répartiteursPhoto)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que sans photo la vue affiche l'initiale. */
    @Test
    fun `étant donné un profil sans photo lorsque le profil s'affiche alors la vue affiche l'initiale`() = runTest {
        val environnement = EnvironnementProfil(this, FauxModèleProfil(créerProfil(), photo = null))

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(1, environnement.vue.nombreInitiales)
        assertTrue(environnement.vue.photosAffichées.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie qu'une photo inaccessible laisse le profil affiché, avec l'initiale et sans message d'erreur. */
    @Test
    fun `étant donné une photo inaccessible lorsque le profil s'affiche alors la vue affiche l'initiale sans erreur`() = runTest {
        val modèle = FauxModèleProfil(créerProfil(), erreurPhoto = ErreurDonnées.ServeurInaccessible())
        val environnement = EnvironnementProfil(this, modèle)

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(1, environnement.vue.profilsAffichés.size)
        assertEquals(1, environnement.vue.nombreInitiales)
        assertTrue(environnement.vue.photosAffichées.isEmpty())
        assertTrue(environnement.vue.messagesErreur.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie qu'une photo arrivée après le détachement n'est pas transmise à la vue. */
    @Test
    fun `étant donné un chargement de photo en cours lorsque la vue est détachée alors la vue ne reçoit rien`() = runTest {
        val modèle = FauxModèleProfil(créerProfil(), photo = byteArrayOf(1))
        val environnement = EnvironnementProfil(this, modèle)

        environnement.présentateur.traiterDémarrage()
        environnement.présentateur.détacherVue()
        advanceUntilIdle()

        assertTrue(environnement.vue.photosAffichées.isEmpty())
        assertEquals(0, environnement.vue.nombreInitiales)
    }
}

/**
 * Réunit le Présentateur, la fausse vue, le faux modèle et deux répartiteurs de test qui partagent la même horloge.
 */
class EnvironnementProfil(portéeTest: TestScope, val modèle: FauxModèleProfil) {
    val répartiteurPrincipal = StandardTestDispatcher(portéeTest.testScheduler)
    val répartiteurArrièrePlan = StandardTestDispatcher(portéeTest.testScheduler)
    val vue = FausseVueProfil()
    val présentateur = PrésentateurProfil(
        vue = vue,
        modèleProfil = modèle,
        répartiteurPrincipal = répartiteurPrincipal,
        répartiteurArrièrePlan = répartiteurArrièrePlan
    )
}

/**
 * Fausse vue qui retient tous les appels reçus du Présentateur.
 */
class FausseVueProfil : ContratProfil.Vue {
    val profilsAffichés = mutableListOf<ProfilUtilisateur>()
    val photosAffichées = mutableListOf<ByteArray>()
    var nombreInitiales = 0
    val écransOuverts = mutableListOf<String>()
    val messagesErreur = mutableListOf<Int>()

    /** Retient le profil affiché. */
    public override fun afficherProfil(profil: ProfilUtilisateur) {
        profilsAffichés.add(profil)
    }

    /** Retient les octets de la photo affichée. */
    public override fun afficherPhoto(octets: ByteArray) {
        photosAffichées.add(octets)
    }

    /** Retient l'affichage de l'initiale. */
    public override fun afficherInitiale() {
        nombreInitiales++
    }

    /** Retient les libellés des erreurs de chargement affichées. */
    public override fun afficherMessageErreur(message: Int) {
        messagesErreur.add(message)
    }

    /** Retient l'ouverture de Mes annonces. */
    public override fun ouvrirMesAnnonces() {
        écransOuverts.add("mes annonces")
    }

    /** Retient l'ouverture du porte-monnaie. */
    public override fun ouvrirPorteMonnaie() {
        écransOuverts.add("porte-monnaie")
    }

    /** Retient l'ouverture des ventes et achats. */
    public override fun ouvrirVentesAchats() {
        écransOuverts.add("ventes et achats")
    }

    /** Retient l'ouverture du mode vacances. */
    public override fun ouvrirModeVacances() {
        écransOuverts.add("mode vacances")
    }

    /** Retient la fermeture de l'écran. */
    public override fun fermerÉcran() {
        écransOuverts.add("écran précédent")
    }

    /** Retient l'ouverture de la fenêtre de partage. */
    public override fun ouvrirFenêtrePartage() {
        écransOuverts.add("fenêtre de partage")
    }
}

/**
 * Faux modèle du profil qui retourne un profil choisi, ou lève l'erreur choisie, et retient le répartiteur utilisé.
 * Il rend aussi les octets de photo choisis, ou lève l'erreur de photo choisie.
 */
class FauxModèleProfil(
    val profil: ProfilUtilisateur,
    val erreur: Exception? = null,
    val photo: ByteArray? = null,
    val erreurPhoto: Exception? = null
) : ModèleProfil {
    val répartiteursUtilisés = mutableListOf<ContinuationInterceptor?>()
    val répartiteursPhoto = mutableListOf<ContinuationInterceptor?>()

    /** Retient le répartiteur, puis retourne le profil prévu ou lève l'erreur prévue. */
    public override suspend fun obtenirProfil(): ProfilUtilisateur {
        répartiteursUtilisés.add(currentCoroutineContext()[ContinuationInterceptor])
        erreur?.let { throw it }
        return profil
    }

    /** Retient le répartiteur, puis retourne les octets prévus ou lève l'erreur prévue. */
    public override suspend fun obtenirPhoto(profil: ProfilUtilisateur): ByteArray? {
        répartiteursPhoto.add(currentCoroutineContext()[ContinuationInterceptor])
        erreurPhoto?.let { throw it }
        return photo
    }
}