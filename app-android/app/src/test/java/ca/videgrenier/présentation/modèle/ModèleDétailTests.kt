package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État

class ModèleDétailTests {

    public fun créerArticle(titre: String): Article {
        return Article(
            titre = titre,
            prix = 2000L,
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
            prixLivraison = 500L
        )
    }

    @Test
    public fun `étant donné aucun article choisi lorsqu'on obtient l'article alors le résultat est introuvable`() = runTest {
        val modèle = ModèleDétailStandard()

        val résultat = modèle.obtenirArticle()

        assertSame(RésultatArticle.Introuvable, résultat)
    }

    @Test
    public fun `étant donné un article choisi lorsqu'on obtient l'article alors cet article est retourné`() = runTest {
        val modèle = ModèleDétailStandard()
        val article = créerArticle("Manteau d'hiver")

        modèle.sélectionnerArticle(article)
        val résultat = modèle.obtenirArticle()

        assertEquals(RésultatArticle.Trouve(article), résultat)
    }

    @Test
    public fun `étant donné deux articles choisis l'un après l'autre lorsqu'on obtient l'article alors le dernier est retourné`() = runTest {
        val modèle = ModèleDétailStandard()
        val premier = créerArticle("Veste")
        val second = créerArticle("Jupe")

        modèle.sélectionnerArticle(premier)
        modèle.sélectionnerArticle(second)
        val résultat = modèle.obtenirArticle()

        assertEquals(RésultatArticle.Trouve(second), résultat)
    }

    @Test
    public fun `étant donné un article choisi lorsqu'on l'obtient deux fois alors le même article est retourné`() = runTest {
        val modèle = ModèleDétailStandard()
        val article = créerArticle("Chemise")

        modèle.sélectionnerArticle(article)

        assertEquals(RésultatArticle.Trouve(article), modèle.obtenirArticle())
        assertEquals(RésultatArticle.Trouve(article), modèle.obtenirArticle())
    }
}