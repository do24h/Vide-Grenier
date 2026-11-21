package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito

class ModèleCatalogueTests {

    /** Crée un article de test avec les caractéristiques demandées. */
    public fun créerArticle(
        identifiant: Long,
        prix: Double = 20.0,
        taille: String = "M",
        catégorie: String = "Chandails",
        marque: String = "Nike",
        genre: String = "Femme",
        prixPrécédent: Double? = null
    ): Article {
        return Article(
            identifiant = identifiant,
            titre = "Article $identifiant",
            prix = prix,
            taille = taille,
            catégorie = catégorie,
            état = "Bon état",
            marque = marque,
            genre = genre,
            description = "Article en bon état",
            vendeur = "Vendeur",
            quartier = "Rosemont",
            largeurCm = 30,
            longueurCm = 50,
            prixLivraison = 5.0,
            prixPrécédent = prixPrécédent
        )
    }

    /** Vérifie que le catalogue vide retourne une liste vide. */
    @Test
    public fun `étant donné un catalogue vide lorsqu'on liste les articles alors la liste est vide`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles()

        assertTrue(résultat.isEmpty())
    }

    /** Vérifie que l'ordre initial est conservé sans classement ni tri. */
    @Test
    public fun `étant donné plusieurs articles lorsqu'on les liste sans classement ni tri alors leur ordre est conservé`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, prix = 30.0)
        val article2 = créerArticle(2L, prix = 10.0)
        val article3 = créerArticle(3L, prix = 20.0)

        val articles = listOf(article1, article2, article3)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(articles)

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(articles, résultat.map { it.article })
    }

    /** Vérifie le classement alphabétique des catégories. */
    @Test
    public fun `étant donné plusieurs catégories lorsqu'on classe les articles par catégorie alors elles sont en ordre alphabétique`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, catégorie = "Pantalons")
        val article2 = créerArticle(2L, catégorie = "Chandails")
        val article3 = créerArticle(3L, catégorie = "Manteaux")

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles(
            critère = CritèreClassement.CATÉGORIE
        )

        assertEquals(
            listOf(article2, article3, article1),
            résultat.map { it.article }
        )
    }

    /** Vérifie l'ordre des tailles XS, S, M, L et XL. */
    @Test
    public fun `étant donné plusieurs tailles lorsqu'on classe les articles par taille alors elles suivent leur ordre naturel`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, taille = "XL")
        val article2 = créerArticle(2L, taille = "M")
        val article3 = créerArticle(3L, taille = "XS")
        val article4 = créerArticle(4L, taille = "L")
        val article5 = créerArticle(5L, taille = "S")

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3, article4, article5))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles(
            critère = CritèreClassement.TAILLE
        )

        assertEquals(
            listOf(article3, article5, article2, article4, article1),
            résultat.map { it.article }
        )
    }

    /** Vérifie que les tailles inconnues sont placées à la fin. */
    @Test
    public fun `étant donné une taille inconnue lorsqu'on classe les articles par taille alors elle est placée à la fin`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, taille = "XXL")
        val article2 = créerArticle(2L, taille = "M")
        val article3 = créerArticle(3L, taille = "XS")
        val article4 = créerArticle(4L, taille = "XL")

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3, article4))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles(
            critère = CritèreClassement.TAILLE
        )

        assertEquals(
            listOf(article3, article2, article4, article1),
            résultat.map { it.article }
        )
    }

    /** Vérifie le classement alphabétique des marques. */
    @Test
    public fun `étant donné plusieurs marques lorsqu'on classe les articles par marque alors elles sont en ordre alphabétique`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, marque = "Nike")
        val article2 = créerArticle(2L, marque = "Adidas")
        val article3 = créerArticle(3L, marque = "Puma")

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles(
            critère = CritèreClassement.MARQUE
        )

        assertEquals(
            listOf(article2, article1, article3),
            résultat.map { it.article }
        )
    }

    /** Vérifie le classement alphabétique des genres. */
    @Test
    public fun `étant donné plusieurs genres lorsqu'on classe les articles par genre alors ils sont en ordre alphabétique`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, genre = "Homme")
        val article2 = créerArticle(2L, genre = "Unisexe")
        val article3 = créerArticle(3L, genre = "Femme")

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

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
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, prix = 30.0)
        val article2 = créerArticle(2L, prix = 10.0)
        val article3 = créerArticle(3L, prix = 20.0)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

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
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, prix = 30.0)
        val article2 = créerArticle(2L, prix = 10.0)
        val article3 = créerArticle(3L, prix = 20.0)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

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
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, prix = 20.0)
        val article2 = créerArticle(2L, prix = 20.0)
        val article3 = créerArticle(3L, prix = 20.0)

        val articles = listOf(article1, article2, article3)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(articles)

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles(
            ordrePrix = OrdrePrix.CROISSANT
        )

        assertEquals(articles, résultat.map { it.article })
    }

    /** Vérifie le classement par catégorie suivi du tri croissant. */
    @Test
    public fun `étant donné plusieurs catégories et prix lorsqu'on classe puis trie par prix croissant alors chaque catégorie est triée`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, prix = 40.0, catégorie = "Chandails")
        val article2 = créerArticle(2L, prix = 5.0, catégorie = "Pantalons")
        val article3 = créerArticle(3L, prix = 20.0, catégorie = "Chandails")
        val article4 = créerArticle(4L, prix = 10.0, catégorie = "Pantalons")

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3, article4))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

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
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, prix = 20.0, catégorie = "Chandails")
        val article2 = créerArticle(2L, prix = 50.0, catégorie = "Pantalons")
        val article3 = créerArticle(3L, prix = 40.0, catégorie = "Chandails")
        val article4 = créerArticle(4L, prix = 60.0, catégorie = "Pantalons")

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3, article4))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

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
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val article = créerArticle(1L, prix = 20.0, prixPrécédent = 30.0)

        assertTrue(modèle.aBaisseDePrix(article))
    }

    /** Vérifie qu'une augmentation de prix n'est pas une baisse. */
    @Test
    public fun `étant donné un prix supérieur au prix précédent lorsqu'on vérifie la baisse de prix alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val article = créerArticle(1L, prix = 30.0, prixPrécédent = 20.0)

        assertFalse(modèle.aBaisseDePrix(article))
    }

    /** Vérifie qu'un prix inchangé n'est pas une baisse. */
    @Test
    public fun `étant donné un prix égal au prix précédent lorsqu'on vérifie la baisse de prix alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val article = créerArticle(1L, prix = 20.0, prixPrécédent = 20.0)

        assertFalse(modèle.aBaisseDePrix(article))
    }

    /** Vérifie qu'un prix précédent absent ne produit aucune baisse. */
    @Test
    public fun `étant donné un article sans prix précédent lorsqu'on vérifie la baisse de prix alors aucune baisse est détectée`() {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val article = créerArticle(1L, prix = 20.0, prixPrécédent = null)

        assertFalse(modèle.aBaisseDePrix(article))
    }

    /** Vérifie les états de baisse de prix dans le catalogue. */
    @Test
    public fun `étant donné des articles avec et sans baisse de prix lorsqu'on liste les articles alors leurs états sont corrects`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L, prix = 20.0, prixPrécédent = 30.0)
        val article2 = créerArticle(2L, prix = 20.0, prixPrécédent = 20.0)
        val article3 = créerArticle(3L, prix = 30.0, prixPrécédent = 20.0)
        val article4 = créerArticle(4L, prix = 20.0, prixPrécédent = null)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3, article4))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(
            listOf(true, false, false, false),
            résultat.map { it.aBaisseDePrix }
        )
    }

    /** Vérifie les états des favoris dans le catalogue. */
    @Test
    public fun `étant donné des articles favoris et non favoris lorsqu'on liste les articles alors leurs états sont corrects`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)
        val article3 = créerArticle(3L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(listOf(article1, article3))

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(
            listOf(true, false, true),
            résultat.map { it.estFavori }
        )
    }

    /** Vérifie que les articles ne sont pas favoris lorsque la liste est vide. */
    @Test
    public fun `étant donné aucun favori lorsqu'on liste les articles alors aucun article est marqué favori`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles()

        assertTrue(résultat.none { it.estFavori })
    }

    /** Vérifie que les favoris sont reconnus par leur identifiant. */
    @Test
    public fun `étant donné un favori ayant le même identifiant qu'un article lorsqu'on liste les articles alors cet article est favori`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article = créerArticle(1L, prix = 20.0)
        val favori = article.copy(prix = 30.0)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(listOf(favori))

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles()

        assertTrue(résultat.single().estFavori)
        assertEquals(article, résultat.single().article)
    }

    /** Vérifie qu'un favori absent du catalogue n'est pas ajouté aux résultats. */
    @Test
    public fun `étant donné un favori absent du catalogue lorsqu'on liste les articles alors ce favori ne figure pas dans les résultats`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article = créerArticle(1L)
        val favori = créerArticle(2L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(listOf(favori))

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(1, résultat.size)
        assertEquals(article, résultat.single().article)
        assertFalse(résultat.single().estFavori)
    }

    /** Vérifie les états de favori et de baisse de prix ensemble. */
    @Test
    public fun `étant donné un article favori avec une baisse de prix lorsqu'on liste les articles alors les deux états sont vrais`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article = créerArticle(1L, prix = 20.0, prixPrécédent = 30.0)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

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
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)
        val article3 = créerArticle(3L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2, article3))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(listOf(article1, article3))

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(
            listOf(true, false, true),
            résultat.map { it.estDansPanier }
        )
    }

    /** Vérifie qu'un panier vide ne marque aucun article. */
    @Test
    public fun `étant donné un panier vide lorsqu'on liste les articles alors aucun article est marqué dans le panier`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article1 = créerArticle(1L)
        val article2 = créerArticle(2L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article1, article2))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles()

        assertTrue(résultat.none { it.estDansPanier })
    }

    /** Vérifie que le panier reconnaît un article par son identifiant. */
    @Test
    public fun `étant donné un article du panier avec le même identifiant lorsqu'on liste les articles alors il est marqué dans le panier`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article = créerArticle(1L, prix = 20.0)
        val articlePanier = article.copy(prix = 30.0)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(listOf(articlePanier))

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles()

        assertTrue(résultat.single().estDansPanier)
        assertEquals(article, résultat.single().article)
    }

    /** Vérifie qu'un article du panier absent du catalogue n'est pas ajouté. */
    @Test
    public fun `étant donné un article du panier absent du catalogue lorsqu'on liste les articles alors il ne figure pas dans les résultats`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        val article = créerArticle(1L)
        val articlePanier = créerArticle(2L)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(listOf(article))

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(listOf(articlePanier))

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        val résultat = modèle.listerArticles()

        assertEquals(1, résultat.size)
        assertEquals(article, résultat.single().article)
        assertFalse(résultat.single().estDansPanier)
    }

    /** Vérifie que le modèle demande les articles non triés à la source. */
    @Test
    public fun `étant donné un ordre de tri lorsqu'on liste les articles alors le modèle demande les articles non triés à la source`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèle = ModèleCatalogueStandard(sourceDonnées)

        modèle.listerArticles(
            ordrePrix = OrdrePrix.CROISSANT
        )

        Mockito.verify(sourceDonnées).listerArticles(false)

        Mockito.verify(sourceDonnées, Mockito.never())
            .listerArticles(true)

        Mockito.verify(sourceDonnées).listerFavoris()
        Mockito.verify(sourceDonnées).listerPanier()
    }
}
