package ca.videgrenier.présentation.détails

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.ModèleArticleDétail
import ca.videgrenier.présentation.modèle.ModèleDétail
import ca.videgrenier.présentation.modèle.ModèleFavoris
import ca.videgrenier.présentation.modèle.ModèlePanier
import ca.videgrenier.présentation.modèle.RésultatArticle
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.CoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
class PrésentateurDétailTests {

    /**
     * Vérifie que l'article trouvé est transmis à la vue.
     */
    @Test
    fun `étant donné un article existant lorsque le détail démarre alors la vue affiche l'article`() =
        runTest {
            val contexte = créerContexte()

            contexte.présentateur.demarrer()
            contexte.exécuterTâches()

            assertEquals(
                listOf(42L),
                contexte.modèleDétail.identifiantsDemandés
            )
            assertEquals(1, contexte.vue.articlesAffichés.size)
            assertEquals(
                "T-shirt côtelé",
                contexte.vue.articlesAffichés.single().titre
            )
            assertFalse(
                contexte.vue.articlesAffichés.single().estFavori
            )
            assertFalse(
                contexte.vue.articlesAffichés.single().estDansPanier
            )
            assertTrue(contexte.vue.messagesAffichés.isEmpty())

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie qu'un article introuvable affiche un message et ferme l'écran.
     */
    @Test
    fun `étant donné un article introuvable lorsque le détail démarre alors la vue affiche une erreur et ferme l'écran`() =
        runTest {
            val contexte = créerContexte()
            contexte.modèleDétail.résultat = RésultatArticle.Introuvable

            contexte.présentateur.demarrer()
            contexte.exécuterTâches()

            assertEquals(
                listOf("Article introuvable"),
                contexte.vue.messagesAffichés
            )
            assertEquals(1, contexte.vue.nombreFermetures)
            assertTrue(contexte.vue.articlesAffichés.isEmpty())
            assertEquals(
                listOf(42L),
                contexte.modèleDétail.identifiantsDemandés
            )

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie que le bouton ajoute puis retire l'article du panier sans afficher de message.
     */
    @Test
    fun `étant donné un article chargé lorsque le bouton du panier est basculé alors l'article est ajouté puis retiré`() =
        runTest {
            val contexte = créerContexte()

            contexte.présentateur.demarrer()
            contexte.exécuterTâches()

            assertFalse(
                contexte.vue.articlesAffichés.last().estDansPanier
            )

            contexte.présentateur.basculerPanier()
            contexte.exécuterTâches()

            assertEquals(
                listOf(42L),
                contexte.modèlePanier.identifiantsAjoutés
            )
            assertTrue(
                contexte.vue.articlesAffichés.last().estDansPanier
            )
            assertTrue(contexte.vue.messagesAffichés.isEmpty())

            contexte.présentateur.basculerPanier()
            contexte.exécuterTâches()

            assertEquals(
                listOf(42L),
                contexte.modèlePanier.identifiantsRetirés
            )
            assertFalse(
                contexte.vue.articlesAffichés.last().estDansPanier
            )
            assertTrue(contexte.vue.messagesAffichés.isEmpty())

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie que le basculement du favori actualise l'état affiché.
     */
    @Test
    fun `étant donné un article non favori lorsque le favori est basculé alors la vue reçoit le nouvel état`() =
        runTest {
            val contexte = créerContexte()

            contexte.présentateur.demarrer()
            contexte.exécuterTâches()

            contexte.présentateur.basculerFavori()
            contexte.exécuterTâches()

            assertEquals(
                listOf(42L),
                contexte.modèleFavoris.identifiantsBasculés
            )
            assertEquals(2, contexte.vue.articlesAffichés.size)
            assertFalse(
                contexte.vue.articlesAffichés.first().estFavori
            )
            assertTrue(
                contexte.vue.articlesAffichés.last().estFavori
            )
            assertEquals(
                "Retirer des favoris",
                contexte.vue.articlesAffichés.last().libelléFavori
            )

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie que le courriel du vendeur et le titre sont transmis à la vue.
     */
    @Test
    fun `étant donné un article existant lorsque le vendeur est contacté alors la vue reçoit son courriel et le titre`() =
        runTest {
            val contexte = créerContexte()

            contexte.présentateur.demarrer()
            contexte.exécuterTâches()
            contexte.vue.courrielsOuverts.clear()

            contexte.présentateur.contacterVendeur()
            contexte.exécuterTâches()

            assertEquals(
                listOf("vendeur@example.com" to "T-shirt côtelé"),
                contexte.vue.courrielsOuverts
            )
            assertEquals(
                listOf(42L, 42L),
                contexte.modèleDétail.identifiantsDemandés
            )

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie que les accès au modèle et les appels à la vue utilisent leurs répartiteurs respectifs.
     */
    @Test
    fun `étant donné deux répartiteurs lorsque le détail démarre alors le modèle passe en arrière-plan puis la vue reçoit le résultat`() =
        runTest {
            val contexte = créerContexte()

            contexte.présentateur.demarrer()

            contexte.répartiteurPrincipal.exécuterTâches()
            assertTrue(contexte.modèleDétail.identifiantsDemandés.isEmpty())
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.répartiteurArrièrePlan.exécuterTâches()
            assertEquals(
                listOf(42L),
                contexte.modèleDétail.identifiantsDemandés
            )
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.répartiteurPrincipal.exécuterTâches()
            assertTrue(contexte.modèleFavoris.identifiantsLus.isEmpty())
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.répartiteurArrièrePlan.exécuterTâches()
            assertEquals(
                listOf(42L),
                contexte.modèleFavoris.identifiantsLus
            )
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.répartiteurPrincipal.exécuterTâches()
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.répartiteurArrièrePlan.exécuterTâches()
            assertEquals(
                listOf(42L),
                contexte.modèlePanier.identifiantsLus
            )
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.répartiteurPrincipal.exécuterTâches()
            assertEquals(1, contexte.vue.articlesAffichés.size)

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie qu'un chargement suspendu est annulé quand la vue est détachée.
     */
    @Test
    fun `étant donné un chargement suspendu lorsque la vue est détachée alors aucun résultat ne lui est transmis`() =
        runTest {
            val contexte = créerContexte()
            contexte.modèleDétail.attenteArticle = CompletableDeferred()

            contexte.présentateur.demarrer()
            contexte.répartiteurPrincipal.exécuterTâches()
            contexte.répartiteurArrièrePlan.exécuterTâches()

            assertEquals(
                listOf(42L),
                contexte.modèleDétail.identifiantsDemandés
            )
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.présentateur.détacherVue()
            contexte.exécuterTâches()

            assertTrue(contexte.vue.articlesAffichés.isEmpty())
            assertTrue(contexte.vue.messagesAffichés.isEmpty())
            assertEquals(0, contexte.vue.nombreFermetures)
            assertTrue(contexte.modèleDétail.lectureTerminée)
        }

    /**
     * Crée les doubles et le présentateur pour un scénario de test.
     */
    private fun créerContexte(): ContexteTest {
        val répartiteurPrincipal = RépartiteurTest()
        val répartiteurArrièrePlan = RépartiteurTest()
        val article = créerArticle()
        val vue = FausseVue(
            répartiteurPrincipal = répartiteurPrincipal,
            identifiantArticle = article.identifiant
        )
        val modèleDétail = FauxModèleDétail(
            répartiteurArrièrePlan = répartiteurArrièrePlan,
            article = article
        )
        val modèleFavoris = FauxModèleFavoris(
            répartiteurArrièrePlan = répartiteurArrièrePlan
        )
        val modèlePanier = FauxModèlePanier(
            répartiteurArrièrePlan = répartiteurArrièrePlan,
            article = article
        )
        val présentateur = PrésentateurDétail(
            vue = vue,
            modèleDétail = modèleDétail,
            modèleFavoris = modèleFavoris,
            modèlePanier = modèlePanier,
            répartiteurPrincipal = répartiteurPrincipal,
            répartiteurArrièrePlan = répartiteurArrièrePlan,
            messageArticleIntrouvable = "Article introuvable",
            formatAttributs = "%1\$s | %2\$s | %3\$s | %4\$s",
            formatDimensions = "%1\$d x %2\$d",
            formatLivraison = "%1\$s | %2\$s",
            formatVendeur = "%1\$s",
            texteRetirerFavori = "Retirer des favoris",
            texteAjouterFavori = "Ajouter aux favoris",
            formatPrix = "%1$.2f dollars"
        )

        présentateur.attacherVue(vue)

        return ContexteTest(
            présentateur = présentateur,
            vue = vue,
            modèleDétail = modèleDétail,
            modèleFavoris = modèleFavoris,
            modèlePanier = modèlePanier,
            répartiteurPrincipal = répartiteurPrincipal,
            répartiteurArrièrePlan = répartiteurArrièrePlan
        )
    }

    /**
     * Crée l'article utilisé par les scénarios de test.
     */
    private fun créerArticle(): Article =
        Article(
            identifiant = 42L,
            titre = "T-shirt côtelé",
            prix = 12.0,
            taille = "S",
            catégorie = "Hauts",
            état = "Très bon",
            marque = "Simons",
            genre = "Femme",
            description = "T-shirt blanc",
            vendeur = "Camille",
            quartier = "Rosemont",
            largeurCm = 45,
            longueurCm = 60,
            prixLivraison = 5.0,
            courrielVendeur = "vendeur@example.com"
        )

    private data class ContexteTest(
        val présentateur: PrésentateurDétail,
        val vue: FausseVue,
        val modèleDétail: FauxModèleDétail,
        val modèleFavoris: FauxModèleFavoris,
        val modèlePanier: FauxModèlePanier,
        val répartiteurPrincipal: RépartiteurTest,
        val répartiteurArrièrePlan: RépartiteurTest
    ) {

        /**
         * Exécute alternativement les tâches des deux répartiteurs contrôlés.
         */
        fun exécuterTâches() {
            var nombrePassages = 0

            while (
                répartiteurPrincipal.aDesTâches() ||
                répartiteurArrièrePlan.aDesTâches()
            ) {
                nombrePassages++
                assertTrue(nombrePassages <= 100)
                répartiteurPrincipal.exécuterTâches()
                répartiteurArrièrePlan.exécuterTâches()
            }
        }
    }

    private class FausseVue(
        private val répartiteurPrincipal: RépartiteurTest,
        private val identifiantArticle: Long
    ) : ContratDétail.Vue {

        val articlesAffichés = mutableListOf<ModèleArticleDétail>()
        val messagesAffichés = mutableListOf<String>()
        val courrielsOuverts = mutableListOf<Pair<String, String>>()
        var nombreFermetures = 0

        /**
         * Retourne l'identifiant prévu pour le scénario.
         */
        override fun obtenirIdentifiantArticleDemande(): Long =
            identifiantArticle

        /**
         * Enregistre l'article reçu sur le répartiteur principal.
         */
        override fun afficherArticle(article: ModèleArticleDétail) {
            assertTrue(répartiteurPrincipal.enExécution)
            articlesAffichés.add(article)
        }

        /**
         * Enregistre le message reçu sur le répartiteur principal.
         */
        override fun afficherMessage(message: String) {
            assertTrue(répartiteurPrincipal.enExécution)
            messagesAffichés.add(message)
        }

        /**
         * Enregistre le courriel reçu sur le répartiteur principal.
         */
        override fun ouvrirCourrielVendeur(
            courriel: String,
            titreArticle: String
        ) {
            assertTrue(répartiteurPrincipal.enExécution)
            courrielsOuverts.add(courriel to titreArticle)
        }

        /**
         * Enregistre la fermeture demandée sur le répartiteur principal.
         */
        override fun fermerÉcran() {
            assertTrue(répartiteurPrincipal.enExécution)
            nombreFermetures++
        }
    }

    private class FauxModèleDétail(
        private val répartiteurArrièrePlan: RépartiteurTest,
        private val article: Article
    ) : ModèleDétail {

        val identifiantsDemandés = mutableListOf<Long>()
        var résultat: RésultatArticle = RésultatArticle.Trouve(article)
        var attenteArticle: CompletableDeferred<Unit>? = null
        var lectureTerminée = false

        /**
         * Retourne le résultat prévu et vérifie le répartiteur arrière-plan.
         */
        override suspend fun obtenirArticle(
            identifiant: Long
        ): RésultatArticle {
            vérifierRépartiteurArrièrePlan()
            identifiantsDemandés.add(identifiant)

            try {
                attenteArticle?.await()
                return résultat
            } finally {
                lectureTerminée = true
            }
        }

        /**
         * Signale qu'une vérification du favori ne devrait pas utiliser ce modèle.
         */
        override suspend fun estFavori(identifiant: Long): Boolean =
            throw AssertionError("Le Présentateur doit utiliser ModèleFavoris.")

        /**
         * Signale qu'un basculement de favori ne devrait pas utiliser ce modèle.
         */
        override suspend fun basculerFavori(identifiant: Long): Boolean =
            throw AssertionError("Le Présentateur doit utiliser ModèleFavoris.")

        /**
         * Signale qu'un ajout au panier ne devrait pas utiliser ce modèle.
         */
        override suspend fun ajouterAuPanier(identifiant: Long) {
            throw AssertionError("Le Présentateur doit utiliser ModèlePanier.")
        }

        /**
         * Vérifie que l'appel au modèle se déroule en arrière-plan.
         */
        private suspend fun vérifierRépartiteurArrièrePlan() {
            assertSame(
                répartiteurArrièrePlan,
                currentCoroutineContext()[ContinuationInterceptor]
            )
            assertTrue(répartiteurArrièrePlan.enExécution)
        }
    }

    private class FauxModèleFavoris(
        private val répartiteurArrièrePlan: RépartiteurTest
    ) : ModèleFavoris {

        val identifiantsLus = mutableListOf<Long>()
        val identifiantsBasculés = mutableListOf<Long>()
        private val identifiantsFavoris = mutableSetOf<Long>()

        /**
         * Indique si l'article figure dans les favoris.
         */
        override suspend fun estFavori(identifiant: Long): Boolean {
            vérifierRépartiteurArrièrePlan()
            identifiantsLus.add(identifiant)
            return identifiant in identifiantsFavoris
        }

        /**
         * Bascule le favori et retourne son nouvel état.
         */
        override suspend fun basculerFavori(identifiant: Long): Boolean {
            vérifierRépartiteurArrièrePlan()
            identifiantsBasculés.add(identifiant)

            if (identifiant in identifiantsFavoris) {
                identifiantsFavoris.remove(identifiant)
            } else {
                identifiantsFavoris.add(identifiant)
            }

            return identifiant in identifiantsFavoris
        }

        /**
         * Signale qu'une liste de favoris ne devrait pas être demandée.
         */
        override suspend fun listerFavoris(): List<Article> =
            throw AssertionError("La liste des favoris ne devrait pas être demandée.")

        /**
         * Signale qu'un retrait direct ne devrait pas être demandé.
         */
        override suspend fun retirerFavori(identifiant: Long) {
            throw AssertionError("Le retrait direct ne devrait pas être demandé.")
        }

        /**
         * Signale qu'un calcul de baisse de prix ne devrait pas être demandé.
         */
        override fun aBaisseDePrix(article: Article): Boolean =
            throw AssertionError("Le calcul de baisse de prix ne devrait pas être demandé.")

        /**
         * Vérifie que l'appel au modèle se déroule en arrière-plan.
         */
        private suspend fun vérifierRépartiteurArrièrePlan() {
            assertSame(
                répartiteurArrièrePlan,
                currentCoroutineContext()[ContinuationInterceptor]
            )
            assertTrue(répartiteurArrièrePlan.enExécution)
        }
    }

    private class FauxModèlePanier(
        private val répartiteurArrièrePlan: RépartiteurTest,
        private val article: Article
    ) : ModèlePanier {

        val identifiantsAjoutés = mutableListOf<Long>()
        val identifiantsRetirés = mutableListOf<Long>()
        val identifiantsLus = mutableListOf<Long>()
        private val articlesDansPanier = mutableListOf<Article>()

        /**
         * Ajoute l'article au faux panier.
         */
        override suspend fun ajouterAuPanier(identifiant: Long) {
            vérifierRépartiteurArrièrePlan()
            identifiantsAjoutés.add(identifiant)

            if (article.identifiant == identifiant) {
                articlesDansPanier.add(article)
            }
        }

        /**
         * Retire l'article du faux panier.
         */
        override suspend fun retirerDuPanier(identifiant: Long) {
            vérifierRépartiteurArrièrePlan()
            identifiantsRetirés.add(identifiant)
            articlesDansPanier.removeAll {
                it.identifiant == identifiant
            }
        }

        /**
         * Retourne le contenu du faux panier.
         */
        override suspend fun listerPanier(): List<Article> {
            vérifierRépartiteurArrièrePlan()
            identifiantsLus.add(article.identifiant)
            return articlesDansPanier.toList()
        }

        /**
         * Signale qu'un calcul de total ne devrait pas être demandé.
         */
        override suspend fun calculerTotal(): Double =
            throw AssertionError("Le total du panier ne devrait pas être demandé.")

        /**
         * Vérifie que l'appel au modèle se déroule en arrière-plan.
         */
        private suspend fun vérifierRépartiteurArrièrePlan() {
            assertSame(
                répartiteurArrièrePlan,
                currentCoroutineContext()[ContinuationInterceptor]
            )
            assertTrue(répartiteurArrièrePlan.enExécution)
        }
    }

    private class RépartiteurTest : CoroutineDispatcher() {

        private val ordonnanceur = TestCoroutineScheduler()
        private val répartiteurDélégué =
            StandardTestDispatcher(ordonnanceur)
        private var nombreTâches = 0
        var enExécution = false

        /**
         * Place la tâche dans l'ordonnanceur contrôlé.
         */
        override fun dispatch(
            contexte: CoroutineContext,
            tâche: Runnable
        ) {
            nombreTâches++

            répartiteurDélégué.dispatch(
                contexte,
                Runnable {
                    nombreTâches--
                    enExécution = true

                    try {
                        tâche.run()
                    } finally {
                        enExécution = false
                    }
                }
            )
        }

        /**
         * Indique si des tâches attendent leur exécution.
         */
        fun aDesTâches(): Boolean =
            nombreTâches > 0

        /**
         * Exécute les tâches prévues sur ce répartiteur.
         */
        fun exécuterTâches() {
            ordonnanceur.runCurrent()
        }
    }
}