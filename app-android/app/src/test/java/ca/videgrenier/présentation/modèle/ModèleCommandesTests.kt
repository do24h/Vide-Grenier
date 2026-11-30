package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.domaine.entité.ÉtatCommande
import ca.videgrenier.sourceDeDonnées.SourceCommandes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test
import org.mockito.Mockito

class ModèleCommandesTests {
    /** Crée une commande dont le prix historique diffère du prix actuel de l'article. */
    fun créerCommande(rôle: RôleCommande, état: ÉtatCommande, titre: String = "Veste") = EntitéCommande(
        article = Article(titre, 2000L, Taille.M, Catégorie.HAUTS, État.BON, "Simons",
            Genre.UNISEXE, "Veste bleue", "Camille", "Verdun", 45, 60, 500L),
        prix = 1500L, rôle = rôle, état = état
    )

    /** Vérifie les ventes, tous états confondus, sans modifier leur ordre. */
    @Test
    fun `étant donné des ventes et achats lorsquon liste les ventes alors seuls les ventes restent dans leur ordre`() = runTest {
        val source = Mockito.mock(SourceCommandes::class.java)
        val première = créerCommande(RôleCommande.VENTE, ÉtatCommande.FINALISÉE)
        val seconde = créerCommande(RôleCommande.VENTE, ÉtatCommande.EN_COURS, "Robe")
        val achat = créerCommande(RôleCommande.ACHAT, ÉtatCommande.ANNULÉE)
        Mockito.`when`(source.listerCommandes()).thenReturn(listOf(première, achat, seconde))
        Assert.assertEquals(listOf(première, seconde), ModèleCommandesStandard(source).listerCommandes(RôleCommande.VENTE))
        Mockito.verify(source, Mockito.times(1)).listerCommandes()
    }

    /** Vérifie le filtrage des achats sans restriction d'état. */
    @Test
    fun `étant donné des commandes lorsquon liste les achats alors tous les achats sont conservés`() = runTest {
        val source = Mockito.mock(SourceCommandes::class.java)
        val achats = ÉtatCommande.entries.map { créerCommande(RôleCommande.ACHAT, it) }
        Mockito.`when`(source.listerCommandes()).thenReturn(achats + créerCommande(RôleCommande.VENTE, ÉtatCommande.EN_COURS))
        Assert.assertEquals(achats, ModèleCommandesStandard(source).listerCommandes(RôleCommande.ACHAT))
    }

    /** Vérifie chaque combinaison de rôle et d'état. */
    @Test
    fun `étant donné tous les états et rôles lorsquon les filtre alors chaque combinaison retourne uniquement sa commande`() = runTest {
        val source = Mockito.mock(SourceCommandes::class.java)
        val commandes = RôleCommande.entries.flatMap { rôle -> ÉtatCommande.entries.map { créerCommande(rôle, it) } }
        Mockito.`when`(source.listerCommandes()).thenReturn(commandes)
        val modèle = ModèleCommandesStandard(source)
        for (commande in commandes) {
            Assert.assertEquals(listOf(commande), modèle.listerCommandes(commande.rôle, commande.état))
        }
    }

    /** Vérifie une source sans commande. */
    @Test
    fun `étant donné une source vide lorsquon liste les commandes alors la liste reste vide`() = runTest {
        val source = Mockito.mock(SourceCommandes::class.java)
        Mockito.`when`(source.listerCommandes()).thenReturn(emptyList())
        Assert.assertTrue(ModèleCommandesStandard(source).listerCommandes(RôleCommande.VENTE).isEmpty())
    }

    /** Vérifie l'absence de correspondance sans modifier la source ni les prix historiques. */
    @Test
    fun `étant donné un état absent lorsquon filtre alors le résultat est vide et les commandes restent intactes`() = runTest {
        val source = Mockito.mock(SourceCommandes::class.java)
        val commande = créerCommande(RôleCommande.VENTE, ÉtatCommande.EN_COURS)
        val commandes = mutableListOf(commande)
        Mockito.`when`(source.listerCommandes()).thenReturn(commandes)
        val modèle = ModèleCommandesStandard(source)
        Assert.assertTrue(modèle.listerCommandes(RôleCommande.VENTE, ÉtatCommande.FINALISÉE).isEmpty())
        Assert.assertEquals(listOf(commande), commandes)
        Assert.assertEquals(1500L, modèle.listerCommandes(RôleCommande.VENTE).single().prix)
        Mockito.verify(source, Mockito.times(2)).listerCommandes()
        Mockito.verifyNoMoreInteractions(source)
    }

    /** Vérifie que le modèle propage une erreur de lecture. */
    @Test
    fun `étant donné une source en erreur lorsquon liste les commandes alors lerreur est propagée`() = runTest {
        val source = Mockito.mock(SourceCommandes::class.java)
        val erreur = IllegalStateException()
        Mockito.`when`(source.listerCommandes()).thenThrow(erreur)
        try {
            ModèleCommandesStandard(source).listerCommandes(RôleCommande.VENTE)
            Assert.fail()
        } catch (erreurReçue: IllegalStateException) {
            Assert.assertSame(erreur, erreurReçue)
        }
    }

    /** Vérifie que le modèle respecte l'annulation du chargement. */
    @Test
    fun `étant donné une annulation lorsquon liste les commandes alors elle est propagée`() = runTest {
        val source = Mockito.mock(SourceCommandes::class.java)
        val annulation = CancellationException()
        Mockito.`when`(source.listerCommandes()).thenThrow(annulation)
        try {
            ModèleCommandesStandard(source).listerCommandes(RôleCommande.ACHAT)
            Assert.fail()
        } catch (annulationReçue: CancellationException) {
            Assert.assertSame(annulation, annulationReçue)
        }
    }
}
