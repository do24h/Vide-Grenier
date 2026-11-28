package ca.videgrenier.présentation.recherche

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.présentation.catalogue.FauxModèleFavoris
import ca.videgrenier.présentation.catalogue.FauxModèlePanier
import ca.videgrenier.présentation.catalogue.FauxModèleDétailCatalogue
import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.présentation.modèle.FiltreCatalogue
import ca.videgrenier.présentation.modèle.ModèleRecherche
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.coroutines.ContinuationInterceptor

@OptIn(ExperimentalCoroutinesApi::class)
class TestPrésentateurRecherche {

    /** Crée un article de démonstration pour les tests. */
    public fun créerArticle(titre: String, prix: Double): ArticleCatalogue =
        ArticleCatalogue(
            article = Article(
                titre = titre,
                prix = prix,
                taille = Taille.M,
                catégorie = Catégorie.HAUTS,
                état = État.BON,
                marque = "Simons",
                genre = Genre.FEMME,
                description = "Description",
                vendeur = "Camille",
                quartier = "Rosemont",
                largeurCm = 40,
                longueurCm = 60,
                prixLivraison = 5.0
            ),
            estFavori = false,
            aBaisseDePrix = false,
            estDansPanier = false
        )

    /** Vérifie que les articles sont affichés au démarrage. */
    @Test
    public fun `étant donné des articles lorsque la recherche démarre alors la vue les affiche`() = runTest {
        val articles = listOf(
            créerArticle("Chemise", 20.0),
            créerArticle("Pantalon", 30.0)
        )

        val environnement = EnvironnementRecherche(this, articles)

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(""), environnement.modèleRecherche.motsClésReçus)
        assertEquals(listOf<FiltreCatalogue?>(null), environnement.modèleRecherche.filtresReçus)
        assertEquals(listOf(articles), environnement.vue.listesAffichées)
        assertEquals(listOf(false), environnement.vue.étatsAucunArticle)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le mot-clé saisi est transmis au modèle. */
    @Test
    public fun `étant donné la recherche lorsque le mot clé change alors le modèle reçoit le nouveau mot clé`() = runTest {
        val environnement = EnvironnementRecherche(this)

        environnement.présentateur.traiterModificationMotClé("chemise")
        advanceUntilIdle()

        assertEquals(
            listOf("chemise"),
            environnement.modèleRecherche.motsClésReçus
        )

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le filtre sélectionné est transmis au modèle et affiché. */
    @Test
    public fun `étant donné plusieurs filtres lorsque le genre femme est sélectionné alors le modèle et la vue reçoivent ce filtre`() = runTest {
        val environnement = EnvironnementRecherche(this)
        val filtre = FiltreCatalogue.ParGenre(Genre.FEMME)

        environnement.présentateur.traiterSélectionFiltre(filtre)
        advanceUntilIdle()

        assertEquals(listOf(filtre), environnement.modèleRecherche.filtresReçus)
        assertEquals(listOf(filtre), environnement.vue.filtresAffichés)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le mot-clé et le filtre sont conservés ensemble. */
    @Test
    public fun `étant donné un mot clé et un filtre lorsque la recherche change alors les deux sont transmis au modèle`() = runTest {
        val environnement = EnvironnementRecherche(this)
        val filtre = FiltreCatalogue.ParGenre(Genre.FEMME)

        environnement.présentateur.traiterModificationMotClé("chemise")
        advanceUntilIdle()

        environnement.présentateur.traiterSélectionFiltre(filtre)
        advanceUntilIdle()

        assertEquals("chemise", environnement.modèleRecherche.motsClésReçus.last())
        assertEquals(filtre, environnement.modèleRecherche.filtresReçus.last())

        environnement.présentateur.traiterModificationMotClé("robe")
        advanceUntilIdle()

        assertEquals("robe", environnement.modèleRecherche.motsClésReçus.last())
        assertEquals(filtre, environnement.modèleRecherche.filtresReçus.last())

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la réinitialisation retire le filtre actif. */
    @Test
    public fun `étant donné un filtre actif lorsque le filtre est réinitialisé alors aucun filtre ne reste actif`() = runTest {
        val environnement = EnvironnementRecherche(this)
        val filtre = FiltreCatalogue.ParGenre(Genre.FEMME)

        environnement.présentateur.traiterSélectionFiltre(filtre)
        advanceUntilIdle()

        environnement.présentateur.traiterSélectionFiltre(null)
        advanceUntilIdle()

        assertEquals(null, environnement.modèleRecherche.filtresReçus.last())
        assertEquals(null, environnement.vue.filtresAffichés.last())

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la vue reçoit le nombre de résultats. */
    @Test
    public fun `étant donné deux articles lorsque la recherche se termine alors la vue affiche deux résultats`() = runTest {
        val articles = listOf(
            créerArticle("Chemise", 20.0),
            créerArticle("Robe", 25.0)
        )

        val environnement = EnvironnementRecherche(this, articles)

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(2), environnement.vue.nombresRésultats)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie l'affichage du message lorsqu'aucun article ne correspond. */
    @Test
    public fun `étant donné une recherche sans résultat lorsque la recherche se termine alors la vue affiche le message aucun article`() = runTest {
        val environnement = EnvironnementRecherche(this)

        environnement.présentateur.traiterModificationMotClé("xyz123")
        advanceUntilIdle()

        assertEquals(
            listOf(emptyList<ArticleCatalogue>()),
            environnement.vue.listesAffichées
        )

        assertEquals(listOf(0), environnement.vue.nombresRésultats)
        assertEquals(listOf(true), environnement.vue.étatsAucunArticle)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le message disparaît lorsque des articles sont trouvés. */
    @Test
    public fun `étant donné aucun résultat lorsque des articles sont trouvés alors le message aucun article disparaît`() = runTest {
        val environnement = EnvironnementRecherche(this)

        environnement.présentateur.traiterModificationMotClé("xyz123")
        advanceUntilIdle()

        environnement.modèleRecherche.articles =
            listOf(créerArticle("Chemise", 20.0))

        environnement.présentateur.traiterModificationMotClé("chemise")
        advanceUntilIdle()

        assertEquals(listOf(true, false), environnement.vue.étatsAucunArticle)
        assertEquals(listOf(0, 1), environnement.vue.nombresRésultats)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le retour demande l'ouverture du catalogue. */
    @Test
    public fun `étant donné la recherche lorsque la flèche de retour est touchée alors la vue revient au catalogue`() = runTest {
        val environnement = EnvironnementRecherche(this)

        environnement.présentateur.traiterRetour()

        assertEquals(1, environnement.vue.nombreRetoursCatalogue)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le modèle est appelé sur le répartiteur d'arrière-plan. */
    @Test
    public fun `étant donné une recherche lorsque les tâches sont exécutées alors le modèle utilise le répartiteur arrière plan`() = runTest {
        val environnement = EnvironnementRecherche(
            this,
            listOf(créerArticle("Chemise", 20.0))
        )

        environnement.présentateur.traiterDémarrage()

        assertTrue(environnement.vue.listesAffichées.isEmpty())

        advanceUntilIdle()

        assertEquals(
            listOf(environnement.répartiteurArrièrePlan),
            environnement.modèleRecherche.répartiteursUtilisés
        )

        assertEquals(1, environnement.vue.listesAffichées.size)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la recherche précédente est annulée. */
    @Test
    public fun `étant donné une recherche en cours lorsque le mot clé change alors seuls les derniers résultats sont affichés`() = runTest {
        val premierArticle = créerArticle("Chandail", 20.0)
        val dernierArticle = créerArticle("Chemise", 25.0)

        val environnement = EnvironnementRecherche(
            this,
            listOf(premierArticle)
        )

        environnement.modèleRecherche.délaiRecherche = 1000L

        environnement.présentateur.traiterModificationMotClé("ch")
        runCurrent()

        assertEquals(
            listOf("ch"),
            environnement.modèleRecherche.motsClésReçus
        )

        environnement.modèleRecherche.articles = listOf(dernierArticle)

        environnement.présentateur.traiterModificationMotClé("chemise")
        advanceUntilIdle()

        assertEquals(
            listOf("ch", "chemise"),
            environnement.modèleRecherche.motsClésReçus
        )

        assertEquals(
            listOf(listOf(dernierArticle)),
            environnement.vue.listesAffichées
        )

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le retour annule la recherche en cours. */
    @Test
    public fun `étant donné une recherche en cours lorsque la flèche de retour est touchée alors aucun résultat ne s affiche`() = runTest {
        val environnement = EnvironnementRecherche(
            this,
            listOf(créerArticle("Chemise", 20.0))
        )

        environnement.modèleRecherche.délaiRecherche = 1000L

        environnement.présentateur.traiterDémarrage()
        runCurrent()

        environnement.présentateur.traiterRetour()
        advanceUntilIdle()

        assertEquals(1, environnement.vue.nombreRetoursCatalogue)
        assertTrue(environnement.vue.listesAffichées.isEmpty())

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la vue ne reçoit aucun appel après son détachement. */
    @Test
    public fun `étant donné une recherche en cours lorsque la vue est détachée alors aucun résultat ne lui est transmis`() = runTest {
        val environnement = EnvironnementRecherche(
            this,
            listOf(créerArticle("Chemise", 20.0))
        )

        environnement.modèleRecherche.délaiRecherche = 1000L

        environnement.présentateur.traiterDémarrage()
        runCurrent()

        environnement.présentateur.détacherVue()
        advanceUntilIdle()

        assertTrue(environnement.vue.listesAffichées.isEmpty())
        assertTrue(environnement.vue.nombresRésultats.isEmpty())
        assertTrue(environnement.vue.filtresAffichés.isEmpty())
        assertTrue(environnement.vue.étatsAucunArticle.isEmpty())
    }

    /** Vérifie que la sélection ouvre le détail du bon article. */
    @Test
    public fun `étant donné des résultats lorsque le deuxième article est sélectionné alors son détail est ouvert`() = runTest {
        val articles = listOf(
            créerArticle("Chemise", 20.0),
            créerArticle("Robe", 25.0)
        )

        val environnement = EnvironnementRecherche(this, articles)

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        environnement.présentateur.traiterSélectionArticle(1)

        assertEquals(
            listOf(articles[1].article),
            environnement.modèleDétail.articlesSélectionnés
        )

        assertEquals(1, environnement.vue.nombreOuverturesDétail)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le favori est basculé et que les résultats sont rechargés. */
    @Test
    public fun `étant donné un article affiché lorsque son favori est basculé alors les résultats sont rechargés`() = runTest {
        val article = créerArticle("Chemise", 20.0)
        val environnement = EnvironnementRecherche(this, listOf(article))

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        environnement.modèleRecherche.articles =
            listOf(article.copy(estFavori = true))

        environnement.présentateur.traiterFavori(0)
        advanceUntilIdle()

        assertEquals(
            listOf("Chemise"),
            environnement.modèleFavoris.favorisBasculés
        )

        assertEquals(2, environnement.vue.listesAffichées.size)
        assertTrue(environnement.vue.listesAffichées.last().first().estFavori)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le retrait d'un favori recharge son nouvel état. */
    @Test
    public fun `étant donné un article favori lorsque son cœur est touché alors son nouvel état est affiché`() = runTest {
        val article = créerArticle("Chemise", 20.0).copy(estFavori = true)
        val environnement = EnvironnementRecherche(this, listOf(article))

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        environnement.modèleRecherche.articles =
            listOf(article.copy(estFavori = false))

        environnement.présentateur.traiterFavori(0)
        advanceUntilIdle()

        assertEquals(
            listOf("Chemise"),
            environnement.modèleFavoris.favorisBasculés
        )

        assertEquals(2, environnement.vue.listesAffichées.size)
        assertEquals(
            false,
            environnement.vue.listesAffichées.last().first().estFavori
        )

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que l'ajout au panier recharge les résultats. */
    @Test
    public fun `étant donné un article affiché lorsque celui ci est ajouté au panier alors les résultats sont rechargés`() = runTest {
        val article = créerArticle("Chemise", 20.0)
        val environnement = EnvironnementRecherche(this, listOf(article))

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        environnement.modèleRecherche.articles =
            listOf(article.copy(estDansPanier = true))

        environnement.présentateur.traiterAjoutPanier(0)
        advanceUntilIdle()

        assertEquals(
            listOf("Chemise"),
            environnement.modèlePanier.articlesAjoutés
        )

        assertEquals(2, environnement.vue.listesAffichées.size)
        assertTrue(environnement.vue.listesAffichées.last().first().estDansPanier)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie qu'une position invalide ne déclenche aucune interaction. */
    @Test
    public fun `étant donné des résultats lorsque la position est invalide alors aucune action ne se produit`() = runTest {
        val environnement = EnvironnementRecherche(
            this,
            listOf(créerArticle("Chemise", 20.0))
        )

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        environnement.présentateur.traiterSélectionArticle(-1)
        environnement.présentateur.traiterSélectionArticle(1)
        environnement.présentateur.traiterFavori(-1)
        environnement.présentateur.traiterFavori(1)
        environnement.présentateur.traiterAjoutPanier(-1)
        environnement.présentateur.traiterAjoutPanier(1)

        advanceUntilIdle()

        assertTrue(environnement.modèleDétail.articlesSélectionnés.isEmpty())
        assertTrue(environnement.modèleFavoris.favorisBasculés.isEmpty())
        assertTrue(environnement.modèlePanier.articlesAjoutés.isEmpty())

        assertEquals(0, environnement.vue.nombreOuverturesDétail)
        assertEquals(1, environnement.vue.listesAffichées.size)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que les interactions conservent le mot-clé et le filtre actifs. */
    @Test
    public fun `étant donné un mot clé et un filtre lorsque les favoris ou le panier changent alors la recherche est conservée`() = runTest {
        val environnement = EnvironnementRecherche(
            this,
            listOf(créerArticle("Chemise", 20.0))
        )

        val filtre = FiltreCatalogue.ParGenre(Genre.FEMME)

        environnement.présentateur.traiterModificationMotClé("chemise")
        advanceUntilIdle()

        environnement.présentateur.traiterSélectionFiltre(filtre)
        advanceUntilIdle()

        environnement.présentateur.traiterFavori(0)
        advanceUntilIdle()

        assertEquals(
            "chemise",
            environnement.modèleRecherche.motsClésReçus.last()
        )

        assertEquals(
            filtre,
            environnement.modèleRecherche.filtresReçus.last()
        )

        environnement.présentateur.traiterAjoutPanier(0)
        advanceUntilIdle()

        assertEquals(
            "chemise",
            environnement.modèleRecherche.motsClésReçus.last()
        )

        assertEquals(
            filtre,
            environnement.modèleRecherche.filtresReçus.last()
        )

        assertEquals(filtre, environnement.vue.filtresAffichés.last())
        assertEquals(4, environnement.vue.listesAffichées.size)

        environnement.présentateur.détacherVue()
    }
}

/**
 * Réunit le présentateur, ses faux objets et ses répartiteurs de test.
 */
class EnvironnementRecherche(
    portéeTest: TestScope,
    articles: List<ArticleCatalogue> = emptyList()
) {
    val répartiteurPrincipal = StandardTestDispatcher(portéeTest.testScheduler)
    val répartiteurArrièrePlan = StandardTestDispatcher(portéeTest.testScheduler)

    val vue = FausseVueRecherche()
    val modèleRecherche = FauxModèleRecherche(articles)
    val modèleFavoris = FauxModèleFavoris()
    val modèlePanier = FauxModèlePanier()
    val modèleDétail = FauxModèleDétailCatalogue()

    val présentateur = PrésentateurRecherche(
        vue = vue,
        modèleRecherche = modèleRecherche,
        modèleFavoris = modèleFavoris,
        modèlePanier = modèlePanier,
        modèleDétail = modèleDétail,
        répartiteurPrincipal = répartiteurPrincipal,
        répartiteurArrièrePlan = répartiteurArrièrePlan
    )
}

/**
 * Fausse vue qui retient les appels reçus du présentateur.
 */
class FausseVueRecherche : ContratRecherche.Vue {

    val listesAffichées = mutableListOf<List<ArticleCatalogue>>()
    val nombresRésultats = mutableListOf<Int>()
    val filtresAffichés = mutableListOf<FiltreCatalogue?>()
    val étatsAucunArticle = mutableListOf<Boolean>()

    var nombreRetoursCatalogue = 0
    var nombreOuverturesDétail = 0

    /** Retient les articles affichés. */
    public override fun afficherArticles(articles: List<ArticleCatalogue>) {
        listesAffichées.add(articles)
    }

    /** Retient le nombre de résultats affiché. */
    public override fun afficherNombreRésultats(nombreArticles: Int) {
        nombresRésultats.add(nombreArticles)
    }

    /** Retient le filtre sélectionné. */
    public override fun afficherFiltreActif(filtre: FiltreCatalogue?) {
        filtresAffichés.add(filtre)
    }

    /** Retient la visibilité du message aucun article. */
    public override fun afficherAucunArticle(visible: Boolean) {
        étatsAucunArticle.add(visible)
    }

    /** Compte les ouvertures de la fiche détaillée. */
    public override fun ouvrirDétailArticle() {
        nombreOuverturesDétail += 1
    }

    /** Compte les retours au catalogue. */
    public override fun revenirAuCatalogue() {
        nombreRetoursCatalogue += 1
    }
}

/**
 * Faux modèle qui retient les paramètres de recherche
 * et retourne les articles prévus.
 */
class FauxModèleRecherche(
    var articles: List<ArticleCatalogue>
) : ModèleRecherche {

    val motsClésReçus = mutableListOf<String>()
    val filtresReçus = mutableListOf<FiltreCatalogue?>()
    val répartiteursUtilisés = mutableListOf<ContinuationInterceptor?>()

    var délaiRecherche: Long = 0L

    /** Retient les paramètres reçus et retourne les articles prévus. */
    public override suspend fun rechercherArticles(
        motClé: String,
        filtre: FiltreCatalogue?
    ): List<ArticleCatalogue> {
        motsClésReçus.add(motClé)
        filtresReçus.add(filtre)
        répartiteursUtilisés.add(
            currentCoroutineContext()[ContinuationInterceptor]
        )

        val résultats = articles

        delay(délaiRecherche)

        return résultats
    }
}