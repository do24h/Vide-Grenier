package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Utilisateur
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.sourceDeDonnées.SourceDonnéesTest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito

class ModèleRechercheTests {

    /** Crée un article avec les caractéristiques demandées. */
    public fun créerArticle(
        titre: String,
        marque: String = "Nike",
        catégorie: Catégorie = Catégorie.HAUTS,
        genre: Genre = Genre.FEMME
    ): Article {
        return Article(
            titre = titre,
            prix = 2000L,
            taille = Taille.M,
            catégorie = catégorie,
            état = État.BON,
            marque = marque,
            genre = genre,
            description = "Article en bon état",
            vendeur = "Vendeur",
            quartier = "Rosemont",
            largeurCm = 30,
            longueurCm = 50,
            prixLivraison = 500L
        )
    }

    /** Crée un modèle de recherche avec les articles fournis. */
    public suspend fun créerModèleRecherche(
        articles: List<Article>
    ): ModèleRecherche {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        Mockito.`when`(sourceDonnées.obtenirUtilisateurConnecté()).thenReturn(Utilisateur("Vendeur", null, false))

        Mockito.`when`(sourceDonnées.listerArticles(false))
            .thenReturn(articles)

        Mockito.`when`(sourceDonnées.listerFavoris())
            .thenReturn(emptyList())

        Mockito.`when`(sourceDonnées.listerPanier())
            .thenReturn(emptyList())

        val modèleCatalogue = ModèleCatalogueStandard(sourceDonnées, sourceDonnées, sourceDonnées, sourceDonnées)

        return ModèleRechercheStandard(modèleCatalogue)
    }

    /** Vérifie la recherche par titre. */
    @Test
    public fun `étant donné plusieurs articles lorsqu'on recherche par titre alors seuls les articles correspondants sont retournés`() = runTest {
        val chemise = créerArticle("Chemise blanche")
        val pantalon = créerArticle("Pantalon noir")

        val modèle = créerModèleRecherche(listOf(chemise, pantalon))

        val résultat = modèle.rechercherArticles("chemise")

        assertEquals(
            listOf(chemise),
            résultat.map { articleCatalogue -> articleCatalogue.article }
        )
    }

    /** Vérifie la recherche par marque. */
    @Test
    public fun `étant donné plusieurs marques lorsqu'on recherche une marque alors seuls les articles correspondants sont retournés`() = runTest {
        val chandail = créerArticle("Chandail", marque = "Nike")
        val pantalon = créerArticle("Pantalon", marque = "Adidas")

        val modèle = créerModèleRecherche(listOf(chandail, pantalon))

        val résultat = modèle.rechercherArticles("nike")

        assertEquals(
            listOf(chandail),
            résultat.map { articleCatalogue -> articleCatalogue.article }
        )
    }

    /** Vérifie que la recherche ignore les majuscules. */
    @Test
    public fun `étant donné un article lorsqu'on recherche en majuscules alors l'article correspondant est retourné`() = runTest {
        val chemise = créerArticle("Chemise blanche")

        val modèle = créerModèleRecherche(listOf(chemise))

        val résultat = modèle.rechercherArticles("CHEMISE")

        assertEquals(
            listOf(chemise),
            résultat.map { articleCatalogue -> articleCatalogue.article }
        )
    }

    /** Vérifie le filtrage par catégorie. */
    @Test
    public fun `étant donné plusieurs catégories lorsqu'on sélectionne une catégorie alors seuls ses articles sont retournés`() = runTest {
        val chemise = créerArticle(
            "Chemise",
            catégorie = Catégorie.HAUTS
        )

        val pantalon = créerArticle(
            "Pantalon",
            catégorie = Catégorie.PANTALONS
        )

        val modèle = créerModèleRecherche(listOf(chemise, pantalon))

        val résultat = modèle.rechercherArticles(
            motClé = "",
            filtre = FiltreCatalogue.ParCatégorie(Catégorie.HAUTS)
        )

        assertEquals(
            listOf(chemise),
            résultat.map { articleCatalogue -> articleCatalogue.article }
        )
    }

