package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito

class ModèleDétailTests {

    public fun créerArticle(identifiant: Long): Article {
        return Article(
            identifiant = identifiant,
            titre = "Article $identifiant",
            prix = 20.0,
            taille = "M",
            catégorie = "Chandails",
            état = "Bon état",
            marque = "Nike",
            genre = "Femme",
            description = "Article en bon état",
            vendeur = "Vendeur",
            quartier = "Rosemont",
            largeurCm = 30,
            longueurCm = 50,
            prixLivraison = 5.0
        )
    }

    @Test
    public fun `étant donné un article existant lorsqu'on recherche son identifiant alors le résultat est trouvé`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val article = créerArticle(1L)

        Mockito.`when`(sourceDonnées.trouverArticleParIdentifiant(1L))
            .thenReturn(article)

        val modèle = ModèleDétailStandard(sourceDonnées)

        val résultat = modèle.obtenirArticle(1L)

        assertTrue(résultat is RésultatArticle.Trouve)
    }

    @Test
    public fun `étant donné un article existant lorsqu'on le recherche alors le bon article est retourné`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val article = créerArticle(2L)

        Mockito.`when`(sourceDonnées.trouverArticleParIdentifiant(2L))
            .thenReturn(article)

        val modèle = ModèleDétailStandard(sourceDonnées)

        val résultat = modèle.obtenirArticle(2L)

        assertEquals(
            RésultatArticle.Trouve(article),
            résultat
        )
    }

    @Test
    public fun `étant donné un article inexistant lorsqu'on recherche son identifiant alors le résultat est introuvable`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.trouverArticleParIdentifiant(99L))
            .thenReturn(null)

        val modèle = ModèleDétailStandard(sourceDonnées)

        val résultat = modèle.obtenirArticle(99L)

        assertSame(RésultatArticle.Introuvable, résultat)
    }

    @Test
    public fun `étant donné un article existant lorsqu'on le recherche alors son identifiant est transmis à la source`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val article = créerArticle(5L)

        Mockito.`when`(sourceDonnées.trouverArticleParIdentifiant(5L))
            .thenReturn(article)

        val modèle = ModèleDétailStandard(sourceDonnées)

        modèle.obtenirArticle(5L)

        Mockito.verify(sourceDonnées)
            .trouverArticleParIdentifiant(5L)
    }

    @Test
    public fun `étant donné un article inexistant lorsqu'on le recherche alors son identifiant est transmis à la source`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.trouverArticleParIdentifiant(100L))
            .thenReturn(null)

        val modèle = ModèleDétailStandard(sourceDonnées)

        modèle.obtenirArticle(100L)

        Mockito.verify(sourceDonnées)
            .trouverArticleParIdentifiant(100L)
    }

    @Test
    public fun `étant donné un article trouvé lorsqu'on obtient le résultat alors toutes ses informations sont conservées`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article = créerArticle(10L).copy(
            titre = "Manteau d'hiver",
            prix = 45.0,
            taille = "L",
            marque = "Adidas"
        )

        Mockito.`when`(sourceDonnées.trouverArticleParIdentifiant(10L))
            .thenReturn(article)

        val modèle = ModèleDétailStandard(sourceDonnées)

        val résultat = modèle.obtenirArticle(10L)

        assertTrue(résultat is RésultatArticle.Trouve)

        val articleRetourné = (résultat as RésultatArticle.Trouve).article

        assertEquals(article, articleRetourné)
        assertEquals("Manteau d'hiver", articleRetourné.titre)
        assertEquals(45.0, articleRetourné.prix, 0.0)
        assertEquals("L", articleRetourné.taille)
        assertEquals("Adidas", articleRetourné.marque)
    }

    @Test
    public fun `étant donné deux identifiants différents lorsqu'on recherche les articles alors chaque résultat correspond à son identifiant`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)

        Mockito.`when`(sourceDonnées.trouverArticleParIdentifiant(1L))
            .thenReturn(article1)

        Mockito.`when`(sourceDonnées.trouverArticleParIdentifiant(2L))
            .thenReturn(article2)

        val modèle = ModèleDétailStandard(sourceDonnées)

        val résultat1 = modèle.obtenirArticle(1L)
        val résultat2 = modèle.obtenirArticle(2L)

        assertEquals(RésultatArticle.Trouve(article1), résultat1)
        assertEquals(RésultatArticle.Trouve(article2), résultat2)
    }

    @Test
    public fun `étant donné un article trouvé puis absent lorsqu'on effectue deux recherches alors les résultats sont indépendants`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article = créerArticle(1L)

        Mockito.`when`(sourceDonnées.trouverArticleParIdentifiant(1L))
            .thenReturn(article)

        Mockito.`when`(sourceDonnées.trouverArticleParIdentifiant(99L))
            .thenReturn(null)

        val modèle = ModèleDétailStandard(sourceDonnées)

        val résultatTrouvé = modèle.obtenirArticle(1L)
        val résultatIntrouvable = modèle.obtenirArticle(99L)

        assertEquals(RésultatArticle.Trouve(article), résultatTrouvé)
        assertSame(RésultatArticle.Introuvable, résultatIntrouvable)
    }
}
