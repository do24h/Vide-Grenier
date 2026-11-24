package ca.videgrenier.présentation.catalogue

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.présentation.modèle.CritèreClassement
import ca.videgrenier.présentation.modèle.ModèleCatalogue
import ca.videgrenier.présentation.modèle.ModèleFavoris
import ca.videgrenier.présentation.modèle.ModèlePanier
import ca.videgrenier.présentation.modèle.OrdrePrix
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
import ca.videgrenier.présentation.modèle.ModèleDétail
import ca.videgrenier.présentation.modèle.RésultatArticle
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État

@OptIn(ExperimentalCoroutinesApi::class)
class TestPrésentateurCatalogue {

    /** Crée un article de démonstration avec les valeurs utiles aux tests. */
    fun créerArticle(titre: String, prix: Double): ArticleCatalogue =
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

    /** Vérifie que la vue affiche les articles fournis par le modèle. */
    @Test
    fun `étant donné des articles lorsque le catalogue se charge alors la vue les affiche`() = runTest {
        val articles = listOf(créerArticle("Veste", 30.0), créerArticle("Robe", 25.0))
        val environnement = EnvironnementCatalogue(this, articles)

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(articles), environnement.vue.listesAffichées)
        assertEquals(listOf(false), environnement.vue.étatsClassement)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la vue reçoit une liste vide quand le modèle n'a aucun article. */
    @Test
    fun `étant donné aucun article lorsque le catalogue se charge alors la vue reçoit une liste vide`() = runTest {
        val environnement = EnvironnementCatalogue(this, emptyList())

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(emptyList<ArticleCatalogue>()), environnement.vue.listesAffichées)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le modèle est appelé sur le répartiteur d'arrière-plan et la vue seulement après. */
    @Test
    fun `étant donné un chargement lorsque les tâches ne sont pas exécutées alors rien n'est affiché et le modèle tourne en arrière-plan`() = runTest {
        val environnement = EnvironnementCatalogue(this, listOf(créerArticle("Veste", 30.0)))

        environnement.présentateur.traiterDémarrage()

        assertTrue(environnement.vue.listesAffichées.isEmpty())

        advanceUntilIdle()

        assertEquals(
            listOf(environnement.répartiteurArrièrePlan),
            environnement.modèleCatalogue.répartiteursUtilisés
        )
        assertEquals(1, environnement.vue.listesAffichées.size)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le critère choisi est transmis au modèle et que le classement est indiqué comme actif. */
    @Test
    fun `étant donné le catalogue lorsque l'on classe par taille alors le modèle reçoit le critère et le classement est actif`() = runTest {
        val environnement = EnvironnementCatalogue(this)

        environnement.présentateur.traiterClassement(CritèreClassement.TAILLE)
        advanceUntilIdle()

        assertEquals(listOf<CritèreClassement?>(CritèreClassement.TAILLE), environnement.modèleCatalogue.critèresReçus)
        assertEquals(listOf<OrdrePrix?>(null), environnement.modèleCatalogue.ordresReçus)
        assertEquals(listOf(true), environnement.vue.étatsClassement)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que trier les prix garde le critère de classement déjà choisi. */
    @Test
    fun `étant donné un classement par marque lorsque l'on trie les prix alors le critère est conservé`() = runTest {
        val environnement = EnvironnementCatalogue(this)

        environnement.présentateur.traiterClassement(CritèreClassement.MARQUE)
        advanceUntilIdle()
        environnement.présentateur.traiterTri(OrdrePrix.DÉCROISSANT)
        advanceUntilIdle()

        assertEquals(CritèreClassement.MARQUE, environnement.modèleCatalogue.critèresReçus.last())
        assertEquals(OrdrePrix.DÉCROISSANT, environnement.modèleCatalogue.ordresReçus.last())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la réinitialisation retire le classement et le tri des prix. */
    @Test
    fun `étant donné un classement et un tri lorsque l'on réinitialise alors le modèle ne reçoit plus rien et le classement est inactif`() = runTest {
        val environnement = EnvironnementCatalogue(this)

        environnement.présentateur.traiterClassement(CritèreClassement.GENRE)
        environnement.présentateur.traiterTri(OrdrePrix.CROISSANT)
        advanceUntilIdle()
        environnement.présentateur.traiterRéinitialisation()
        advanceUntilIdle()

        assertEquals(null, environnement.modèleCatalogue.critèresReçus.last())
        assertEquals(null, environnement.modèleCatalogue.ordresReçus.last())
        assertEquals(false, environnement.vue.étatsClassement.last())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le choix d'une position ouvre le détail de l'article affiché à cette position. */
    @Test
    fun `étant donné un article affiché lorsque l'on choisit sa position alors la vue ouvre son détail`() = runTest {
        val environnement = EnvironnementCatalogue(this, listOf(créerArticle("Veste", 30.0)))

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()
        environnement.présentateur.traiterSélectionArticle(0)

        assertEquals(listOf("Veste"), environnement.modèleDétail.articlesSélectionnés.map { it.titre })
        assertEquals(1, environnement.vue.nombreOuverturesDétail)
        environnement.présentateur.détacherVue()
    }


    /** Vérifie que le choix du profil ouvre l'écran Profil. */
    @Test
    fun `étant donné le catalogue lorsque l'on touche l'icône de profil alors la vue ouvre le profil`() = runTest {
        val environnement = EnvironnementCatalogue(this)

        environnement.présentateur.traiterSélectionProfil()

        assertEquals(1, environnement.vue.nombreOuverturesProfil)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le favori est basculé par le modèle des favoris, puis que le catalogue est rechargé. */
    @Test
    fun `étant donné un article lorsque l'on bascule son favori alors le modèle des favoris le reçoit et la grille est rechargée`() = runTest {
        val environnement = EnvironnementCatalogue(this, listOf(créerArticle("Jupe", 18.0)))

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()
        environnement.présentateur.traiterFavori(0)
        advanceUntilIdle()

                assertEquals(listOf("Jupe"), environnement.modèleFavoris.favorisBasculés)
        assertEquals(2, environnement.vue.listesAffichées.size)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que l'ajout au panier passe par le modèle du panier et garde le classement choisi. */
    @Test
    fun `étant donné un classement lorsque l'on ajoute au panier alors le modèle du panier le reçoit et le classement est conservé`() = runTest {
        val environnement = EnvironnementCatalogue(this, listOf(créerArticle("Chemise", 22.0)))

        environnement.présentateur.traiterClassement(CritèreClassement.CATÉGORIE)
        advanceUntilIdle()
        environnement.présentateur.traiterAjoutPanier(0)
        advanceUntilIdle()

                assertEquals(listOf("Chemise"), environnement.modèlePanier.articlesAjoutés)
        assertEquals(CritèreClassement.CATÉGORIE, environnement.modèleCatalogue.critèresReçus.last())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie qu'aucune tâche n'appelle la vue après son détachement. */
    @Test
    fun `étant donné un chargement en cours lorsque la vue est détachée alors la vue ne reçoit rien`() = runTest {
        val environnement = EnvironnementCatalogue(this, listOf(créerArticle("Veste", 30.0)))

        environnement.présentateur.traiterDémarrage()
        environnement.présentateur.détacherVue()
        advanceUntilIdle()

        assertTrue(environnement.vue.listesAffichées.isEmpty())
        assertTrue(environnement.vue.étatsClassement.isEmpty())
    }
}

/**
 * Réunit le Présentateur, ses faux objets et deux répartiteurs de test qui partagent la même horloge.
 */
class EnvironnementCatalogue(portéeTest: TestScope, articles: List<ArticleCatalogue> = emptyList()) {
    val répartiteurPrincipal = StandardTestDispatcher(portéeTest.testScheduler)
    val répartiteurArrièrePlan = StandardTestDispatcher(portéeTest.testScheduler)
    val vue = FausseVueCatalogue()
    val modèleCatalogue = FauxModèleCatalogue(articles)
    val modèleFavoris = FauxModèleFavoris()
    val modèlePanier = FauxModèlePanier()
    val modèleDétail = FauxModèleDétailCatalogue()
    val présentateur = PrésentateurCatalogue(
        vue = vue,
        modèleCatalogue = modèleCatalogue,
        modèleFavoris = modèleFavoris,
        modèlePanier = modèlePanier,
        modèleDétail = modèleDétail,
        répartiteurPrincipal = répartiteurPrincipal,
        répartiteurArrièrePlan = répartiteurArrièrePlan
    )
}

/**
 * Fausse vue qui retient tous les appels reçus du Présentateur.
 */
class FausseVueCatalogue : ContratCatalogue.Vue {
    val listesAffichées = mutableListOf<List<ArticleCatalogue>>()
    val étatsClassement = mutableListOf<Boolean>()
    var nombreOuverturesDétail = 0
    var nombreOuverturesProfil = 0

    /** Retient la liste d'articles affichée. */
    public override fun afficherArticles(articles: List<ArticleCatalogue>) {
        listesAffichées.add(articles)
    }

    /** Compte les ouvertures de l'écran de détail. */
    public override fun ouvrirDétailArticle() {
        nombreOuverturesDétail += 1
    }

    /** Retient si un classement est actif. */
    public override fun afficherClassementActif(actif: Boolean) {
        étatsClassement.add(actif)
    }


    /** Compte les ouvertures de l'écran Profil. */
    public override fun ouvrirProfil() {
        nombreOuverturesProfil += 1
    }
}

/**
 * Faux modèle du catalogue qui retourne des articles choisis et retient les critères et les répartiteurs reçus.
 */
class FauxModèleCatalogue(val articles: List<ArticleCatalogue>) : ModèleCatalogue {
    val critèresReçus = mutableListOf<CritèreClassement?>()
    val ordresReçus = mutableListOf<OrdrePrix?>()
    val répartiteursUtilisés = mutableListOf<ContinuationInterceptor?>()

    /** Retient le critère, l'ordre et le répartiteur, puis retourne les articles prévus. */
    public override suspend fun listerArticles(
        critère: CritèreClassement?,
        ordrePrix: OrdrePrix?
    ): List<ArticleCatalogue> {
        critèresReçus.add(critère)
        ordresReçus.add(ordrePrix)
        répartiteursUtilisés.add(currentCoroutineContext()[ContinuationInterceptor])
        return articles
    }

    /** Indique qu'aucun article n'a de baisse de prix. */
    public override fun aBaisseDePrix(article: Article): Boolean = false
}

/**
 * Faux modèle des favoris qui retient le titre des articles basculés.
 */
class FauxModèleFavoris : ModèleFavoris {
    val favorisBasculés = mutableListOf<String>()

    /** Indique qu'aucun article n'est favori. */
    public override suspend fun estFavori(article: Article): Boolean = false

    /** Retient l'article basculé et indique qu'il est maintenant favori. */
    public override suspend fun basculerFavori(article: Article): Boolean {
        favorisBasculés.add(article.titre)
        return true
    }

    /** Retourne une liste de favoris vide. */
    public override suspend fun listerFavoris(): List<Article> = emptyList()

    /** Ne fait rien : le catalogue ne retire pas de favori directement. */
    public override suspend fun retirerFavori(article: Article) = Unit

    /** Indique qu'aucun article n'a de baisse de prix. */
    public override fun aBaisseDePrix(article: Article): Boolean = false
}

/**
 * Faux modèle du panier qui retient le titre des articles ajoutés.
 */
class FauxModèlePanier : ModèlePanier {
    val articlesAjoutés = mutableListOf<String>()

    /** Retient l'article ajouté au panier. */
    public override suspend fun ajouterAuPanier(article: Article) {
        articlesAjoutés.add(article.titre)
    }

    /** Ne fait rien : le catalogue ne retire pas d'article du panier. */
    public override suspend fun retirerDuPanier(article: Article) = Unit

    /** Retourne un panier vide. */
    public override suspend fun listerPanier(): List<Article> = emptyList()

    /** Retourne un total nul. */
    public override suspend fun calculerTotal(): Double = 0.0
}

/**
 * Faux modèle du détail qui retient les articles choisis depuis le catalogue.
 */
class FauxModèleDétailCatalogue : ModèleDétail {
    val articlesSélectionnés = mutableListOf<Article>()

    /** Retient l'article choisi. */
    public override fun sélectionnerArticle(article: Article) {
        articlesSélectionnés.add(article)
    }

    /** Le catalogue ne lit jamais l'article du détail. */
    public override suspend fun obtenirArticle(): RésultatArticle =
        throw AssertionError("Le catalogue ne lit pas l'article du détail.")
}