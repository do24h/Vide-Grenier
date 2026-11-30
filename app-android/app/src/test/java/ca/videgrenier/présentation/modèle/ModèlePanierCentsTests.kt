package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.sourceDeDonnées.SourcePanier
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito

class ModèlePanierCentsTests {
    /** Crée un article dont tous les montants sont déjà des cents. */
    fun créerArticle(prix: Long, livraison: Long = 0L) = Article(
        "Chemise", prix, Taille.M, Catégorie.HAUTS, État.BON, "Simons", Genre.UNISEXE,
        "Chemise bleue", "Camille", "Verdun", 40, 60, livraison
    )

    /** Calcule le total en passant par la source du modèle réel. */
    suspend fun calculerTotal(articles: List<Article>): Long {
        val source = Mockito.mock(SourcePanier::class.java)
        Mockito.`when`(source.listerPanier()).thenReturn(articles)
        return ModèlePanierStandard(source).calculerTotal()
    }

    /** Vérifie le panier vide sans utiliser de tolérance flottante. */
    @Test
    fun `étant donné un panier vide lorsquon calcule le total alors on obtient zéro cent`() = runTest {
        assertEquals(0L, calculerTotal(emptyList()))
    }

    /** Vérifie l'addition exacte des petites valeurs sans livraison. */
    @Test
    fun `étant donné 10 et 20 cents sans livraison lorsquon additionne alors le total vaut exactement 30`() = runTest {
        assertEquals(30L, calculerTotal(listOf(créerArticle(10L), créerArticle(20L))))
    }

    /** Vérifie les prix et les frais de chaque article une seule fois. */
    @Test
    fun `étant donné deux articles avec livraison lorsquon additionne alors chaque frais compte une seule fois`() = runTest {
        assertEquals(4249L, calculerTotal(listOf(créerArticle(1250L, 500L), créerArticle(1999L, 500L))))
    }

    /** Vérifie les frais nuls et non nuls dans un même panier. */
    @Test
    fun `étant donné une livraison gratuite et une payante lorsquon calcule alors le total reste exact`() = runTest {
        assertEquals(42L, calculerTotal(listOf(créerArticle(10L), créerArticle(20L, 12L))))
    }

    /** Vérifie la précision après de nombreuses additions. */
    @Test
    fun `étant donné mille articles à un cent lorsquon calcule alors on obtient mille cents`() = runTest {
        assertEquals(1000L, calculerTotal(List(1000) { créerArticle(1L) }))
    }

    /** Vérifie les sommes au-delà de la plage des entiers Int. */
    @Test
    fun `étant donné un total supérieur à Int maximum lorsquon calcule alors le Long reste exact`() = runTest {
        assertEquals(3000000005L, calculerTotal(listOf(créerArticle(3000000000L, 5L))))
    }

    /** Vérifie que la valeur supérieure à la précision entière d'un Double est préservée. */
    @Test
    fun `étant donné un grand montant lorsquon ajoute un cent alors aucun cent nest perdu`() = runTest {
        assertEquals(9007199254740994L, calculerTotal(listOf(créerArticle(9007199254740993L, 1L))))
    }

    /** Vérifie le recalcul exact après retrait dans la source. */
    @Test
    fun `étant donné un retrait lorsque la source change alors le nouveau total est exact`() = runTest {
        val source = Mockito.mock(SourcePanier::class.java)
        val premier = créerArticle(1250L, 500L)
        val second = créerArticle(1999L, 500L)
        Mockito.`when`(source.listerPanier()).thenReturn(listOf(premier, second), listOf(second))
        val modèle = ModèlePanierStandard(source)
        assertEquals(4249L, modèle.calculerTotal())
        modèle.retirerDuPanier(premier)
        Mockito.verify(source).retirerDuPanier(premier)
        assertEquals(2499L, modèle.calculerTotal())
    }
}
