package ca.videgrenier.présentation.détails

import ca.videgrenier.R
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.domaine.entité.Article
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.CoroutineContext
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.présentation.modèle.ModèleDétailAffichage

@OptIn(ExperimentalCoroutinesApi::class)
class PrésentateurDétailTests {

    /**
     * Vérifie que l'article trouvé est transmis à la vue.
     */
    @Test
    fun `étant donné un article existant lorsque le détail démarre alors la vue affiche l'article`() =
        runTest {
            val contexte = créerContexte()

            contexte.présentateur.traiterDémarrage()
            contexte.exécuterTâches()

            assertEquals(1, contexte.modèleDétail.nombreLectures)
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
            assertNull(
                contexte.vue.articlesAffichés.single().ancienPrix
            )
            assertTrue(contexte.vue.messagesAffichés.isEmpty())

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie que les cinq caractéristiques de l'article sont transmises à la vue.
     */
    @Test
    fun `étant donné un article avec ses caractéristiques lorsque le détail démarre alors la vue reçoit toutes les caractéristiques`() =
        runTest {
            val contexte = créerContexte()

            contexte.présentateur.traiterDémarrage()
            contexte.exécuterTâches()

            val détail = contexte.vue.articlesAffichés.single()

            assertEquals("Simons", détail.marque)
            assertEquals(État.TRÈS_BON, détail.état)
            assertEquals(Taille.S, détail.taille)
            assertEquals(Catégorie.HAUTS, détail.catégorie)
            assertEquals(Genre.FEMME, détail.genre)

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie que l'ancien prix est formaté et transmis à la vue quand le modèle signale une baisse de prix.
     */
    @Test
    fun `étant donné un article en baisse de prix lorsque le détail démarre alors la vue reçoit l'ancien prix formaté`() =
        runTest {
            val contexte = créerContexte(
                article = créerArticle(prixPrécédent = 3500L),
                baisseDePrix = true
            )

            contexte.présentateur.traiterDémarrage()
            contexte.exécuterTâches()

            val détail = contexte.vue.articlesAffichés.single()
            assertEquals(formaterMontant(1200L), détail.prix)
            assertEquals(formaterMontant(3500L), détail.ancienPrix)
            assertEquals(
                listOf("T-shirt côtelé"),
                contexte.modèleFavoris.titresBaisseVérifiés
            )

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie que le Présentateur suit la décision du modèle : sans baisse, aucun ancien prix n'est transmis.
     */
    @Test
    fun `étant donné un article sans baisse de prix selon le modèle lorsque le détail démarre alors la vue ne reçoit pas d'ancien prix`() =
        runTest {
            val contexte = créerContexte(
                article = créerArticle(prixPrécédent = 3500L),
                baisseDePrix = false
            )

            contexte.présentateur.traiterDémarrage()
            contexte.exécuterTâches()

            assertNull(contexte.vue.articlesAffichés.single().ancienPrix)
            assertEquals(
                listOf("T-shirt côtelé"),
                contexte.modèleFavoris.titresBaisseVérifiés
            )

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie qu'une baisse de prix sans prix précédent ne provoque ni erreur ni ancien prix.
     */
    @Test
    fun `étant donné une baisse de prix sans prix précédent lorsque le détail démarre alors la vue ne reçoit pas d'ancien prix`() =
        runTest {
            val contexte = créerContexte(
                article = créerArticle(prixPrécédent = null),
                baisseDePrix = true
            )

            contexte.présentateur.traiterDémarrage()
            contexte.exécuterTâches()

            assertEquals(1, contexte.vue.articlesAffichés.size)
            assertNull(contexte.vue.articlesAffichés.single().ancienPrix)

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

            contexte.présentateur.traiterDémarrage()
            contexte.exécuterTâches()

            assertEquals(
                listOf("Article introuvable"),
                contexte.vue.messagesAffichés
            )
            assertEquals(1, contexte.vue.nombreFermetures)
            assertTrue(contexte.vue.articlesAffichés.isEmpty())
            assertEquals(1, contexte.modèleDétail.nombreLectures)

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie que le bouton ajoute puis retire l'article du panier sans afficher de message.
     */
    @Test
    fun `étant donné un article chargé lorsque le bouton du panier est basculé alors l'article est ajouté puis retiré`() =
        runTest {
            val contexte = créerContexte()

            contexte.présentateur.traiterDémarrage()
            contexte.exécuterTâches()

            assertFalse(
                contexte.vue.articlesAffichés.last().estDansPanier
            )

            contexte.présentateur.traiterBasculementPanier()
            contexte.exécuterTâches()

            assertEquals(listOf("T-shirt côtelé"), contexte.modèlePanier.titresAjoutés)
            assertTrue(
                contexte.vue.articlesAffichés.last().estDansPanier
            )
            assertTrue(contexte.vue.messagesAffichés.isEmpty())

            contexte.présentateur.traiterBasculementPanier()
            contexte.exécuterTâches()

            assertEquals(listOf("T-shirt côtelé"), contexte.modèlePanier.titresRetirés)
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

            contexte.présentateur.traiterDémarrage()
            contexte.exécuterTâches()

            contexte.présentateur.traiterBasculementFavori()
            contexte.exécuterTâches()

            assertEquals(listOf("T-shirt côtelé"), contexte.modèleFavoris.titresBasculés)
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

            contexte.présentateur.traiterDémarrage()
            contexte.exécuterTâches()
            contexte.vue.courrielsOuverts.clear()

            contexte.présentateur.traiterContactVendeur()
            contexte.exécuterTâches()

            assertEquals(
                listOf("vendeur@example.com" to "T-shirt côtelé"),
                contexte.vue.courrielsOuverts
            )
            assertEquals(2, contexte.modèleDétail.nombreLectures)

            contexte.présentateur.détacherVue()
        }

    /**
     * Vérifie que les accès au modèle et les appels à la vue utilisent leurs répartiteurs respectifs.
     */
    @Test
    fun `étant donné deux répartiteurs lorsque le détail démarre alors le modèle passe en arrière-plan puis la vue reçoit le résultat`() =
        runTest {
            val contexte = créerContexte()

            contexte.présentateur.traiterDémarrage()

            contexte.répartiteurPrincipal.exécuterTâches()
            assertEquals(0, contexte.modèleDétail.nombreLectures)
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.répartiteurArrièrePlan.exécuterTâches()
            assertEquals(1, contexte.modèleDétail.nombreLectures)
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.répartiteurPrincipal.exécuterTâches()
            assertTrue(contexte.modèleFavoris.titresLus.isEmpty())
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.répartiteurArrièrePlan.exécuterTâches()
            assertEquals(listOf("T-shirt côtelé"), contexte.modèleFavoris.titresLus)
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.répartiteurPrincipal.exécuterTâches()
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.répartiteurArrièrePlan.exécuterTâches()
            assertEquals(1, contexte.modèlePanier.nombreLectures)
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

            contexte.présentateur.traiterDémarrage()
            contexte.répartiteurPrincipal.exécuterTâches()
            contexte.répartiteurArrièrePlan.exécuterTâches()

            assertEquals(1, contexte.modèleDétail.nombreLectures)
            assertTrue(contexte.vue.articlesAffichés.isEmpty())

            contexte.présentateur.détacherVue()
            contexte.exécuterTâches()

            assertTrue(contexte.vue.articlesAffichés.isEmpty())
            assertTrue(contexte.vue.messagesAffichés.isEmpty())
            assertEquals(0, contexte.vue.nombreFermetures)
            assertTrue(contexte.modèleDétail.lectureTerminée)
        }

    /** Vérifie le libellé affiché lorsque le chargement échoue avec ServeurInaccessible. */
    @Test
    public fun erreurServeurInaccessibleAfficheLeMessageCorrespondant() = runTest {
        val contexte = créerContexte()
        contexte.modèleDétail.erreur = ErreurDonnées.ServeurInaccessible()

        contexte.présentateur.traiterDémarrage()
        contexte.exécuterTâches()

        assertEquals(listOf(R.string.erreur_serveur_inaccessible), contexte.vue.messagesErreur)
        assertTrue(contexte.vue.articlesAffichés.isEmpty())
        contexte.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché lorsque le chargement échoue avec NonAuthentifié. */
    @Test
    public fun erreurNonAuthentifiéAfficheLeMessageCorrespondant() = runTest {
        val contexte = créerContexte()
        contexte.modèleDétail.erreur = ErreurDonnées.NonAuthentifié()

        contexte.présentateur.traiterDémarrage()
        contexte.exécuterTâches()

        assertEquals(listOf(R.string.erreur_non_authentifie), contexte.vue.messagesErreur)
        assertTrue(contexte.vue.articlesAffichés.isEmpty())
        contexte.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché lorsque le chargement échoue avec Introuvable. */
    @Test
    public fun erreurIntrouvableAfficheLeMessageCorrespondant() = runTest {
        val contexte = créerContexte()
        contexte.modèleDétail.erreur = ErreurDonnées.Introuvable()

        contexte.présentateur.traiterDémarrage()
        contexte.exécuterTâches()

        assertEquals(listOf(R.string.erreur_introuvable), contexte.vue.messagesErreur)
        assertTrue(contexte.vue.articlesAffichés.isEmpty())
        contexte.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché lorsque le chargement échoue avec DonnéeInvalide. */
    @Test
    public fun erreurDonnéeInvalideAfficheLeMessageCorrespondant() = runTest {
        val contexte = créerContexte()
        contexte.modèleDétail.erreur = ErreurDonnées.DonnéeInvalide()

        contexte.présentateur.traiterDémarrage()
        contexte.exécuterTâches()

        assertEquals(listOf(R.string.erreur_donnee_invalide), contexte.vue.messagesErreur)
        assertTrue(contexte.vue.articlesAffichés.isEmpty())
        contexte.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché lorsque le chargement échoue avec Conflit. */
    @Test
    public fun erreurConflitAfficheLeMessageCorrespondant() = runTest {
        val contexte = créerContexte()
        contexte.modèleDétail.erreur = ErreurDonnées.Conflit()

        contexte.présentateur.traiterDémarrage()
        contexte.exécuterTâches()

        assertEquals(listOf(R.string.erreur_conflit), contexte.vue.messagesErreur)
        assertTrue(contexte.vue.articlesAffichés.isEmpty())
        contexte.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché lorsque le chargement échoue avec Imprévue. */
    @Test
    public fun erreurImprévueAfficheLeMessageCorrespondant() = runTest {
        val contexte = créerContexte()
        contexte.modèleDétail.erreur = ErreurDonnées.Imprévue()

        contexte.présentateur.traiterDémarrage()
        contexte.exécuterTâches()

        assertEquals(listOf(R.string.erreur_imprevue), contexte.vue.messagesErreur)
        assertTrue(contexte.vue.articlesAffichés.isEmpty())
        contexte.présentateur.détacherVue()
    }

    /**
     * Vérifie que la vue affiche le message correspondant lorsque
     * le basculement du favori échoue et que son état reste inchangé.
     */
    @Test
    public fun `étant donné une erreur lorsque le favori est basculé alors la vue affiche le message correspondant`() = runTest {
        val contexte = créerContexte()

        contexte.présentateur.traiterDémarrage()
        contexte.exécuterTâches()

        contexte.modèleFavoris.erreur =
            ErreurDonnées.ServeurInaccessible()

        contexte.présentateur.traiterBasculementFavori()
        contexte.exécuterTâches()

        assertEquals(
            listOf(R.string.erreur_serveur_inaccessible),
            contexte.vue.messagesErreur
        )

        assertTrue(contexte.modèleFavoris.titresBasculés.isEmpty())
        assertEquals(1, contexte.vue.articlesAffichés.size)
        assertFalse(contexte.vue.articlesAffichés.last().estFavori)

        contexte.présentateur.détacherVue()
    }

    /**
     * Vérifie que la vue affiche le message correspondant lorsque
     * l'ajout au panier échoue et que son état reste inchangé.
     */
    @Test
    public fun `étant donné une erreur lorsque le panier est basculé alors la vue affiche le message correspondant`() = runTest {
        val contexte = créerContexte()

        contexte.présentateur.traiterDémarrage()
        contexte.exécuterTâches()

        contexte.modèlePanier.erreur =
            ErreurDonnées.ServeurInaccessible()

        contexte.présentateur.traiterBasculementPanier()
        contexte.exécuterTâches()

        assertEquals(
            listOf(R.string.erreur_serveur_inaccessible),
            contexte.vue.messagesErreur
        )

        assertTrue(contexte.modèlePanier.titresAjoutés.isEmpty())
        assertEquals(1, contexte.vue.articlesAffichés.size)
        assertFalse(contexte.vue.articlesAffichés.last().estDansPanier)

        contexte.présentateur.détacherVue()
    }

    /**
     * Vérifie que la vue affiche le message correspondant lorsque
     * la récupération du courriel du vendeur échoue.
     */
    @Test
    public fun `étant donné une erreur lorsque le vendeur est contacté alors la vue affiche le message correspondant`() = runTest {
        val contexte = créerContexte()

        contexte.présentateur.traiterDémarrage()
        contexte.exécuterTâches()

        contexte.modèleDétail.erreur =
            ErreurDonnées.ServeurInaccessible()

        contexte.présentateur.traiterContactVendeur()
        contexte.exécuterTâches()

        assertEquals(
            listOf(R.string.erreur_serveur_inaccessible),
            contexte.vue.messagesErreur
        )

        assertTrue(contexte.vue.courrielsOuverts.isEmpty())
        assertEquals(1, contexte.vue.articlesAffichés.size)

        contexte.présentateur.détacherVue()
    }

    /**
     * Crée les doubles et le présentateur pour un scénario de test.
     */
    private fun créerContexte(
        article: Article = créerArticle(),
        baisseDePrix: Boolean = false
    ): ContexteTest {
        val répartiteurPrincipal = RépartiteurTest()
        val répartiteurArrièrePlan = RépartiteurTest()
        val vue = FausseVue(
            répartiteurPrincipal = répartiteurPrincipal
        )
        val modèleDétail = FauxModèleDétail(
            répartiteurArrièrePlan = répartiteurArrièrePlan,
            article = article
        )
        val modèleFavoris = FauxModèleFavoris(
            répartiteurArrièrePlan = répartiteurArrièrePlan,
            baisseDePrix = baisseDePrix
        )
        val modèlePanier = FauxModèlePanier(
            répartiteurArrièrePlan = répartiteurArrièrePlan
        )
        val présentateur = PrésentateurDétail(
            vue = vue,
            modèleDétail = modèleDétail,
            modèleFavoris = modèleFavoris,
            modèlePanier = modèlePanier,
            répartiteurPrincipal = répartiteurPrincipal,
            répartiteurArrièrePlan = répartiteurArrièrePlan,
            messageArticleIntrouvable = "Article introuvable",
            formatDimensions = "%1\$d x %2\$d",
            formatLivraison = "%1\$s | %2\$s",
            formatVendeur = "%1\$s",
            texteRetirerFavori = "Retirer des favoris",
            texteAjouterFavori = "Ajouter aux favoris",
            formatPrix = FORMAT_PRIX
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
     * Crée l'article utilisé par les scénarios de test, avec un prix précédent facultatif.
     */
    private fun créerArticle(prixPrécédent: Long? = null): Article =
        Article(
            titre = "T-shirt côtelé",
            prix = 1200L,
            taille = Taille.S,
            catégorie = Catégorie.HAUTS,
            état = État.TRÈS_BON,
            marque = "Simons",
            genre = Genre.FEMME,
            description = "T-shirt blanc",
            vendeur = "Camille",
            quartier = "Rosemont",
            largeurCm = 45,
            longueurCm = 60,
            prixLivraison = 500L,
            prixPrécédent = prixPrécédent,
            courrielVendeur = "vendeur@example.com"
        )

    /**
     * Formate un montant comme le Présentateur, selon la langue de l'ordinateur qui exécute les tests.
     */
    private fun formaterMontant(montant: Long): String =
        String.format(Locale.getDefault(), FORMAT_PRIX, java.math.BigDecimal.valueOf(montant, 2))

    private companion object {
        const val FORMAT_PRIX = "%1\$.2f dollars"
    }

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
        private val répartiteurPrincipal: RépartiteurTest
    ) : ContratDétail.Vue {

        val articlesAffichés = mutableListOf<ModèleDétailAffichage>()
        val messagesAffichés = mutableListOf<String>()
        val courrielsOuverts = mutableListOf<Pair<String, String>>()
        var nombreFermetures = 0

        /** Messages d'erreur reçus, pour vérifier ce que la vue a affiché. */
        val messagesErreur = mutableListOf<Int>()

        override fun afficherMessageErreur(message: Int) {
            messagesErreur.add(message)
        }

        /**
         * Enregistre l'article reçu sur le répartiteur principal.
         */
        override fun afficherArticle(article: ModèleDétailAffichage) {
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

        var erreur: ErreurDonnées? = null
        var nombreLectures = 0
        var résultat: RésultatArticle = RésultatArticle.Trouve(article)
        var attenteArticle: CompletableDeferred<Unit>? = null
        var lectureTerminée = false

        /**
         * Retourne le résultat prévu et vérifie le répartiteur arrière-plan.
         */
        override suspend fun obtenirArticle(): RésultatArticle {
            vérifierRépartiteurArrièrePlan()
            nombreLectures++

            try {
                attenteArticle?.await()
                erreur?.let { erreurPrévue -> throw erreurPrévue }
                return résultat
            } finally {
                lectureTerminée = true
            }
        }

        /**
         * Signale qu'un choix d'article ne devrait pas venir de l'écran de détail.
         */
        override fun sélectionnerArticle(article: Article) {
            throw AssertionError("Le détail ne choisit pas d'article.")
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
        private val répartiteurArrièrePlan: RépartiteurTest,
        private val baisseDePrix: Boolean
    ) : ModèleFavoris {

        val titresLus = mutableListOf<String>()
        val titresBasculés = mutableListOf<String>()
        var erreur: ErreurDonnées? = null
        val titresBaisseVérifiés = mutableListOf<String>()
        private val favoris = mutableSetOf<Article>()

        /**
         * Indique si l'article figure dans les favoris.
         */
        override suspend fun estFavori(article: Article): Boolean {
            vérifierRépartiteurArrièrePlan()
            titresLus.add(article.titre)
            return article in favoris
        }

        /**
         * Bascule le favori et retourne son nouvel état.
         */
        override suspend fun basculerFavori(article: Article): Boolean {
            vérifierRépartiteurArrièrePlan()
            erreur?.let { erreurReçue -> throw erreurReçue }
            titresBasculés.add(article.titre)

            if (article in favoris) {
                favoris.remove(article)
            } else {
                favoris.add(article)
            }

            return article in favoris
        }

        /**
         * Signale qu'une liste de favoris ne devrait pas être demandée.
         */
        override suspend fun listerFavoris(): List<Article> =
            throw AssertionError("La liste des favoris ne devrait pas être demandée.")

        /**
         * Signale qu'un retrait direct ne devrait pas être demandé.
         */
        override suspend fun retirerFavori(article: Article) {
            throw AssertionError("Le retrait direct ne devrait pas être demandé.")
        }

        /**
         * Note l'article vérifié et retourne la décision prévue pour le scénario.
         */
        override fun aBaisseDePrix(article: Article): Boolean {
            titresBaisseVérifiés.add(article.titre)
            return baisseDePrix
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

    private class FauxModèlePanier(
        private val répartiteurArrièrePlan: RépartiteurTest
    ) : ModèlePanier {

        val titresAjoutés = mutableListOf<String>()
        val titresRetirés = mutableListOf<String>()
        var erreur: ErreurDonnées? = null
        var nombreLectures = 0
        private val articlesDansPanier = mutableListOf<Article>()

        /**
         * Ajoute l'article au faux panier.
         */
        override suspend fun ajouterAuPanier(article: Article) {
            vérifierRépartiteurArrièrePlan()
            erreur?.let { erreurReçue -> throw erreurReçue }
            titresAjoutés.add(article.titre)
            articlesDansPanier.add(article)
        }

        /**
         * Retire l'article du faux panier.
         */
        override suspend fun retirerDuPanier(article: Article) {
            vérifierRépartiteurArrièrePlan()
            erreur?.let { erreurReçue -> throw erreurReçue }
            titresRetirés.add(article.titre)
            articlesDansPanier.remove(article)
        }

        /**
         * Retourne le contenu du faux panier.
         */
        override suspend fun listerPanier(): List<Article> {
            vérifierRépartiteurArrièrePlan()
            nombreLectures++
            return articlesDansPanier.toList()
        }

        /**
         * Signale qu'un calcul de total ne devrait pas être demandé.
         */
        override suspend fun calculerTotal(): Long =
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