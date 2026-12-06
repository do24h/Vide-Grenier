package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Annonce
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.sourceDeDonnées.SourceArticles
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test
import org.mockito.Mockito

class ModèleAnnoncesTests {

    /** Crée une annonce de test avec le titre et le statut demandés. */
    fun créerAnnonce(titre: String, vendue: Boolean) = Annonce(
        article = Article(
            titre, 2000L, Taille.M, Catégorie.HAUTS, État.BON, "Simons",
            Genre.UNISEXE, "Veste bleue", "Vous", "Verdun", 45, 60, 500L
        ),
        estVendue = vendue,
        nombreFavoris = 3
    )

    /** Vérifie que seules les annonces actives sont retournées dans leur ordre initial. */
    @Test
    fun `étant donné des annonces actives et vendues lorsquon liste les actives alors seules les actives restent dans leur ordre`() = runTest {
        val source = Mockito.mock(SourceArticles::class.java)
        val première = créerAnnonce("Veste", false)
        val vendue = créerAnnonce("Robe", true)
        val seconde = créerAnnonce("Jupe", false)
        Mockito.`when`(source.listerAnnonces()).thenReturn(listOf(première, vendue, seconde))

        Assert.assertEquals(
            listOf(première, seconde),
            ModèleAnnoncesStandard(source).listerAnnonces()
        )
    }

    /** Vérifie que les annonces vendues sont exclues du résultat. */
    @Test
    fun `étant donné seulement des annonces vendues lorsquon liste alors la liste est vide`() = runTest {
        val source = Mockito.mock(SourceArticles::class.java)
        val vendue = créerAnnonce("Robe", true)
        Mockito.`when`(source.listerAnnonces()).thenReturn(listOf(vendue))

        Assert.assertEquals(
            emptyList<Annonce>(),
            ModèleAnnoncesStandard(source).listerAnnonces()
        )
    }

    /** Vérifie que la liste reste vide lorsque la source ne contient aucune annonce. */
    @Test
    fun `étant donné une source vide lorsquon liste les annonces alors la liste reste vide`() = runTest {
        val source = Mockito.mock(SourceArticles::class.java)
        Mockito.`when`(source.listerAnnonces()).thenReturn(emptyList())

        Assert.assertTrue(ModèleAnnoncesStandard(source).listerAnnonces().isEmpty())
    }

    /** Vérifie que les annonces actives sont conservées. */
    @Test
    fun `étant donné seulement des annonces actives lorsquon liste alors elles sont conservées`() = runTest {
        val source = Mockito.mock(SourceArticles::class.java)
        Mockito.`when`(source.listerAnnonces()).thenReturn(listOf(créerAnnonce("Veste", false)))

        Assert.assertEquals(1, ModèleAnnoncesStandard(source).listerAnnonces().size)
    }

    /** Vérifie que le modèle propage les erreurs de la source. */
    @Test
    fun `étant donné une source en erreur lorsquon liste les annonces alors lerreur est propagée`() = runTest {
        val source = Mockito.mock(SourceArticles::class.java)
        val erreur = IllegalStateException()
        Mockito.`when`(source.listerAnnonces()).thenThrow(erreur)

        try {
            ModèleAnnoncesStandard(source).listerAnnonces()
            Assert.fail()
        } catch (erreurReçue: IllegalStateException) {
            Assert.assertSame(erreur, erreurReçue)
        }
    }
}
