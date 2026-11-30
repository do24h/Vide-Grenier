package ca.videgrenier.présentation.panier

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.présentation.modèle.ModèlePanier
import ca.videgrenier.présentation.modèle.ModèleDétail
import ca.videgrenier.présentation.modèle.RésultatArticle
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
class TestPrésentateurPanier {
    private val planificateurPrincipal = TestCoroutineScheduler()
    private val planificateurArrièrePlan = TestCoroutineScheduler()
    private val répartiteurPrincipal = StandardTestDispatcher(planificateurPrincipal)
    private val répartiteurArrièrePlan = StandardTestDispatcher(planificateurArrièrePlan)
    private lateinit var vue: FausseVue
    private lateinit var modèle: FauxModèlePanier
    private lateinit var modèleDétail: FauxModèleDétail
    private lateinit var présentateur: PrésentateurPanier

    /** Prépare une vue et deux modèles de test indépendants d'Android. */
    @Before
    fun préparer() {
        vue = FausseVue()
        modèle = FauxModèlePanier(répartiteurArrièrePlan)
        modèleDétail = FauxModèleDétail()
        présentateur = PrésentateurPanier(vue, modèle, modèleDétail,
            répartiteurPrincipal, répartiteurArrièrePlan)
    }

    /** Annule les tâches après chaque scénario. */
    @After
    fun terminer() {
        présentateur.détacherVue()
        exécuterTâches()
    }