    /** Vérifie le filtrage par genre. */
    @Test
    public fun `étant donné plusieurs genres lorsqu'on sélectionne le genre femme alors seuls les articles pour femmes sont retournés`() = runTest {
        val chemiseFemme = créerArticle(
            "Chemise blanche",
            genre = Genre.FEMME
        )

        val chemiseHomme = créerArticle(
            "Chemise noire",
            genre = Genre.HOMME
        )

        val chandailUnisexe = créerArticle(
            "Chandail",
            genre = Genre.UNISEXE
        )

        val modèle = créerModèleRecherche(
            listOf(chemiseFemme, chemiseHomme, chandailUnisexe)
        )

        val résultat = modèle.rechercherArticles(
            motClé = "",
            filtre = FiltreCatalogue.ParGenre(Genre.FEMME)
        )

        assertEquals(
            listOf(chemiseFemme),
            résultat.map { articleCatalogue -> articleCatalogue.article }
        )
    }

    /** Vérifie la combinaison du mot-clé et du filtre. */
    @Test
    public fun `étant donné un mot clé et un filtre lorsqu'on recherche alors seuls les articles respectant les deux sont retournés`() = runTest {
        val chemiseFemme = créerArticle(
            "Chemise blanche",
            genre = Genre.FEMME
        )

        val chemiseHomme = créerArticle(
            "Chemise noire",
            genre = Genre.HOMME
        )

        val pantalonFemme = créerArticle(
            "Pantalon",
            genre = Genre.FEMME
        )

        val modèle = créerModèleRecherche(
            listOf(chemiseFemme, chemiseHomme, pantalonFemme)
        )

        val résultat = modèle.rechercherArticles(
            motClé = "chemise",
            filtre = FiltreCatalogue.ParGenre(Genre.FEMME)
        )

        assertEquals(
            listOf(chemiseFemme),
            résultat.map { articleCatalogue -> articleCatalogue.article }
        )
    }

    /** Vérifie qu'une recherche sans correspondance retourne une liste vide. */
    @Test
    public fun `étant donné un mot clé sans correspondance lorsqu'on recherche alors la liste est vide`() = runTest {
        val chemise = créerArticle("Chemise blanche")

        val modèle = créerModèleRecherche(listOf(chemise))

        val résultat = modèle.rechercherArticles("xyz123")

        assertTrue(résultat.isEmpty())
    }

    /** Vérifie qu'une recherche vide sans filtre retourne tous les articles. */
    @Test
    public fun `étant donné un mot clé vide et aucun filtre lorsqu'on recherche alors tous les articles sont retournés`() = runTest {
        val chemise = créerArticle("Chemise blanche")
        val pantalon = créerArticle("Pantalon noir")

        val articles = listOf(chemise, pantalon)
        val modèle = créerModèleRecherche(articles)

        val résultat = modèle.rechercherArticles("")

        assertEquals(
            articles,
            résultat.map { articleCatalogue -> articleCatalogue.article }
        )
    }

    /** Vérifie que les espaces inutiles sont ignorés. */
    @Test
    public fun `étant donné un mot clé entouré d'espaces lorsqu'on recherche alors les espaces inutiles sont ignorés`() = runTest {
        val chemise = créerArticle("Chemise blanche")

        val modèle = créerModèleRecherche(listOf(chemise))

        val résultat = modèle.rechercherArticles("  chemise  ")

        assertEquals(
            listOf(chemise),
            résultat.map { articleCatalogue -> articleCatalogue.article }
        )
    }

    /** Vérifie qu'une recherche dans un catalogue vide retourne une liste vide. */
    @Test
    public fun `étant donné un catalogue vide lorsqu'on recherche alors la liste est vide`() = runTest {
        val modèle = créerModèleRecherche(emptyList())

        val résultat = modèle.rechercherArticles("chemise")

        assertTrue(résultat.isEmpty())
    }
}