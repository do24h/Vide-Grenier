package ca.videgrenier.présentation.catalogue

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.R
import ca.videgrenier.domaine.erreur.ErreurDonnées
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
import ca.videgrenier.présentation.modèle.FiltreCatalogue
import ca.videgrenier.présentation.modèle.ValeurFiltre

@OptIn(ExperimentalCoroutinesApi::class)
class TestPrésentateurCatalogue {

    /** Crée un article de démonstration avec les valeurs utiles aux tests. */
    fun créerArticle(titre: String, prix: Long): ArticleCatalogue =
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
                prixLivraison = 500L
            ),
            estFavori = false,
            aBaisseDePrix = false,
            estDansPanier = false
        )

    /** Vérifie que la vue affiche les articles fournis par le modèle. */
    @Test
    fun `étant donné des articles lorsque le catalogue se charge alors la vue les affiche`() = runTest {
        val articles = listOf(créerArticle("Veste", 3000L), créerArticle("Robe", 2500L))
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
        val environnement = EnvironnementCatalogue(this, listOf(créerArticle("Veste", 3000L)))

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
        val environnement = EnvironnementCatalogue(this, listOf(créerArticle("Veste", 3000L)))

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

    /** Vérifie que le toucher de la loupe ouvre l'écran de recherche. */
    @Test
    public fun `étant donné le catalogue lorsque l'on touche la loupe alors la vue ouvre la recherche`() = runTest {
        val environnement = EnvironnementCatalogue(this)

        environnement.présentateur.traiterSélectionRecherche()

        assertEquals(1, environnement.vue.nombreOuverturesRecherche)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le favori est basculé par le modèle des favoris, puis que le catalogue est rechargé. */
    @Test
    fun `étant donné un article lorsque l'on bascule son favori alors le modèle des favoris le reçoit et la grille est rechargée`() = runTest {
        val environnement = EnvironnementCatalogue(this, listOf(créerArticle("Jupe", 1800L)))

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
        val environnement = EnvironnementCatalogue(this, listOf(créerArticle("Chemise", 2200L)))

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
        val environnement = EnvironnementCatalogue(this, listOf(créerArticle("Veste", 3000L)))

        environnement.présentateur.traiterDémarrage()
        environnement.présentateur.détacherVue()
        advanceUntilIdle()

        assertTrue(environnement.vue.listesAffichées.isEmpty())
        assertTrue(environnement.vue.étatsClassement.isEmpty())
    }

    /** Vérifie que le choix d'un critère dans « Filtrer par » charge ses valeurs et les envoie à la vue. */
    @Test
    fun `étant donné le menu des filtres lorsque l'on choisit un critère alors la vue reçoit ses valeurs`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        val valeurs = listOf(ValeurFiltre(FiltreCatalogue.ParTaille(Taille.M), 2))
        environnement.modèleCatalogue.valeursFiltre = valeurs

        environnement.présentateur.traiterDemandeValeursFiltre(CritèreClassement.TAILLE)
        advanceUntilIdle()

        assertEquals(listOf(CritèreClassement.TAILLE), environnement.modèleCatalogue.critèresValeursDemandés)
        assertEquals(listOf(valeurs), environnement.vue.valeursAffichées)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la valeur choisie devient un filtre envoyé au modèle et affiché en capsule. */
    @Test
    fun `étant donné les valeurs d'un critère lorsque l'on choisit une valeur alors le modèle reçoit le filtre et la vue affiche sa capsule`() = runTest {
        val environnement = EnvironnementCatalogue(this, listOf(créerArticle("Veste", 3000L)))
        val hauts = FiltreCatalogue.ParCatégorie(Catégorie.HAUTS)
        environnement.modèleCatalogue.valeursFiltre = listOf(
            ValeurFiltre(hauts, 1),
            ValeurFiltre(FiltreCatalogue.ParCatégorie(Catégorie.ROBES), 0)
        )

        environnement.présentateur.traiterDemandeValeursFiltre(CritèreClassement.CATÉGORIE)
        advanceUntilIdle()
        environnement.présentateur.traiterSélectionValeurFiltre(0)
        advanceUntilIdle()

        assertEquals(listOf(hauts), environnement.modèleCatalogue.filtresReçus.last())
        assertEquals(listOf(hauts), environnement.vue.filtresAffichés.last())
        assertEquals(true, environnement.vue.étatsClassement.last())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie qu'une deuxième valeur du même critère remplace la première. */
    @Test
    fun `étant donné un filtre de catégorie lorsque l'on choisit une autre catégorie alors elle remplace la première`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        val robes = FiltreCatalogue.ParCatégorie(Catégorie.ROBES)
        environnement.modèleCatalogue.valeursFiltre = listOf(
            ValeurFiltre(FiltreCatalogue.ParCatégorie(Catégorie.HAUTS), 1),
            ValeurFiltre(robes, 0)
        )

        environnement.présentateur.traiterDemandeValeursFiltre(CritèreClassement.CATÉGORIE)
        advanceUntilIdle()
        environnement.présentateur.traiterSélectionValeurFiltre(0)
        advanceUntilIdle()
        environnement.présentateur.traiterSélectionValeurFiltre(1)
        advanceUntilIdle()

        assertEquals(listOf(robes), environnement.modèleCatalogue.filtresReçus.last())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que les filtres de critères différents s'additionnent. */
    @Test
    fun `étant donné un filtre de catégorie lorsque l'on ajoute un filtre de taille alors les deux sont envoyés au modèle`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        val hauts = FiltreCatalogue.ParCatégorie(Catégorie.HAUTS)
        val tailleM = FiltreCatalogue.ParTaille(Taille.M)

        environnement.modèleCatalogue.valeursFiltre = listOf(ValeurFiltre(hauts, 6))
        environnement.présentateur.traiterDemandeValeursFiltre(CritèreClassement.CATÉGORIE)
        advanceUntilIdle()
        environnement.présentateur.traiterSélectionValeurFiltre(0)
        advanceUntilIdle()

        environnement.modèleCatalogue.valeursFiltre = listOf(ValeurFiltre(tailleM, 2))
        environnement.présentateur.traiterDemandeValeursFiltre(CritèreClassement.TAILLE)
        advanceUntilIdle()
        environnement.présentateur.traiterSélectionValeurFiltre(0)
        advanceUntilIdle()

        assertEquals(listOf(hauts, tailleM), environnement.modèleCatalogue.filtresReçus.last())
        assertEquals(listOf(hauts, tailleM), environnement.vue.filtresAffichés.last())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le ✕ d'une capsule retire son filtre. */
    @Test
    fun `étant donné un filtre actif lorsque l'on touche le ✕ de sa capsule alors le filtre est retiré`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        environnement.modèleCatalogue.valeursFiltre = listOf(
            ValeurFiltre(FiltreCatalogue.ParCatégorie(Catégorie.HAUTS), 6)
        )

        environnement.présentateur.traiterDemandeValeursFiltre(CritèreClassement.CATÉGORIE)
        advanceUntilIdle()
        environnement.présentateur.traiterSélectionValeurFiltre(0)
        advanceUntilIdle()
        environnement.présentateur.traiterRetraitFiltre(0)
        advanceUntilIdle()

        assertTrue(environnement.modèleCatalogue.filtresReçus.last().isEmpty())
        assertTrue(environnement.vue.filtresAffichés.last().isEmpty())
        assertEquals(false, environnement.vue.étatsClassement.last())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la réinitialisation retire aussi les filtres. */
    @Test
    fun `étant donné un filtre actif lorsque l'on réinitialise alors le filtre est retiré`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        environnement.modèleCatalogue.valeursFiltre = listOf(
            ValeurFiltre(FiltreCatalogue.ParCatégorie(Catégorie.HAUTS), 6)
        )

        environnement.présentateur.traiterDemandeValeursFiltre(CritèreClassement.CATÉGORIE)
        advanceUntilIdle()
        environnement.présentateur.traiterSélectionValeurFiltre(0)
        advanceUntilIdle()
        environnement.présentateur.traiterRéinitialisation()
        advanceUntilIdle()

        assertTrue(environnement.modèleCatalogue.filtresReçus.last().isEmpty())
        assertTrue(environnement.vue.filtresAffichés.last().isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que le message « aucun article » s'affiche seulement quand un filtre ne laisse aucun article. */
    @Test
    fun `étant donné un filtre sans article lorsque le catalogue se charge alors la vue affiche le message aucun article`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        environnement.modèleCatalogue.valeursFiltre = listOf(
            ValeurFiltre(FiltreCatalogue.ParCatégorie(Catégorie.ROBES), 0)
        )

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()
        environnement.présentateur.traiterDemandeValeursFiltre(CritèreClassement.CATÉGORIE)
        advanceUntilIdle()
        environnement.présentateur.traiterSélectionValeurFiltre(0)
        advanceUntilIdle()

        assertEquals(listOf(false, true), environnement.vue.étatsAucunArticle)
        environnement.présentateur.détacherVue()
    }

    /** Vérifie qu'une position hors des listes ne change aucun filtre. */
    @Test
    fun `étant donné aucune valeur ni capsule lorsque l'on choisit une position alors rien n'est rechargé`() = runTest {
        val environnement = EnvironnementCatalogue(this)

        environnement.présentateur.traiterSélectionValeurFiltre(3)
        environnement.présentateur.traiterRetraitFiltre(0)
        advanceUntilIdle()

        assertTrue(environnement.modèleCatalogue.filtresReçus.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché pour une erreur de type ServeurInaccessible. */
    @Test
    public fun `étant donné une erreur de type ServeurInaccessible lorsque le catalogue se charge alors la vue affiche le message correspondant`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        environnement.modèleCatalogue.erreur = ErreurDonnées.ServeurInaccessible()

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(R.string.erreur_serveur_inaccessible), environnement.vue.messagesErreur)
        assertTrue(environnement.vue.listesAffichées.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché pour une erreur de type NonAuthentifié. */
    @Test
    public fun `étant donné une erreur de type NonAuthentifié lorsque le catalogue se charge alors la vue affiche le message correspondant`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        environnement.modèleCatalogue.erreur = ErreurDonnées.NonAuthentifié()

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(R.string.erreur_non_authentifie), environnement.vue.messagesErreur)
        assertTrue(environnement.vue.listesAffichées.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché pour une erreur de type Introuvable. */
    @Test
    public fun `étant donné une erreur de type Introuvable lorsque le catalogue se charge alors la vue affiche le message correspondant`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        environnement.modèleCatalogue.erreur = ErreurDonnées.Introuvable()

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(R.string.erreur_introuvable), environnement.vue.messagesErreur)
        assertTrue(environnement.vue.listesAffichées.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché pour une erreur de type DonnéeInvalide. */
    @Test
    public fun `étant donné une erreur de type DonnéeInvalide lorsque le catalogue se charge alors la vue affiche le message correspondant`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        environnement.modèleCatalogue.erreur = ErreurDonnées.DonnéeInvalide()

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(R.string.erreur_donnee_invalide), environnement.vue.messagesErreur)
        assertTrue(environnement.vue.listesAffichées.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché pour une erreur de type Conflit. */
    @Test
    public fun `étant donné une erreur de type Conflit lorsque le catalogue se charge alors la vue affiche le message correspondant`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        environnement.modèleCatalogue.erreur = ErreurDonnées.Conflit()

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(R.string.erreur_conflit), environnement.vue.messagesErreur)
        assertTrue(environnement.vue.listesAffichées.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie le libellé affiché pour une erreur de type Imprévue. */
    @Test
    public fun `étant donné une erreur de type Imprévue lorsque le catalogue se charge alors la vue affiche le message correspondant`() = runTest {
        val environnement = EnvironnementCatalogue(this)
        environnement.modèleCatalogue.erreur = ErreurDonnées.Imprévue()

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        assertEquals(listOf(R.string.erreur_imprevue), environnement.vue.messagesErreur)
        assertTrue(environnement.vue.listesAffichées.isEmpty())
        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la vue affiche le message correspondant lorsque le chargement des valeurs du filtre échoue. */
    @Test
    public fun `étant donné une erreur lorsque les valeurs du filtre sont demandées alors la vue affiche le message correspondant`() = runTest {
        val environnement = EnvironnementCatalogue(this)

        environnement.modèleCatalogue.erreur =
            ErreurDonnées.ServeurInaccessible()

        environnement.présentateur.traiterDemandeValeursFiltre(
            CritèreClassement.TAILLE
        )
        advanceUntilIdle()

        assertEquals(
            listOf(R.string.erreur_serveur_inaccessible),
            environnement.vue.messagesErreur
        )

        assertTrue(environnement.vue.valeursAffichées.isEmpty())

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la vue affiche le message correspondant lorsque le basculement d'un favori échoue et que le catalogue n'est pas rechargé. */
    @Test
    public fun `étant donné une erreur lorsque le favori est basculé alors la vue affiche le message correspondant`() = runTest {
        val environnement = EnvironnementCatalogue(
            this,
            listOf(créerArticle("Veste", 3000L))
        )

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        environnement.modèleFavoris.erreur =
            ErreurDonnées.ServeurInaccessible()

        environnement.présentateur.traiterFavori(0)
        advanceUntilIdle()

        assertEquals(
            listOf(R.string.erreur_serveur_inaccessible),
            environnement.vue.messagesErreur
        )

        assertTrue(environnement.modèleFavoris.favorisBasculés.isEmpty())
        assertEquals(1, environnement.vue.listesAffichées.size)

        environnement.présentateur.détacherVue()
    }

    /** Vérifie que la vue affiche le message correspondant lorsque l'ajout au panier échoue et que le catalogue n'est pas rechargé. */
    @Test
    public fun `étant donné une erreur lorsque l'article est ajouté au panier alors la vue affiche le message correspondant`() = runTest {
        val environnement = EnvironnementCatalogue(
            this,
            listOf(créerArticle("Chemise", 2200L))
        )

        environnement.présentateur.traiterDémarrage()
        advanceUntilIdle()

        environnement.modèlePanier.erreur =
            ErreurDonnées.ServeurInaccessible()

        environnement.présentateur.traiterAjoutPanier(0)
        advanceUntilIdle()

        assertEquals(
            listOf(R.string.erreur_serveur_inaccessible),
            environnement.vue.messagesErreur
        )

        assertTrue(environnement.modèlePanier.articlesAjoutés.isEmpty())
        assertEquals(1, environnement.vue.listesAffichées.size)

        environnement.présentateur.détacherVue()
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
    val valeursAffichées = mutableListOf<List<ValeurFiltre>>()
    val filtresAffichés = mutableListOf<List<FiltreCatalogue>>()
    val étatsAucunArticle = mutableListOf<Boolean>()
    var nombreOuverturesDétail = 0
    var nombreOuverturesProfil = 0
    var nombreOuverturesRecherche = 0

    /** Messages d'erreur reçus, pour vérifier ce que la vue a affiché. */
    val messagesErreur = mutableListOf<Int>()

    override fun afficherMessageErreur(message: Int) {
        messagesErreur.add(message)
    }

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

    /** Compte les ouvertures de l'écran de recherche. */
    public override fun ouvrirRecherche() {
        nombreOuverturesRecherche += 1
    }

    /** Retient les valeurs proposées dans le menu des filtres. */
    public override fun afficherValeursFiltre(valeurs: List<ValeurFiltre>) {
        valeursAffichées.add(valeurs)
    }

    /** Retient les filtres affichés en capsules. */
    public override fun afficherFiltresActifs(filtres: List<FiltreCatalogue>) {
        filtresAffichés.add(filtres)
    }

    /** Retient si le message « aucun article » est affiché. */
    public override fun afficherAucunArticle(visible: Boolean) {
        étatsAucunArticle.add(visible)
    }
}

/**
 * Faux modèle du catalogue qui retourne des articles et des valeurs choisis,
 * et retient les critères, les filtres et les répartiteurs reçus.
 */
class FauxModèleCatalogue(val articles: List<ArticleCatalogue>) : ModèleCatalogue {
    val critèresReçus = mutableListOf<CritèreClassement?>()
    val ordresReçus = mutableListOf<OrdrePrix?>()
    val filtresReçus = mutableListOf<List<FiltreCatalogue>>()
    val critèresValeursDemandés = mutableListOf<CritèreClassement>()
    val répartiteursUtilisés = mutableListOf<ContinuationInterceptor?>()
    var valeursFiltre: List<ValeurFiltre> = emptyList()
    var erreur: ErreurDonnées? = null

    /** Retient le critère, l'ordre, les filtres et le répartiteur, puis retourne les articles prévus. */
    public override suspend fun listerArticles(
        critère: CritèreClassement?,
        ordrePrix: OrdrePrix?,
        filtres: List<FiltreCatalogue>
    ): List<ArticleCatalogue> {
        critèresReçus.add(critère)
        ordresReçus.add(ordrePrix)
        filtresReçus.add(filtres)
        répartiteursUtilisés.add(currentCoroutineContext()[ContinuationInterceptor])
        erreur?.let { erreurReçue -> throw erreurReçue }
        return articles
    }

    /** Retient le critère demandé, puis retourne les valeurs prévues. */
    public override suspend fun listerValeursFiltre(
        critère: CritèreClassement
    ): List<ValeurFiltre> {
        critèresValeursDemandés.add(critère)
        erreur?.let { erreurReçue -> throw erreurReçue }
        return valeursFiltre
    }

    /** Indique qu'aucun article n'a de baisse de prix. */
    public override fun aBaisseDePrix(article: Article): Boolean = false
    }

/**
 * Faux modèle des favoris qui retient le titre des articles basculés.
 */
class FauxModèleFavoris : ModèleFavoris {
    val favorisBasculés = mutableListOf<String>()
    var erreur: ErreurDonnées? = null

    /** Indique qu'aucun article n'est favori. */
    public override suspend fun estFavori(article: Article): Boolean = false

    /** Retient l'article basculé et indique qu'il est maintenant favori. */
    public override suspend fun basculerFavori(article: Article): Boolean {
        erreur?.let { erreurReçue -> throw erreurReçue }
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
    var erreur: ErreurDonnées? = null

    /** Retient l'article ajouté au panier. */
    public override suspend fun ajouterAuPanier(article: Article) {
        erreur?.let { erreurReçue -> throw erreurReçue }
        articlesAjoutés.add(article.titre)
    }

    /** Ne fait rien : le catalogue ne retire pas d'article du panier. */
    public override suspend fun retirerDuPanier(article: Article) = Unit

    /** Retourne un panier vide. */
    public override suspend fun listerPanier(): List<Article> = emptyList()

    /** Retourne un total nul. */
    public override suspend fun calculerTotal(): Long = 0L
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
