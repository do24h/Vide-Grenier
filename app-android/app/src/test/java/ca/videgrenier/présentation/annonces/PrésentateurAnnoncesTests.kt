package ca.videgrenier.présentation.annonces

import ca.videgrenier.domaine.entité.Annonce
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.présentation.modèle.ModèleAnnonces
import ca.videgrenier.présentation.modèle.ModèleDétail
import ca.videgrenier.présentation.modèle.ModèleProfil
import ca.videgrenier.présentation.modèle.ProfilUtilisateur
import ca.videgrenier.présentation.modèle.RésultatArticle
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import kotlin.coroutines.ContinuationInterceptor

@OptIn(ExperimentalCoroutinesApi::class)
class PrésentateurAnnoncesTests {

    private val planificateurPrincipal = TestCoroutineScheduler()
    private val planificateurArrièrePlan = TestCoroutineScheduler()
    private val répartiteurPrincipal = StandardTestDispatcher(planificateurPrincipal)
    private val répartiteurArrièrePlan = StandardTestDispatcher(planificateurArrièrePlan)
    private lateinit var modèleAnnonces: FauxModèleAnnonces
    private lateinit var modèleDétail: FauxModèleDétail
    private lateinit var vue: FausseVue
    private lateinit var présentateur: PrésentateurAnnonces

    /** Prépare les doubles et deux files d'exécution indépendantes. */
    @Before
    fun préparer() {
        modèleAnnonces = FauxModèleAnnonces(répartiteurArrièrePlan)
        modèleDétail = FauxModèleDétail()
        vue = FausseVue()
        présentateur = PrésentateurAnnonces(
            vue,
            modèleAnnonces,
            modèleDétail,
            FauxModèleProfil(),
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )
    }

    /** Annule les tâches restantes. */
    @After
    fun terminer() {
        présentateur.détacherVue()
        exécuterTâches()
    }

