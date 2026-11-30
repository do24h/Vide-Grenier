package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Utilisateur
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.sourceDeDonnées.SourceDonnéesTest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État

class ModèleCatalogueTests {

    /** Crée un article de test avec les caractéristiques demandées. */
    public fun créerArticle(
        numéro: Long,
        prix: Long = 2000L,
        taille: Taille = Taille.M,
        catégorie: Catégorie = Catégorie.HAUTS,
        marque: String = "Nike",
        genre: Genre = Genre.FEMME,
        prixPrécédent: Long? = null
    ): Article {
        return Article(
            titre = "Article $numéro",
            prix = prix,
            taille = taille,
            catégorie = catégorie,
            état = État.BON,
            marque = marque,
            genre = genre,
            description = "Article en bon état",
            vendeur = "Vendeur",
            quartier = "Rosemont",
            largeurCm = 30,
            longueurCm = 50,
            prixLivraison = 500L,
            prixPrécédent = prixPrécédent
        )
    }

    /** Vérifie que le catalogue vide retourne une liste vide. */
    @Test
    public fun `étant donné un catalogue vide lorsqu'on liste les articles alors la liste est vide`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertTrue(résultat.isEmpty())
    }

    /** Vérifie que l'ordre initial est conservé sans classement ni tri. */
    @Test
    public fun `étant donné plusieurs articles lorsqu'on les liste sans classement ni tri alors leur ordre est conservé`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L, prix = 3000L)
        val article2 = créerArticle(2L, prix = 1000L)
        val article3 = créerArticle(3L, prix = 2000L)

        val articles = listOf(article1, article2, article3)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(articles)

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(articles, résultat.map { it.article })
    }

    /** Vérifie que les catégories suivent l'ordre de l'enum : hauts, pantalons, robes. */
    @Test
    public fun `étant donné plusieurs catégories lorsqu'on classe les articles par catégorie alors elles suivent l'ordre de l'enum`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L, catégorie = Catégorie.PANTALONS)
        val article2 = créerArticle(2L, catégorie = Catégorie.HAUTS)
        val article3 = créerArticle(3L, catégorie = Catégorie.ROBES)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            critère = CritèreClassement.CATÉGORIE
        )

        assertEquals(
            listOf(article2, article1, article3),
            résultat.map { it.article }
        )
    }

    /** Vérifie l'ordre des tailles XS, S, M, L et XL. */
    @Test
    public fun `étant donné plusieurs tailles lorsqu'on classe les articles par taille alors elles suivent leur ordre naturel`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L, taille = Taille.XL)
        val article2 = créerArticle(2L, taille = Taille.M)
        val article3 = créerArticle(3L, taille = Taille.XS)
        val article4 = créerArticle(4L, taille = Taille.L)
        val article5 = créerArticle(5L, taille = Taille.S)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3, article4, article5))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            critère = CritèreClassement.TAILLE
        )

        assertEquals(
            listOf(article3, article5, article2, article4, article1),
            résultat.map { it.article }
        )
    }


    /** Vérifie le classement alphabétique des marques. */
    @Test
    public fun `étant donné plusieurs marques lorsqu'on classe les articles par marque alors elles sont en ordre alphabétique`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L, marque = "Nike")
        val article2 = créerArticle(2L, marque = "Adidas")
        val article3 = créerArticle(3L, marque = "Puma")

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            critère = CritèreClassement.MARQUE
        )

        assertEquals(
            listOf(article2, article1, article3),
            résultat.map { it.article }
        )
    }

    /** Vérifie que les genres suivent l'ordre de l'enum : femme, homme, unisexe. */
    @Test
    public fun `étant donné plusieurs genres lorsqu'on classe les articles par genre alors ils suivent l'ordre de l'enum`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L, genre = Genre.HOMME)
        val article2 = créerArticle(2L, genre = Genre.UNISEXE)
        val article3 = créerArticle(3L, genre = Genre.FEMME)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            critère = CritèreClassement.GENRE
        )

        assertEquals(
            listOf(article3, article1, article2),
            résultat.map { it.article }
        )
    }

    /** Vérifie le tri croissant des prix. */
    @Test
    public fun `étant donné plusieurs prix lorsqu'on trie les articles par prix croissant alors les moins chers sont en premier`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L, prix = 3000L)
        val article2 = créerArticle(2L, prix = 1000L)
        val article3 = créerArticle(3L, prix = 2000L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            ordrePrix = OrdrePrix.CROISSANT
        )

        assertEquals(
            listOf(article2, article3, article1),
            résultat.map { it.article }
        )
    }

    /** Vérifie le tri décroissant des prix. */
    @Test
    public fun `étant donné plusieurs prix lorsqu'on trie les articles par prix décroissant alors les plus chers sont en premier`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L, prix = 3000L)
        val article2 = créerArticle(2L, prix = 1000L)
        val article3 = créerArticle(3L, prix = 2000L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            ordrePrix = OrdrePrix.DÉCROISSANT
        )

        assertEquals(
            listOf(article1, article3, article2),
            résultat.map { it.article }
        )
    }

    /** Vérifie que le tri conserve l'ordre des prix identiques. */
    @Test
    public fun `étant donné des articles de même prix lorsqu'on les trie alors leur ordre est conservé`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L, prix = 2000L)
        val article2 = créerArticle(2L, prix = 2000L)
        val article3 = créerArticle(3L, prix = 2000L)

        val articles = listOf(article1, article2, article3)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(articles)

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            ordrePrix = OrdrePrix.CROISSANT
        )

        assertEquals(articles, résultat.map { it.article })
    }

    /** Vérifie le classement par catégorie suivi du tri croissant. */
    @Test
    public fun `étant donné plusieurs catégories et prix lorsqu'on classe puis trie par prix croissant alors chaque catégorie est triée`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L, prix = 4000L, catégorie = Catégorie.HAUTS)
        val article2 = créerArticle(2L, prix = 500L, catégorie = Catégorie.PANTALONS)
        val article3 = créerArticle(3L, prix = 2000L, catégorie = Catégorie.HAUTS)
        val article4 = créerArticle(4L, prix = 1000L, catégorie = Catégorie.PANTALONS)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3, article4))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            critère = CritèreClassement.CATÉGORIE,
            ordrePrix = OrdrePrix.CROISSANT
        )

        assertEquals(
            listOf(article3, article1, article2, article4),
            résultat.map { it.article }
        )
    }

    /** Vérifie le classement par catégorie suivi du tri décroissant. */
    @Test
    public fun `étant donné plusieurs catégories et prix lorsqu'on classe puis trie par prix décroissant alors chaque catégorie est triée`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L, prix = 2000L, catégorie = Catégorie.HAUTS)
        val article2 = créerArticle(2L, prix = 5000L, catégorie = Catégorie.PANTALONS)
        val article3 = créerArticle(3L, prix = 4000L, catégorie = Catégorie.HAUTS)
        val article4 = créerArticle(4L, prix = 6000L, catégorie = Catégorie.PANTALONS)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3, article4))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            critère = CritèreClassement.CATÉGORIE,
            ordrePrix = OrdrePrix.DÉCROISSANT
        )

        assertEquals(
            listOf(article3, article1, article4, article2),
            résultat.map { it.article }
        )
    }

    /** Vérifie qu'une baisse de prix est détectée. */
    @Test
    public fun `étant donné un prix inférieur au prix précédent lorsqu'on vérifie la baisse de prix alors elle est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val article = créerArticle(1L, prix = 2000L, prixPrécédent = 3000L)

        assertTrue(modèle.aBaisseDePrix(article))
    }

    /** Vérifie qu'une augmentation de prix n'est pas une baisse. */
    @Test
    public fun `étant donné un prix supérieur au prix précédent lorsqu'on vérifie la baisse de prix alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val article = créerArticle(1L, prix = 3000L, prixPrécédent = 2000L)

        assertFalse(modèle.aBaisseDePrix(article))
    }

    /** Vérifie qu'un prix inchangé n'est pas une baisse. */
    @Test
    public fun `étant donné un prix égal au prix précédent lorsqu'on vérifie la baisse de prix alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val article = créerArticle(1L, prix = 2000L, prixPrécédent = 2000L)

        assertFalse(modèle.aBaisseDePrix(article))
    }

    /** Vérifie qu'un prix précédent absent ne produit aucune baisse. */
    @Test
    public fun `étant donné un article sans prix précédent lorsqu'on vérifie la baisse de prix alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val article = créerArticle(1L, prix = 2000L, prixPrécédent = null)

        assertFalse(modèle.aBaisseDePrix(article))
    }

    /** Vérifie les états de baisse de prix dans le catalogue. */
    @Test
    public fun `étant donné des articles avec et sans baisse de prix lorsqu'on liste les articles alors leurs états sont corrects`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L, prix = 2000L, prixPrécédent = 3000L)
        val article2 = créerArticle(2L, prix = 2000L, prixPrécédent = 2000L)
        val article3 = créerArticle(3L, prix = 3000L, prixPrécédent = 2000L)
        val article4 = créerArticle(4L, prix = 2000L, prixPrécédent = null)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3, article4))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(
            listOf(true, false, false, false),
            résultat.map { it.aBaisseDePrix }
        )
    }

    /** Vérifie les états des favoris dans le catalogue. */
    @Test
    public fun `étant donné des articles favoris et non favoris lorsqu'on liste les articles alors leurs états sont corrects`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)
        val article3 = créerArticle(3L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(listOf(article1, article3))

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(
            listOf(true, false, true),
            résultat.map { it.estFavori }
        )
    }

    /** Vérifie que les articles ne sont pas favoris lorsque la liste est vide. */
    @Test
    public fun `étant donné aucun favori lorsqu'on liste les articles alors aucun article est marqué favori`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertTrue(résultat.none { it.estFavori })
    }

    /** Vérifie qu'un favori égal à un article du catalogue est reconnu. */
    @Test
    public fun `étant donné un favori égal à un article lorsqu'on liste les articles alors cet article est favori`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article = créerArticle(1L, prix = 2000L)
        val favori = article.copy()

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(listOf(favori))

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertTrue(résultat.single().estFavori)
        assertEquals(article, résultat.single().article)
    }

    /** Vérifie qu'un favori absent du catalogue n'est pas ajouté aux résultats. */
    @Test
    public fun `étant donné un favori absent du catalogue lorsqu'on liste les articles alors ce favori ne figure pas dans les résultats`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article = créerArticle(1L)
        val favori = créerArticle(2L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(listOf(favori))

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(1, résultat.size)
        assertEquals(article, résultat.single().article)
        assertFalse(résultat.single().estFavori)
    }

    /** Vérifie les états de favori et de baisse de prix ensemble. */
    @Test
    public fun `étant donné un article favori avec une baisse de prix lorsqu'on liste les articles alors les deux états sont vrais`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article = créerArticle(1L, prix = 2000L, prixPrécédent = 3000L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(
            listOf(
                ArticleCatalogue(
                    article = article,
                    estFavori = true,
                    aBaisseDePrix = true,
                    estDansPanier = false
                )
            ),
            résultat
        )
    }

    /** Vérifie que les articles présents dans le panier sont identifiés. */
    @Test
    public fun `étant donné des articles dans le panier lorsqu'on liste le catalogue alors leurs états sont corrects`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)
        val article3 = créerArticle(3L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(listOf(article1, article3))

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(
            listOf(true, false, true),
            résultat.map { it.estDansPanier }
        )
    }

    /** Vérifie qu'un panier vide ne marque aucun article. */
    @Test
    public fun `étant donné un panier vide lorsqu'on liste les articles alors aucun article est marqué dans le panier`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertTrue(résultat.none { it.estDansPanier })
    }

    /** Vérifie qu'un article du panier égal à un article du catalogue est reconnu. */
    @Test
    public fun `étant donné un article du panier égal à un article lorsqu'on liste les articles alors il est marqué dans le panier`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article = créerArticle(1L, prix = 2000L)
        val articlePanier = article.copy()

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(listOf(articlePanier))

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertTrue(résultat.single().estDansPanier)
        assertEquals(article, résultat.single().article)
    }

    /** Vérifie qu'un article du panier absent du catalogue n'est pas ajouté. */
    @Test
    public fun `étant donné un article du panier absent du catalogue lorsqu'on liste les articles alors il ne figure pas dans les résultats`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val article = créerArticle(1L)
        val articlePanier = créerArticle(2L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(listOf(articlePanier))

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(1, résultat.size)
        assertEquals(article, résultat.single().article)
        assertFalse(résultat.single().estDansPanier)
    }

    /** Vérifie que le modèle demande les articles non triés à la source. */
    @Test
    public fun `étant donné un ordre de tri lorsqu'on liste les articles alors le modèle demande les articles non triés à la source`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        modèle.listerArticles(
            ordrePrix = OrdrePrix.CROISSANT
        )

        Mockito.verify(sourceDonnées).listerArticles(false)

        Mockito.verify(sourceDonnées, Mockito.never())
            .listerArticles(true)

        Mockito.verify(sourceDonnées).listerFavoris()
        Mockito.verify(sourceDonnées).listerPanier()
    }


    /** Vérifie que seul l'article de la catégorie filtrée est retourné. */
    @Test
    public fun `étant donné un filtre de catégorie lorsqu'on liste les articles alors seuls les articles de cette catégorie sont retournés`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val haut = créerArticle(1L, catégorie = Catégorie.HAUTS)
        val pantalon = créerArticle(2L, catégorie = Catégorie.PANTALONS)

        Mockito.`when`(sourceDonnées.listerArticles(false)).thenReturn(listOf(haut, pantalon))
        Mockito.`when`(sourceDonnées.listerFavoris()).thenReturn(emptyList())
        Mockito.`when`(sourceDonnées.listerPanier()).thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            filtres = listOf(FiltreCatalogue.ParCatégorie(Catégorie.HAUTS))
        )

        assertEquals(listOf(haut), résultat.map { it.article })
    }

    /** Vérifie que l'article doit respecter tous les filtres à la fois. */
    @Test
    public fun `étant donné un filtre de catégorie et un filtre de taille lorsqu'on liste les articles alors seuls les articles qui respectent les deux sont retournés`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        val hautM = créerArticle(1L, taille = Taille.M, catégorie = Catégorie.HAUTS)
        val hautL = créerArticle(2L, taille = Taille.L, catégorie = Catégorie.HAUTS)
        val pantalonM = créerArticle(3L, taille = Taille.M, catégorie = Catégorie.PANTALONS)

        Mockito.`when`(sourceDonnées.listerArticles(false)).thenReturn(listOf(hautM, hautL, pantalonM))
        Mockito.`when`(sourceDonnées.listerFavoris()).thenReturn(emptyList())
        Mockito.`when`(sourceDonnées.listerPanier()).thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            filtres = listOf(
                FiltreCatalogue.ParCatégorie(Catégorie.HAUTS),
                FiltreCatalogue.ParTaille(Taille.M)
            )
        )

        assertEquals(listOf(hautM), résultat.map { it.article })
    }

    /** Vérifie qu'un filtre sans article correspondant donne une liste vide. */
    @Test
    public fun `étant donné un filtre sans article correspondant lorsqu'on liste les articles alors la liste est vide`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        Mockito.`when`(sourceDonnées.listerArticles(false)).thenReturn(listOf(créerArticle(1L)))
        Mockito.`when`(sourceDonnées.listerFavoris()).thenReturn(emptyList())
        Mockito.`when`(sourceDonnées.listerPanier()).thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val résultat = modèle.listerArticles(
            filtres = listOf(FiltreCatalogue.ParGenre(Genre.HOMME))
        )

        assertTrue(résultat.isEmpty())
    }

    /** Vérifie que chaque catégorie est proposée avec son nombre d'articles, même à zéro. */
    @Test
    public fun `étant donné des articles lorsqu'on liste les valeurs de catégorie alors chaque catégorie a son nombre d'articles`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        Mockito.`when`(sourceDonnées.listerArticles(false)).thenReturn(
            listOf(
                créerArticle(1L, catégorie = Catégorie.HAUTS),
                créerArticle(2L, catégorie = Catégorie.HAUTS),
                créerArticle(3L, catégorie = Catégorie.PANTALONS)
            )
        )

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val valeurs = modèle.listerValeursFiltre(CritèreClassement.CATÉGORIE)

        assertEquals(
            listOf(
                ValeurFiltre(FiltreCatalogue.ParCatégorie(Catégorie.HAUTS), 2),
                ValeurFiltre(FiltreCatalogue.ParCatégorie(Catégorie.PANTALONS), 1),
                ValeurFiltre(FiltreCatalogue.ParCatégorie(Catégorie.ROBES), 0),
                ValeurFiltre(FiltreCatalogue.ParCatégorie(Catégorie.ACCESSOIRES), 0)
            ),
            valeurs
        )
    }

    /** Vérifie que les marques proposées sont celles du catalogue, sans doublon et en ordre alphabétique. */
    @Test
    public fun `étant donné plusieurs marques lorsqu'on liste les valeurs de marque alors elles sont uniques et en ordre alphabétique`() = runTest {
        val sourceDonnées = créerSourceDonnées()

        Mockito.`when`(sourceDonnées.listerArticles(false)).thenReturn(
            listOf(
                créerArticle(1L, marque = "Nike"),
                créerArticle(2L, marque = "Adidas"),
                créerArticle(3L, marque = "Nike")
            )
        )

        val modèle = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        val valeurs = modèle.listerValeursFiltre(CritèreClassement.MARQUE)

        assertEquals(
            listOf(
                ValeurFiltre(FiltreCatalogue.ParMarque("Adidas"), 1),
                ValeurFiltre(FiltreCatalogue.ParMarque("Nike"), 2)
            ),
            valeurs
        )
    }
    /** Prépare une source dont l'utilisateur connecté n'est pas en vacances. */
    public suspend fun créerSourceDonnées(): SourceDonnéesTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        Mockito.`when`(sourceDonnées.obtenirUtilisateurConnecté())
            .thenReturn(Utilisateur("Vendeur", null, false))
        return sourceDonnées
    }
}
