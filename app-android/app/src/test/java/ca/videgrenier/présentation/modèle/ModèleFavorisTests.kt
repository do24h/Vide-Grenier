package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito

class ModèleFavorisTests {

    public fun créerArticle(
        identifiant: Long,
        prix: Double = 20.0,
        prixPrecedent: Double? = null
    ): Article {
        return Article(
            identifiant = identifiant,
            titre = "Article $identifiant",
            prix = prix,
            taille = "M",
            categorie = "Chandails",
            etat = "Bon état",
            marque = "Nike",
            genre = "Femme",
            description = "Article en bon état",
            vendeur = "Vendeur",
            quartier = "Rosemont",
            largeurCm = 30,
            longueurCm = 50,
            prixLivraison = 5.0,
            prixPrecedent = prixPrecedent
        )
    }

    @Test
    public fun `étant donné un article favori lorsqu'on vérifie son état alors le résultat est vrai`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.estFavori(1L))
            .thenReturn(true)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.estFavori(1L)

        assertTrue(résultat)
        Mockito.verify(sourceDonnées).estFavori(1L)
    }

    @Test
    public fun `étant donné un article non favori lorsqu'on vérifie son état alors le résultat est faux`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.estFavori(2L))
            .thenReturn(false)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.estFavori(2L)

        assertFalse(résultat)
        Mockito.verify(sourceDonnées).estFavori(2L)
    }

    @Test
    public fun `étant donné un article non favori lorsqu'on bascule son état alors il devient favori`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.basculerFavori(1L))
            .thenReturn(true)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.basculerFavori(1L)

        assertTrue(résultat)
        Mockito.verify(sourceDonnées).basculerFavori(1L)
    }

    @Test
    public fun `étant donné un article favori lorsqu'on bascule son état alors il devient non favori`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.basculerFavori(1L))
            .thenReturn(false)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.basculerFavori(1L)

        assertFalse(résultat)
        Mockito.verify(sourceDonnées).basculerFavori(1L)
    }

    @Test
    public fun `étant donné aucun article favori lorsqu'on liste les favoris alors la liste est vide`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.listerFavoris()

        assertTrue(résultat.isEmpty())
        Mockito.verify(sourceDonnées).listerFavoris()
    }

    @Test
    public fun `étant donné un article favori lorsqu'on liste les favoris alors cet article est retourné`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val article = créerArticle(1L)

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(listOf(article))

        val modèle = ModèleFavorisStandard(sourceDonnées)

        val résultat = modèle.listerFavoris()

        assertEquals(listOf(article), résultat)
    }

    @Test
    public fun `étant donné plusieurs articles favoris lorsqu'on liste les favoris alors tous les articles sont retournés`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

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
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.estFavori(1L))
            .thenReturn(true)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        modèle.retirerFavori(1L)

        Mockito.verify(sourceDonnées).estFavori(1L)
        Mockito.verify(sourceDonnées).basculerFavori(1L)
    }

    @Test
    public fun `étant donné un article non favori lorsqu'on le retire alors la source ne bascule pas son état`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.estFavori(1L))
            .thenReturn(false)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        modèle.retirerFavori(1L)

        Mockito.verify(sourceDonnées).estFavori(1L)
        Mockito.verify(sourceDonnées, Mockito.never())
            .basculerFavori(1L)
    }

    @Test
    public fun `étant donné deux articles favoris lorsqu'on en retire un alors seul son identifiant est transmis`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.estFavori(1L))
            .thenReturn(true)

        val modèle = ModèleFavorisStandard(sourceDonnées)

        modèle.retirerFavori(1L)

        Mockito.verify(sourceDonnées).basculerFavori(1L)
        Mockito.verify(sourceDonnées, Mockito.never())
            .basculerFavori(2L)
    }

    @Test
    public fun `étant donné un prix inférieur au prix précédent lorsqu'on vérifie la baisse alors elle est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val modèle = ModèleFavorisStandard(sourceDonnées)

        val article = créerArticle(
            1L,
            prix = 20.0,
            prixPrecedent = 30.0
        )

        assertTrue(modèle.aBaisseDePrix(article))
    }

    @Test
    public fun `étant donné un prix supérieur au prix précédent lorsqu'on vérifie la baisse alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val modèle = ModèleFavorisStandard(sourceDonnées)

        val article = créerArticle(
            1L,
            prix = 30.0,
            prixPrecedent = 20.0
        )

        assertFalse(modèle.aBaisseDePrix(article))
    }

    @Test
    public fun `étant donné un prix égal au prix précédent lorsqu'on vérifie la baisse alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val modèle = ModèleFavorisStandard(sourceDonnées)

        val article = créerArticle(
            1L,
            prix = 20.0,
            prixPrecedent = 20.0
        )

        assertFalse(modèle.aBaisseDePrix(article))
    }

    @Test
    public fun `étant donné un article sans prix précédent lorsqu'on vérifie la baisse alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val modèle = ModèleFavorisStandard(sourceDonnées)

        val article = créerArticle(
            1L,
            prix = 20.0,
            prixPrecedent = null
        )

        assertFalse(modèle.aBaisseDePrix(article))
    }

    @Test
    public fun `étant donné un article avec une baisse de prix lorsqu'on vérifie plusieurs fois alors le résultat reste vrai`() {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val modèle = ModèleFavorisStandard(sourceDonnées)

        val article = créerArticle(
            1L,
            prix = 15.0,
            prixPrecedent = 25.0
        )

        assertTrue(modèle.aBaisseDePrix(article))
        assertTrue(modèle.aBaisseDePrix(article))
    }
}
