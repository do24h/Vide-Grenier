package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Annonce
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.sourceDeDonnées.SourceDonnéesTest
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test
import org.mockito.Mockito

class ModèleAnnoncesTests {

    /** Crée une annonce indépendante d'Android. */
    fun créerAnnonce(titre: String, vendue: Boolean) = Annonce(
        article = Article(
            titre, 2000L, Taille.M, Catégorie.HAUTS, État.BON, "Simons",
            Genre.UNISEXE, "Veste bleue", "Vous", "Verdun", 45, 60, 500L
        ),
        estVendue = vendue,
        nombreFavoris = 3
    )

    /** Vérifie que seules les annonces actives sont retournées, dans leur ordre. */
    @Test
    fun `étant donné des annonces actives et vendues lorsquon liste les actives alors seules les actives restent dans leur ordre`() = runTest {
        val source = Mockito.mock(SourceDonnéesTest::class.java)
        val première = créerAnnonce("Veste", false)
        val vendue = créerAnnonce("Robe", true)
        val seconde = créerAnnonce("Jupe", false)
        Mockito.`when`(source.listerAnnonces()).thenReturn(listOf(première, vendue, seconde))

        Assert.assertEquals(
            listOf(première, seconde),
            ModèleAnnoncesStandard(source).listerAnnonces(vendues = false)
        )
    }

    /** Vérifie que seules les annonces vendues sont retournées. */
    @Test
    fun `étant donné des annonces actives et vendues lorsquon liste les vendues alors seules les vendues sont retournées`() = runTest {
        val source = Mockito.mock(SourceDonnéesTest::class.java)
        val active = créerAnnonce("Veste", false)
        val vendue = créerAnnonce("Robe", true)
        Mockito.`when`(source.listerAnnonces()).thenReturn(listOf(active, vendue))

        Assert.assertEquals(
            listOf(vendue),
            ModèleAnnoncesStandard(source).listerAnnonces(vendues = true)
        )
    }

    /** Vérifie une source sans annonce. */
    @Test
    fun `étant donné une source vide lorsquon liste les annonces alors la liste reste vide`() = runTest {
        val source = Mockito.mock(SourceDonnéesTest::class.java)
        Mockito.`when`(source.listerAnnonces()).thenReturn(emptyList())

        Assert.assertTrue(ModèleAnnoncesStandard(source).listerAnnonces(vendues = false).isEmpty())
    }

    /** Vérifie qu'une sélection sans correspondance retourne une liste vide. */
    @Test
    fun `étant donné seulement des annonces actives lorsquon liste les vendues alors la liste est vide`() = runTest {
        val source = Mockito.mock(SourceDonnéesTest::class.java)
        Mockito.`when`(source.listerAnnonces()).thenReturn(listOf(créerAnnonce("Veste", false)))

        Assert.assertTrue(ModèleAnnoncesStandard(source).listerAnnonces(vendues = true).isEmpty())
    }

    /** Vérifie que le modèle propage une erreur de lecture. */
    @Test
    fun `étant donné une source en erreur lorsquon liste les annonces alors lerreur est propagée`() = runTest {
        val source = Mockito.mock(SourceDonnéesTest::class.java)
        val erreur = IllegalStateException()
        Mockito.`when`(source.listerAnnonces()).thenThrow(erreur)

        try {
            ModèleAnnoncesStandard(source).listerAnnonces(vendues = false)
            Assert.fail()
        } catch (erreurReçue: IllegalStateException) {
            Assert.assertSame(erreur, erreurReçue)
        }
    }
}