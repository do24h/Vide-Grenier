package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourceDonnéesTest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État

class ModèleFavorisTests {

    public fun créerArticle(
        numéro: Long,
        prix: Long = 2000L,
        prixPrécédent: Long? = null
    ): Article {
        return Article(
            titre = "Article $numéro",
            prix = prix,
            taille = Taille.M,
            catégorie = Catégorie.HAUTS,
            état = État.BON,
            marque = "Nike",
            genre = Genre.FEMME,
            description = "Article en bon état",
            vendeur = "Vendeur",
            quartier = "Rosemont",
            largeurCm = 30,
            longueurCm = 50,
            prixLivraison = 500L,
            prixPrécédent = prixPrécédent
        )
    }

    @Test
    public fun `étant donné un article favori lorsqu'on vérifie son état alors le résultat est vrai`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val article = créerArticle(1L)

        Mockito.`when`(sourceDonnées.estFavori(article))
            .thenReturn(true)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.estFavori(article)

        assertTrue(résultat)
        Mockito.verify(sourceDonnées).estFavori(article)
    }

    @Test
    public fun `étant donné un article non favori lorsqu'on vérifie son état alors le résultat est faux`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val article = créerArticle(2L)

        Mockito.`when`(sourceDonnées.estFavori(article))
            .thenReturn(false)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.estFavori(article)

        assertFalse(résultat)
        Mockito.verify(sourceDonnées).estFavori(article)
    }

    @Test
    public fun `étant donné un article non favori lorsqu'on bascule son état alors il devient favori`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val article = créerArticle(1L)

        Mockito.`when`(sourceDonnées.basculerFavori(article))
            .thenReturn(true)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.basculerFavori(article)

        assertTrue(résultat)
        Mockito.verify(sourceDonnées).basculerFavori(article)
    }

    @Test
    public fun `étant donné un article favori lorsqu'on bascule son état alors il devient non favori`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val article = créerArticle(1L)

        Mockito.`when`(sourceDonnées.basculerFavori(article))
            .thenReturn(false)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.basculerFavori(article)

        assertFalse(résultat)
        Mockito.verify(sourceDonnées).basculerFavori(article)
    }
    @Test
    public fun `étant donné aucun article favori lorsqu'on liste les favoris alors la liste est vide`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.listerFavoris()

        assertTrue(résultat.isEmpty())
        Mockito.verify(sourceDonnées).listerFavoris()
    }

    @Test
    public fun `étant donné un article favori lorsqu'on liste les favoris alors cet article est retourné`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val article = créerArticle(1L)

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(listOf(article))

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.listerFavoris()

        assertEquals(listOf(article), résultat)
    }

    @Test
    public fun `étant donné plusieurs articles favoris lorsqu'on liste les favoris alors tous les articles sont retournés`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)
        val article3 = créerArticle(3L)

        val favoris = listOf(article1, article2, article3)

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(favoris)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.listerFavoris()

        assertEquals(favoris, résultat)
    }

    @Test
    public fun `étant donné un article favori lorsqu'on le retire alors la source bascule son état`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val article = créerArticle(1L)

        Mockito.`when`(sourceDonnées.estFavori(article))
            .thenReturn(true)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        modèle.retirerFavori(article)

        Mockito.verify(sourceDonnées).estFavori(article)
        Mockito.verify(sourceDonnées).basculerFavori(article)
    }

    @Test
    public fun `étant donné un article non favori lorsqu'on le retire alors la source ne bascule pas son état`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val article = créerArticle(1L)

        Mockito.`when`(sourceDonnées.estFavori(article))
            .thenReturn(false)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        modèle.retirerFavori(article)

        Mockito.verify(sourceDonnées).estFavori(article)
        Mockito.verify(sourceDonnées, Mockito.never())
            .basculerFavori(article)
    }

    @Test
    public fun `étant donné deux articles favoris lorsqu'on en retire un alors seul cet article est transmis`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)

        Mockito.`when`(sourceDonnées.estFavori(article1))
            .thenReturn(true)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        modèle.retirerFavori(article1)

        Mockito.verify(sourceDonnées).basculerFavori(article1)
        Mockito.verify(sourceDonnées, Mockito.never())
            .basculerFavori(article2)
    }
    @Test
    public fun `étant donné un prix inférieur au prix précédent lorsqu'on vérifie la baisse alors elle est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèleFavorisStandard(sourceDonnées)

        val article = créerArticle(
            1L,
            prix = 2000L,
            prixPrécédent = 3000L
        )

        assertTrue(modèle.aBaisseDePrix(article))
    }

    @Test
    public fun `étant donné un prix supérieur au prix précédent lorsqu'on vérifie la baisse alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèleFavorisStandard(sourceDonnées)

        val article = créerArticle(
            1L,
            prix = 3000L,
            prixPrécédent = 2000L
        )

        assertFalse(modèle.aBaisseDePrix(article))
    }

    @Test
    public fun `étant donné un prix égal au prix précédent lorsqu'on vérifie la baisse alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèleFavorisStandard(sourceDonnées)

        val article = créerArticle(
            1L,
            prix = 2000L,
            prixPrécédent = 2000L
        )

        assertFalse(modèle.aBaisseDePrix(article))
    }

    @Test
    public fun `étant donné un article sans prix précédent lorsqu'on vérifie la baisse alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèleFavorisStandard(sourceDonnées)

        val article = créerArticle(
            1L,
            prix = 2000L,
            prixPrécédent = null
        )

        assertFalse(modèle.aBaisseDePrix(article))
    }

    @Test
    public fun `étant donné un article avec une baisse de prix lorsqu'on vérifie plusieurs fois alors le résultat reste vrai`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèleFavorisStandard(sourceDonnées)

        val article = créerArticle(
            1L,
            prix = 1500L,
            prixPrécédent = 2500L
        )

        assertTrue(modèle.aBaisseDePrix(article))
        assertTrue(modèle.aBaisseDePrix(article))
    }
}
