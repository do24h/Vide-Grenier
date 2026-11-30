package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourceDonnéesTest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État

class ModèlePanierTests {

    public fun créerArticle(
        numéro: Long,
        prix: Long = 2000L,
        prixLivraison: Long = 500L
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
            prixLivraison = prixLivraison
        )
    }

    @Test
    public fun `étant donné un article lorsqu'on l'ajoute au panier alors la source reçoit cet article`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèlePanierStandard(sourceDonnées)
        val article = créerArticle(1L)

        modèle.ajouterAuPanier(article)

        Mockito.verify(sourceDonnées).ajouterAuPanier(article)
    }

    @Test
    public fun `étant donné plusieurs articles lorsqu'on les ajoute au panier alors chaque ajout est transmis`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèlePanierStandard(sourceDonnées)
        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)
        val article3 = créerArticle(3L)

        modèle.ajouterAuPanier(article1)
        modèle.ajouterAuPanier(article2)
        modèle.ajouterAuPanier(article3)

        Mockito.verify(sourceDonnées).ajouterAuPanier(article1)
        Mockito.verify(sourceDonnées).ajouterAuPanier(article2)
        Mockito.verify(sourceDonnées).ajouterAuPanier(article3)
    }

    @Test
    public fun `étant donné un article lorsqu'on le retire du panier alors la source reçoit cet article`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèlePanierStandard(sourceDonnées)
        val article = créerArticle(1L)

        modèle.retirerDuPanier(article)

        Mockito.verify(sourceDonnées).retirerDuPanier(article)
    }

    @Test
    public fun `étant donné plusieurs articles lorsqu'on les retire du panier alors chaque retrait est transmis`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèlePanierStandard(sourceDonnées)
        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)

        modèle.retirerDuPanier(article1)
        modèle.retirerDuPanier(article2)

        Mockito.verify(sourceDonnées).retirerDuPanier(article1)
        Mockito.verify(sourceDonnées).retirerDuPanier(article2)
    }

    @Test
    public fun `étant donné un ajout suivi d'un retrait lorsqu'on utilise le panier alors les deux opérations sont transmises dans l'ordre`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèlePanierStandard(sourceDonnées)
        val article = créerArticle(1L)

        modèle.ajouterAuPanier(article)
        modèle.retirerDuPanier(article)

        val ordre = Mockito.inOrder(sourceDonnées)

        ordre.verify(sourceDonnées).ajouterAuPanier(article)
        ordre.verify(sourceDonnées).retirerDuPanier(article)
    }
    @Test
    public fun `étant donné un panier vide lorsqu'on liste les articles alors une liste vide est retournée`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèlePanierStandard(sourceDonnées)

        val résultat = modèle.listerPanier()

        assertTrue(résultat.isEmpty())
        Mockito.verify(sourceDonnées).listerPanier()
    }

    @Test
    public fun `étant donné un article dans le panier lorsqu'on liste les articles alors cet article est retourné`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val article = créerArticle(1L)

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(listOf(article))

        val modèle = ModèlePanierStandard(sourceDonnées)

        val résultat = modèle.listerPanier()

        assertEquals(listOf(article), résultat)
    }

    @Test
    public fun `étant donné plusieurs articles dans le panier lorsqu'on les liste alors tous les articles sont retournés`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        val articles = listOf(
            créerArticle(1L),
            créerArticle(2L),
            créerArticle(3L)
        )

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(articles)

        val modèle = ModèlePanierStandard(sourceDonnées)

        val résultat = modèle.listerPanier()

        assertEquals(articles, résultat)
    }

    @Test
    public fun `étant donné un panier vide lorsqu'on calcule le total alors le résultat est zéro`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèlePanierStandard(sourceDonnées)

        val total = modèle.calculerTotal()

        assertEquals(0L, total)
    }

    @Test
    public fun `étant donné un article avec livraison lorsqu'on calcule le total alors le prix et la livraison sont additionnés`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        val article = créerArticle(
            `numéro` = 1L,
            prix = 2000L,
            prixLivraison = 500L
        )

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(listOf(article))

        val modèle = ModèlePanierStandard(sourceDonnées)

        val total = modèle.calculerTotal()

        assertEquals(2500L, total)
    }

    @Test
    public fun `étant donné un article avec livraison gratuite lorsqu'on calcule le total alors seul son prix est compté`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        val article = créerArticle(
            `numéro` = 1L,
            prix = 3000L,
            prixLivraison = 0L
        )

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(listOf(article))

        val modèle = ModèlePanierStandard(sourceDonnées)

        val total = modèle.calculerTotal()

        assertEquals(3000L, total)
    }

    @Test
    public fun `étant donné plusieurs articles avec livraison lorsqu'on calcule le total alors tous les prix et frais sont additionnés`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        val articles = listOf(
            créerArticle(1L, prix = 2000L, prixLivraison = 500L),
            créerArticle(2L, prix = 3000L, prixLivraison = 700L),
            créerArticle(3L, prix = 1500L, prixLivraison = 300L)
        )

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(articles)

        val modèle = ModèlePanierStandard(sourceDonnées)

        val total = modèle.calculerTotal()

        assertEquals(8000L, total)
    }

    @Test
    public fun `étant donné plusieurs articles sans frais de livraison lorsqu'on calcule le total alors les prix sont additionnés`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        val articles = listOf(
            créerArticle(1L, prix = 1000L, prixLivraison = 0L),
            créerArticle(2L, prix = 2000L, prixLivraison = 0L),
            créerArticle(3L, prix = 3000L, prixLivraison = 0L)
        )

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(articles)

        val modèle = ModèlePanierStandard(sourceDonnées)

        val total = modèle.calculerTotal()

        assertEquals(6000L, total)
    }

    @Test
    public fun `étant donné des prix décimaux lorsqu'on calcule le total alors les montants sont correctement additionnés`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        val articles = listOf(
            créerArticle(1L, prix = 1999L, prixLivraison = 450L),
            créerArticle(2L, prix = 1025L, prixLivraison = 275L)
        )

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(articles)

        val modèle = ModèlePanierStandard(sourceDonnées)

        val total = modèle.calculerTotal()

        assertEquals(3749L, total)
    }

    @Test
    public fun `étant donné un panier modifié lorsqu'on recalcule le total alors le nouveau contenu est utilisé`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        val article1 = créerArticle(1L, prix = 2000L, prixLivraison = 500L)
        val article2 = créerArticle(2L, prix = 3000L, prixLivraison = 500L)

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(
                listOf(article1),
                listOf(article1, article2)
            )

        val modèle = ModèlePanierStandard(sourceDonnées)

        val premierTotal = modèle.calculerTotal()
        val deuxièmeTotal = modèle.calculerTotal()

        assertEquals(2500L, premierTotal)
        assertEquals(6000L, deuxièmeTotal)

        Mockito.verify(sourceDonnées, Mockito.times(2))
            .listerPanier()
    }

    @Test
    public fun `étant donné un article retiré du panier lorsqu'on recalcule le total alors son prix n'est plus compté`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        val article1 = créerArticle(1L, prix = 2000L, prixLivraison = 500L)
        val article2 = créerArticle(2L, prix = 3000L, prixLivraison = 500L)

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(
                listOf(article1, article2),
                listOf(article1)
            )

        val modèle = ModèlePanierStandard(sourceDonnées)

        val totalAvant = modèle.calculerTotal()

        modèle.retirerDuPanier(article2)

        val totalAprès = modèle.calculerTotal()

        assertEquals(6000L, totalAvant)
        assertEquals(2500L, totalAprès)

        Mockito.verify(sourceDonnées).retirerDuPanier(article2)
    }
}