    /** Vérifie le premier chargement : Actifs, cartes, compteur et message vide masqué. */
    @Test
    fun `étant donné un premier démarrage lorsque les annonces chargent alors Actifs est sélectionné et les cartes sont affichées`() {
        modèleAnnonces.résultat = listOf(créerAnnonce("Veste"))

        présentateur.traiterDémarrage()
        exécuterTâches()

        Assert.assertEquals(listOf(false), modèleAnnonces.demandes)
        Assert.assertEquals(listOf(false), vue.sélections)
        Assert.assertEquals(
            listOf(
                listOf(
                    AnnonceAffichage("Veste", "M", 20.0, "content://photo/1", 12, 3)
                )
            ),
            vue.listes
        )
        Assert.assertEquals(listOf(1), vue.nombres)
        Assert.assertEquals(listOf(false), vue.étatsVides)
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie que le nom de l'utilisateur est transmis à l'en-tête. */
    @Test
    fun `étant donné un premier démarrage lorsque le profil charge alors le nom est affiché dans lentête`() {
        présentateur.traiterDémarrage()
        exécuterTâches()

        Assert.assertEquals(listOf("Marie"), vue.noms)
    }

    /** Vérifie que la capsule Vendus demande les annonces vendues. */
    @Test
    fun `étant donné la capsule Actifs lorsquon choisit Vendus alors le modèle reçoit vendues vrai`() {
        présentateur.traiterSélectionStatut(true)
        exécuterTâches()

        Assert.assertEquals(listOf(true), modèleAnnonces.demandes)
        Assert.assertEquals(listOf(true), vue.sélections)
    }

    /** Vérifie le retour sur la capsule Actifs. */
    @Test
    fun `étant donné la capsule Vendus lorsquon choisit Actifs alors le modèle reçoit vendues faux`() {
        présentateur.traiterSélectionStatut(true)
        exécuterTâches()
        présentateur.traiterSélectionStatut(false)
        exécuterTâches()

        Assert.assertEquals(listOf(true, false), modèleAnnonces.demandes)
    }

    /** Vérifie la demande d'affichage du message vide et du compteur à zéro. */
    @Test
    fun `étant donné aucune annonce lorsque le chargement termine alors la vue affiche létat vide et zéro article`() {
        présentateur.traiterDémarrage()
        exécuterTâches()

        Assert.assertEquals(listOf(true), vue.étatsVides)
        Assert.assertEquals(listOf(0), vue.nombres)
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie une erreur de chargement sans la confondre avec une liste vide. */
    @Test
    fun `étant donné un modèle en erreur lorsque le chargement termine alors la vue reçoit une erreur`() {
        modèleAnnonces.erreur = IllegalStateException()

        présentateur.traiterDémarrage()
        exécuterTâches()

        Assert.assertEquals(1, vue.nombreErreurs)
        Assert.assertTrue(vue.listes.isEmpty())
        Assert.assertTrue(vue.étatsVides.isEmpty())
    }

    /** Vérifie que le toucher d'une carte retient l'article et ouvre le détail. */
    @Test
    fun `étant donné des annonces affichées lorsquon touche la seconde alors son article est retenu et le détail souvre`() {
        val première = créerAnnonce("Veste")
        val seconde = créerAnnonce("Robe")
        modèleAnnonces.résultat = listOf(première, seconde)
        présentateur.traiterDémarrage()
        exécuterTâches()

        présentateur.traiterSélectionAnnonce(1)

        Assert.assertEquals(seconde.article, modèleDétail.articleSélectionné)
        Assert.assertEquals(1, vue.nombreOuvertures)
    }

    /** Vérifie qu'une position invalide est ignorée. */
    @Test
    fun `étant donné une position inexistante lorsquon touche une carte alors rien nest ouvert`() {
        modèleAnnonces.résultat = listOf(créerAnnonce("Veste"))
        présentateur.traiterDémarrage()
        exécuterTâches()

        présentateur.traiterSélectionAnnonce(5)

        Assert.assertNull(modèleDétail.articleSélectionné)
        Assert.assertEquals(0, vue.nombreOuvertures)
    }

    /** Vérifie l'accès au modèle en arrière-plan et le retour des résultats sur la file principale. */
    @Test
    fun `étant donné deux répartiteurs lorsque le chargement démarre alors chaque étape utilise sa file`() {
        modèleAnnonces.résultat = listOf(créerAnnonce("Veste"))

        présentateur.traiterDémarrage()
        planificateurPrincipal.runCurrent()
        Assert.assertTrue(modèleAnnonces.demandes.isEmpty())
        Assert.assertTrue(vue.listes.isEmpty())

        planificateurArrièrePlan.runCurrent()
        Assert.assertEquals(1, modèleAnnonces.demandes.size)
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

        Assert.assertTrue(modèleAnnonces.demandes.isEmpty())
        Assert.assertTrue(vue.listes.isEmpty())
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vide les étapes prêtes des deux files sans attendre de délai réel. */
    fun exécuterTâches() {
        repeat(4) {
            planificateurPrincipal.runCurrent()
            planificateurArrièrePlan.runCurrent()
        }
    }

    /** Crée une annonce indépendante d'Android. */
    fun créerAnnonce(titre: String) = Annonce(
        article = Article(
            titre, 20.0, Taille.M, Catégorie.HAUTS, État.BON, "Simons",
            Genre.UNISEXE, "Veste bleue", "Vous", "Verdun", 45, 60, 5.0,
            photoUri = "content://photo/1"
        ),
        estVendue = false,
        nombreVues = 12,
        nombreFavoris = 3
    )

    class FausseVue : ContratAnnonces.Vue {
        val listes = mutableListOf<List<AnnonceAffichage>>()
        val nombres = mutableListOf<Int>()
        val noms = mutableListOf<String>()
        val sélections = mutableListOf<Boolean>()
        val étatsVides = mutableListOf<Boolean>()
        var nombreErreurs = 0
        var nombreOuvertures = 0

        /** Retient les cartes transmises par le présentateur. */
        override fun afficherAnnonces(annonces: List<AnnonceAffichage>) {
            listes.add(annonces)
        }

        /** Retient les compteurs affichés. */
        override fun afficherNombreAnnonces(nombre: Int) {
            nombres.add(nombre)
        }

        /** Retient les noms affichés dans l'en-tête. */
        override fun afficherNomUtilisateur(nom: String) {
            noms.add(nom)
        }

        /** Retient les capsules demandées. */
        override fun afficherSélection(vendues: Boolean) {
            sélections.add(vendues)
        }

        /** Retient les changements du message vide. */
        override fun afficherÉtatVide(estVide: Boolean) {
            étatsVides.add(estVide)
        }

        /** Compte les erreurs à afficher. */
        override fun afficherErreurAnnonces() {
            nombreErreurs++
        }

        /** Compte les ouvertures du détail. */
        override fun ouvrirDétailArticle() {
            nombreOuvertures++
        }
    }

    class FauxModèleAnnonces(
        private val répartiteurAttendu: CoroutineDispatcher
    ) : ModèleAnnonces {
        val demandes = mutableListOf<Boolean>()
        var résultat = emptyList<Annonce>()
        var erreur: Exception? = null

        /** Vérifie le répartiteur et simule une réponse ou une erreur. */
        override suspend fun listerAnnonces(vendues: Boolean): List<Annonce> {
            Assert.assertSame(
                répartiteurAttendu,
                currentCoroutineContext()[ContinuationInterceptor]
            )
            demandes.add(vendues)
            erreur?.let { throw it }
            return résultat
        }
    }

    class FauxModèleDétail : ModèleDétail {
        var articleSélectionné: Article? = null

        /** Retient l'article choisi par le présentateur. */
        override fun sélectionnerArticle(article: Article) {
            articleSélectionné = article
        }

        /** Retourne introuvable : ce double ne sert qu'à retenir la sélection. */
        override suspend fun obtenirArticle(): RésultatArticle = RésultatArticle.Introuvable
    }

    class FauxModèleProfil : ModèleProfil {

        /** Retourne un profil fixe pour vérifier l'en-tête. */
        override suspend fun obtenirProfil(): ProfilUtilisateur =
            ProfilUtilisateur("Marie", null, 0.0, false)
    }
}