    /** Vérifie tous les renseignements transmis pour une carte. */
    @Test
    fun `étant donné un panier rempli lorsque lécran démarre alors la vue reçoit les cartes et le total`() {
        modèle.articles.add(créerArticle())
        modèle.total = 1700L
        présentateur.traiterDémarrage()
        exécuterTâches()
        Assert.assertEquals(listOf(ArticlePanierAffichage("Veste", Taille.M, 1200L, 500L, "photo-veste")), vue.articles)
        Assert.assertEquals(listOf(1700L), vue.totaux)
        Assert.assertEquals(listOf(false), vue.étatsVides)
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie que le total provient du modèle, livraison comprise. */
    @Test
    fun `étant donné plusieurs articles lorsque le modèle fournit le total alors la vue reçoit ce total`() {
        modèle.articles.addAll(listOf(créerArticle(), créerArticle().copy(titre = "Robe", prix = 2800L)))
        modèle.total = 5000L
        présentateur.traiterDémarrage()
        exécuterTâches()
        Assert.assertEquals(2, vue.articles.size)
        Assert.assertEquals(listOf(5000L), vue.totaux)
    }

    /** Vérifie le message vide sans demande d'affichage du total. */
    @Test
    fun `étant donné un panier vide lorsque lécran démarre alors le total nest pas affiché`() {
        présentateur.traiterDémarrage()
        exécuterTâches()
        Assert.assertTrue(vue.articles.isEmpty())
        Assert.assertEquals(listOf(true), vue.étatsVides)
        Assert.assertTrue(vue.totaux.isEmpty())
    }

    /** Vérifie le retrait du bon article et le rechargement du total. */
    @Test
    fun `étant donné deux articles lorsquon retire le second alors la liste et le total sont actualisés`() {
        val premierArticle = créerArticle()
        val secondArticle = premierArticle.copy(titre = "Robe", prix = 2800L)
        modèle.articles.addAll(listOf(premierArticle, secondArticle))
        présentateur.traiterDémarrage()
        exécuterTâches()
        modèle.total = 1700L
        présentateur.traiterRetrait(1)
        exécuterTâches()
        Assert.assertEquals(listOf(secondArticle), modèle.retraits)
        Assert.assertEquals(listOf("Veste"), vue.articles.map { it.titre })
        Assert.assertEquals(1700L, vue.totaux.last())
        Assert.assertEquals(2, modèle.nombreChargements)
    }

    /** Vérifie le passage à l'état vide après le dernier retrait. */
    @Test
    fun `étant donné un seul article lorsquon le retire alors le panier devient vide`() {
        modèle.articles.add(créerArticle())
        présentateur.traiterDémarrage()
        exécuterTâches()
        présentateur.traiterRetrait(0)
        exécuterTâches()
        Assert.assertTrue(vue.articles.isEmpty())
        Assert.assertTrue(vue.étatsVides.last())
        Assert.assertEquals(1, vue.totaux.size)
    }

    /** Vérifie la sélection avant la navigation vers le détail. */
    @Test
    fun `étant donné des articles lorsquon sélectionne le second alors son détail est ouvert`() {
        val article = créerArticle().copy(titre = "Robe")
        modèle.articles.addAll(listOf(créerArticle(), article))
        présentateur.traiterDémarrage()
        exécuterTâches()
        présentateur.traiterSélection(1)
        planificateurPrincipal.runCurrent()
        Assert.assertEquals(0, vue.nombreOuvertures)
        planificateurArrièrePlan.runCurrent()
        Assert.assertEquals(article, modèleDétail.articleSélectionné)
        Assert.assertEquals(0, vue.nombreOuvertures)
        planificateurPrincipal.runCurrent()
        Assert.assertEquals(1, vue.nombreOuvertures)
    }

    /** Vérifie que les positions absentes ne déclenchent aucune action. */
    @Test
    fun `étant donné une position invalide lorsquon retire ou sélectionne alors aucune action nest exécutée`() {
        modèle.articles.add(créerArticle())
        présentateur.traiterDémarrage()
        exécuterTâches()
        présentateur.traiterRetrait(-1)
        présentateur.traiterRetrait(1)
        présentateur.traiterSélection(-1)
        présentateur.traiterSélection(1)
        exécuterTâches()
        Assert.assertTrue(modèle.retraits.isEmpty())
        Assert.assertNull(modèleDétail.articleSélectionné)
        Assert.assertEquals(0, vue.nombreOuvertures)
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie l'erreur de lecture du panier. */
    @Test
    fun `étant donné une erreur de chargement lorsque lécran démarre alors la vue affiche une erreur`() {
        modèle.échecChargement = true
        présentateur.traiterDémarrage()
        exécuterTâches()
        Assert.assertEquals(1, vue.nombreErreurs)
        Assert.assertTrue(vue.étatsVides.isEmpty())
    }

    /** Vérifie qu'un retrait échoué conserve la liste affichée. */
    @Test
    fun `étant donné une erreur de retrait lorsquon retire un article alors il reste affiché avec une erreur`() {
        modèle.articles.add(créerArticle())
        présentateur.traiterDémarrage()
        exécuterTâches()
        modèle.échecRetrait = true
        présentateur.traiterRetrait(0)
        exécuterTâches()
        Assert.assertEquals(1, vue.nombreErreurs)
        Assert.assertEquals(1, vue.articles.size)
    }

    /** Vérifie qu'une erreur de sélection empêche la navigation. */
    @Test
    fun `étant donné une erreur de sélection lorsquon ouvre un article alors la vue affiche une erreur`() {
        modèle.articles.add(créerArticle())
        présentateur.traiterDémarrage()
        exécuterTâches()
        modèleDétail.échecSélection = true
        présentateur.traiterSélection(0)
        exécuterTâches()
        Assert.assertEquals(1, vue.nombreErreurs)
        Assert.assertEquals(0, vue.nombreOuvertures)
    }

    /** Vérifie le passage en arrière-plan puis le retour sur le répartiteur principal. */
    @Test
    fun `étant donné deux répartiteurs lorsque le panier charge alors le modèle et la vue utilisent leurs files`() {
        modèle.articles.add(créerArticle())
        présentateur.traiterDémarrage()
        planificateurPrincipal.runCurrent()
        Assert.assertEquals(0, modèle.nombreChargements)
        Assert.assertTrue(vue.articles.isEmpty())
        planificateurArrièrePlan.runCurrent()
        Assert.assertEquals(1, modèle.nombreChargements)
        Assert.assertTrue(vue.articles.isEmpty())
        planificateurPrincipal.runCurrent()
        Assert.assertEquals(1, vue.articles.size)
    }

    /** Vérifie l'annulation d'un chargement suspendu sans erreur envoyée à la vue. */
    @Test
    fun `étant donné un chargement suspendu lorsquon détache la vue alors aucun résultat nest transmis`() {
        modèle.attente = CompletableDeferred()
        modèle.articles.add(créerArticle())
        présentateur.traiterDémarrage()
        planificateurPrincipal.runCurrent()
        planificateurArrièrePlan.runCurrent()
        présentateur.détacherVue()
        modèle.attente?.complete(Unit)
        exécuterTâches()
        Assert.assertTrue(vue.articles.isEmpty())
        Assert.assertTrue(vue.étatsVides.isEmpty())
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie qu'une nouvelle vue peut charger après détachement. */
    @Test
    fun `étant donné une vue détachée lorsquon attache une nouvelle vue alors elle reçoit le panier`() {
        présentateur.détacherVue()
        val nouvelleVue = FausseVue()
        modèle.articles.add(créerArticle())
        présentateur.attacherVue(nouvelleVue)
        présentateur.traiterDémarrage()
        exécuterTâches()
        Assert.assertEquals(1, nouvelleVue.articles.size)
        Assert.assertTrue(vue.articles.isEmpty())
    }

    /** Exécute les étapes connues du chargement, du retrait et de la sélection. */
    fun exécuterTâches() {
        repeat(5) {
            planificateurPrincipal.runCurrent()
            planificateurArrièrePlan.runCurrent()
        }
    }

    /** Crée un article complet pour les scénarios du panier. */
    fun créerArticle() = Article("Veste", 1200L, Taille.M, Catégorie.HAUTS, État.BON,
        "Simons", Genre.UNISEXE, "Veste bleue", "Camille", "Verdun", 45, 60, 500L,
        photoUri = "photo-veste")

    class FausseVue : ContratPanier.Vue {
        var articles = emptyList<ArticlePanierAffichage>()
        val totaux = mutableListOf<Long>()
        val étatsVides = mutableListOf<Boolean>()
        var nombreErreurs = 0
        var nombreOuvertures = 0

        /** Retient les cartes reçues. */
        override fun afficherArticles(articles: List<ArticlePanierAffichage>) { this.articles = articles }
        /** Retient les totaux reçus. */
        override fun afficherTotal(total: Long) { totaux.add(total) }
        /** Retient les changements d'état vide. */
        override fun afficherÉtatVide(estVide: Boolean) { étatsVides.add(estVide) }
        /** Compte les erreurs présentées. */
        override fun afficherErreurPanier() { nombreErreurs++ }
        /** Compte les demandes d'ouverture du détail. */
        override fun ouvrirDétailArticle() { nombreOuvertures++ }
    }

    class FauxModèlePanier(val répartiteurAttendu: CoroutineDispatcher) : ModèlePanier {
        val articles = mutableListOf<Article>()
        val retraits = mutableListOf<Article>()
        var total = 0L
        var nombreChargements = 0
        var échecChargement = false
        var échecRetrait = false
        var attente: CompletableDeferred<Unit>? = null

        /** Vérifie le répartiteur des accès aux données. */
        suspend fun vérifierRépartiteur() {
            Assert.assertSame(répartiteurAttendu, currentCoroutineContext()[ContinuationInterceptor])
        }
        /** Ajoute l'article à la source de test. */
        override suspend fun ajouterAuPanier(article: Article) { articles.add(article) }
        /** Retire l'article ou simule une erreur. */
        override suspend fun retirerDuPanier(article: Article) {
            vérifierRépartiteur()
            if (échecRetrait) throw IllegalStateException()
            retraits.add(article)
            articles.remove(article)
        }
        /** Fournit le panier après une attente facultative. */
        override suspend fun listerPanier(): List<Article> {
            vérifierRépartiteur()
            nombreChargements++
            attente?.await()
            if (échecChargement) throw IllegalStateException()
            return articles.toList()
        }
        /** Fournit le total configuré pour le scénario. */
        override suspend fun calculerTotal(): Long {
            vérifierRépartiteur()
            return total
        }
    }

    class FauxModèleDétail : ModèleDétail {
        var articleSélectionné: Article? = null
        var échecSélection = false

        /** Retient l'article ou simule une erreur. */
        override fun sélectionnerArticle(article: Article) {
            if (échecSélection) throw IllegalStateException()
            articleSélectionné = article
        }
        /** Retourne la sélection de test. */
        override suspend fun obtenirArticle(): RésultatArticle =
            articleSélectionné?.let { RésultatArticle.Trouve(it) } ?: RésultatArticle.Introuvable
    }
}