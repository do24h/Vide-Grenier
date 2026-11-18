package ca.videgrenier.présentation.favoris

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.présentation.modèle.ModèleFavoris
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TestPrésentateurFavoris {

    private lateinit var répartiteurPrincipal: RépartiteurTest
    private lateinit var répartiteurArrièrePlan: RépartiteurTest
    private lateinit var vue: FausseVue
    private lateinit var modèle: FauxModèle
    private lateinit var présentateur: PrésentateurFavoris

    /** Prépare les doubles et deux répartiteurs contrôlés avant chaque test. */
    @Before
    fun préparer() {
        répartiteurPrincipal = RépartiteurTest()
        répartiteurArrièrePlan = RépartiteurTest()
        vue = FausseVue(répartiteurPrincipal)
        modèle = FauxModèle(répartiteurArrièrePlan)
        présentateur = PrésentateurFavoris(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )
    }

    /** Annule les tâches restantes après chaque test. */
    @After
    fun terminer() {
        présentateur.detacherVue()
        exécuterTâches()
    }

    /** Vérifie les données complètes de la carte transmise à la vue. */
    @Test
    fun `étant_donné_un_favori_lorsquon_charge_la_liste_la_vue_reçoit_sa_carte`() {
        modèle.favoris.add(créerArticle())

        présentateur.chargerFavoris()
        exécuterTâches()

        val carteAttendue = ArticleFavoriAffichage(
            identifiant = 1L,
            titre = "Veste",
            prix = 12.0,
            taille = "M",
            quartier = "Verdun",
            prixPrecedent = 15.0,
            baisseDePrix = true,
            photoUri = "photo-veste"
        )
        Assert.assertEquals(listOf(listOf(carteAttendue)), vue.listesAffichées)
        Assert.assertEquals(listOf(false), vue.étatsVides)
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie la liste vide et le message correspondant. */
    @Test
    fun `étant_donné_aucun_favori_lorsquon_charge_la_liste_la_vue_affiche_létat_vide`() {
        présentateur.chargerFavoris()
        exécuterTâches()

        Assert.assertEquals(listOf(emptyList<ArticleFavoriAffichage>()), vue.listesAffichées)
        Assert.assertEquals(listOf(true), vue.étatsVides)
    }

    /** Vérifie que la décision de baisse de prix vient du modèle. */
    @Test
    fun `étant_donné_une_décision_du_modèle_lorsquon_charge_un_favori_la_vue_reçoit_cette_décision`() {
        modèle.favoris.add(créerArticle())
        modèle.baissePrévue = false

        présentateur.chargerFavoris()
        exécuterTâches()

        Assert.assertFalse(vue.listesAffichées.single().single().baisseDePrix)
        Assert.assertEquals(listOf(1L), modèle.baissesDemandées)
    }

    /** Vérifie le passage effectif par les deux répartiteurs injectés. */
    @Test
    fun `étant_donné_un_chargement_lorsquon_avance_les_répartiteurs_le_modèle_puis_la_vue_sont_appelés`() {
        présentateur.chargerFavoris()

        répartiteurPrincipal.exécuterTâches()
        Assert.assertEquals(0, modèle.nombreLectures)
        Assert.assertTrue(vue.listesAffichées.isEmpty())

        répartiteurArrièrePlan.exécuterTâches()
        Assert.assertEquals(1, modèle.nombreLectures)
        Assert.assertTrue(vue.listesAffichées.isEmpty())

        répartiteurPrincipal.exécuterTâches()
        Assert.assertEquals(1, vue.listesAffichées.size)
    }

    /** Vérifie la remontée d’une erreur de lecture sur le répartiteur principal. */
    @Test
    fun `étant_donné_une_erreur_du_modèle_lorsquon_charge_les_favoris_la_vue_est_avertie`() {
        modèle.lectureEnÉchec = true
        présentateur.chargerFavoris()

        répartiteurPrincipal.exécuterTâches()
        répartiteurArrièrePlan.exécuterTâches()
        Assert.assertEquals(0, vue.nombreErreurs)

        répartiteurPrincipal.exécuterTâches()
        Assert.assertEquals(1, vue.nombreErreurs)
        Assert.assertTrue(vue.listesAffichées.isEmpty())
        Assert.assertTrue(vue.étatsVides.isEmpty())
    }

    /** Vérifie l’ouverture du détail avec l’identifiant sélectionné. */
    @Test
    fun `étant_donné_un_article_lorsquon_le_sélectionne_la_vue_ouvre_son_détail`() {
        présentateur.selectionnerArticle(42L)
        Assert.assertTrue(vue.articlesOuverts.isEmpty())

        répartiteurPrincipal.exécuterTâches()

        Assert.assertEquals(listOf(42L), vue.articlesOuverts)
        Assert.assertEquals(0, modèle.nombreLectures)
    }

    /** Vérifie que le retrait précède le rechargement de la liste. */
    @Test
    fun `étant_donné_un_favori_lorsquon_le_retire_la_vue_reçoit_une_liste_vide`() {
        modèle.favoris.add(créerArticle())

        présentateur.retirerFavori(1L)
        exécuterTâches()

        Assert.assertEquals(listOf(1L), modèle.retraitsDemandés)
        Assert.assertEquals(1, modèle.nombreLectures)
        Assert.assertEquals(listOf(emptyList<ArticleFavoriAffichage>()), vue.listesAffichées)
        Assert.assertEquals(listOf(true), vue.étatsVides)
    }

    /** Vérifie le retrait d’un identifiant introuvable dans les favoris. */
    @Test
    fun `étant_donné_un_article_introuvable_lorsquon_le_retire_la_liste_reste_identique`() {
        modèle.favoris.add(créerArticle())

        présentateur.retirerFavori(99L)
        exécuterTâches()

        Assert.assertEquals(listOf(99L), modèle.retraitsDemandés)
        Assert.assertEquals(listOf(1L), vue.listesAffichées.single().map { it.identifiant })
        Assert.assertEquals(listOf(false), vue.étatsVides)
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie qu’un retrait échoué signale l’erreur sans recharger la liste. */
    @Test
    fun `étant_donné_un_retrait_en_erreur_lorsquon_retire_le_favori_la_vue_est_avertie`() {
        modèle.favoris.add(créerArticle())
        modèle.retraitEnÉchec = true

        présentateur.retirerFavori(1L)
        exécuterTâches()

        Assert.assertEquals(1, vue.nombreErreurs)
        Assert.assertEquals(0, modèle.nombreLectures)
        Assert.assertEquals(1, modèle.favoris.size)
        Assert.assertTrue(vue.listesAffichées.isEmpty())
    }

    /** Vérifie qu’un résultat prêt ne peut pas atteindre une vue détachée. */
    @Test
    fun `étant_donné_un_résultat_prêt_lorsquon_détache_la_vue_elle_ne_reçoit_aucun_appel`() {
        présentateur.chargerFavoris()
        répartiteurPrincipal.exécuterTâches()
        répartiteurArrièrePlan.exécuterTâches()
        Assert.assertEquals(1, modèle.nombreLectures)

        présentateur.detacherVue()
        exécuterTâches()

        Assert.assertTrue(vue.listesAffichées.isEmpty())
        Assert.assertTrue(vue.étatsVides.isEmpty())
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie que l’annulation interrompt une lecture suspendue sans erreur affichée. */
    @Test
    fun `étant_donné_une_lecture_en_attente_lorsquon_détache_la_vue_la_lecture_est_annulée`() {
        modèle.attenteLecture = CompletableDeferred()
        présentateur.chargerFavoris()
        exécuterTâches()
        Assert.assertEquals(1, modèle.nombreLectures)
        Assert.assertFalse(modèle.lectureTerminée)

        présentateur.detacherVue()
        exécuterTâches()

        Assert.assertTrue(modèle.lectureTerminée)
        Assert.assertTrue(vue.listesAffichées.isEmpty())
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie qu’un retrait encore en file est annulé avant son exécution. */
    @Test
    fun `étant_donné_un_retrait_en_attente_lorsquon_détache_la_vue_le_modèle_nest_pas_modifié`() {
        modèle.favoris.add(créerArticle())
        présentateur.retirerFavori(1L)
        répartiteurPrincipal.exécuterTâches()

        présentateur.detacherVue()
        exécuterTâches()

        Assert.assertTrue(modèle.retraitsDemandés.isEmpty())
        Assert.assertEquals(1, modèle.favoris.size)
        Assert.assertEquals(0, vue.nombreErreurs)
    }

    /** Vérifie qu’une nouvelle vue peut charger après un détachement. */
    @Test
    fun `étant_donné_une_vue_détachée_lorsquon_attache_une_nouvelle_vue_elle_reçoit_les_favoris`() {
        présentateur.detacherVue()
        val nouvelleVue = FausseVue(répartiteurPrincipal)
        modèle.favoris.add(créerArticle())

        présentateur.attacherVue(nouvelleVue)
        présentateur.chargerFavoris()
        exécuterTâches()

        Assert.assertEquals(listOf(1L), nouvelleVue.listesAffichées.single().map { it.identifiant })
        Assert.assertTrue(vue.listesAffichées.isEmpty())
    }

    /** Vide alternativement les deux files jusqu’à la fin des tâches prêtes. */
    fun exécuterTâches() {
        var nombrePassages = 0
        while (répartiteurPrincipal.aDesTâches() || répartiteurArrièrePlan.aDesTâches()) {
            nombrePassages++
            Assert.assertTrue(nombrePassages <= 100)
            répartiteurPrincipal.exécuterTâches()
            répartiteurArrièrePlan.exécuterTâches()
        }
    }

    /** Crée les données de l’article utilisé dans les scénarios. */
    fun créerArticle(): Article = Article(
        identifiant = 1L,
        titre = "Veste",
        prix = 12.0,
        taille = "M",
        categorie = "Hauts",
        etat = "Bon",
        marque = "Simons",
        genre = "Unisexe",
        description = "Veste bleue",
        vendeur = "Camille",
        quartier = "Verdun",
        largeurCm = 45,
        longueurCm = 60,
        prixLivraison = 5.0,
        prixPrecedent = 15.0,
        photoUri = "photo-veste"
    )

    class RépartiteurTest : CoroutineDispatcher() {
        private val planificateur = TestCoroutineScheduler()
        private val délégué = StandardTestDispatcher(planificateur)
        private var nombreTâches = 0
        var enExécution = false

        /** Planifie la tâche sur le répartiteur contrôlé du test. */
        override fun dispatch(contexte: CoroutineContext, tâche: Runnable) {
            nombreTâches++
            délégué.dispatch(contexte, Runnable {
                nombreTâches--
                enExécution = true
                try {
                    tâche.run()
                } finally {
                    enExécution = false
                }
            })
        }

        /** Indique si des tâches attendent leur exécution. */
        fun aDesTâches(): Boolean = nombreTâches > 0

        /** Exécute les tâches prévues à l’instant courant. */
        fun exécuterTâches() {
            planificateur.runCurrent()
        }
    }

    class FausseVue(private val répartiteurPrincipal: RépartiteurTest) : ContratFavoris.Vue {
        val listesAffichées = mutableListOf<List<ArticleFavoriAffichage>>()
        val étatsVides = mutableListOf<Boolean>()
        val articlesOuverts = mutableListOf<Long>()
        var nombreErreurs = 0

        /** Vérifie le répartiteur et mémorise les cartes reçues. */
        override fun afficherFavoris(articles: List<ArticleFavoriAffichage>) {
            Assert.assertTrue(répartiteurPrincipal.enExécution)
            listesAffichées.add(articles)
        }

        /** Vérifie le répartiteur et mémorise l’état vide reçu. */
        override fun afficherEtatVide(estVide: Boolean) {
            Assert.assertTrue(répartiteurPrincipal.enExécution)
            étatsVides.add(estVide)
        }

        /** Vérifie le répartiteur et mémorise l’identifiant sélectionné. */
        override fun ouvrirDetailArticle(identifiant: Long) {
            Assert.assertTrue(répartiteurPrincipal.enExécution)
            articlesOuverts.add(identifiant)
        }

        /** Vérifie le répartiteur et compte les erreurs signalées. */
        override fun afficherErreurFavoris() {
            Assert.assertTrue(répartiteurPrincipal.enExécution)
            nombreErreurs++
        }
    }

    class FauxModèle(private val répartiteurArrièrePlan: RépartiteurTest) : ModèleFavoris {
        val favoris = mutableListOf<Article>()
        val retraitsDemandés = mutableListOf<Long>()
        val baissesDemandées = mutableListOf<Long>()
        var nombreLectures = 0
        var lectureEnÉchec = false
        var retraitEnÉchec = false
        var baissePrévue = true
        var attenteLecture: CompletableDeferred<Unit>? = null
        var lectureTerminée = false

        /** Vérifie le répartiteur et renvoie la liste ou l’erreur prévue. */
        override suspend fun listerFavoris(): List<Article> {
            Assert.assertSame(
                répartiteurArrièrePlan,
                currentCoroutineContext()[ContinuationInterceptor]
            )
            Assert.assertTrue(répartiteurArrièrePlan.enExécution)
            nombreLectures++
            try {
                attenteLecture?.await()
                if (lectureEnÉchec) {
                    throw IllegalStateException()
                }
                return favoris.toList()
            } finally {
                lectureTerminée = true
            }
        }

        /** Vérifie le répartiteur et retire l’article demandé s’il existe. */
        override suspend fun retirerFavori(identifiant: Long) {
            Assert.assertSame(
                répartiteurArrièrePlan,
                currentCoroutineContext()[ContinuationInterceptor]
            )
            Assert.assertTrue(répartiteurArrièrePlan.enExécution)
            retraitsDemandés.add(identifiant)
            if (retraitEnÉchec) {
                throw IllegalStateException()
            }
            favoris.removeAll { article -> article.identifiant == identifiant }
        }

        /** Signale une vérification métier inattendue dans le Présentateur. */
        override suspend fun estFavori(identifiant: Long): Boolean =
            throw AssertionError()

        /** Signale un basculement inattendu dans les scénarios de retrait. */
        override suspend fun basculerFavori(identifiant: Long): Boolean =
            throw AssertionError()

        /** Fournit la décision de baisse de prix sans la recalculer. */
        override fun aBaisseDePrix(article: Article): Boolean {
            Assert.assertTrue(répartiteurArrièrePlan.enExécution)
            baissesDemandées.add(article.identifiant)
            return baissePrévue
        }
    }
}
