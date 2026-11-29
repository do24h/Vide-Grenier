package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.entité.TypeMouvement
import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito

class ModèlePortefeuilleTests {

    /** Crée un mouvement de test. */
    public fun créerMouvement(titre: String, date: String, type: TypeMouvement): Mouvement =
        Mouvement(titre = titre, montant = 10.0, date = date, type = type)

    /** Vérifie que l'historique va du plus récent au plus ancien. */
    @Test
    public fun `étant donné des mouvements dans le désordre lorsqu'on obtient le porte-monnaie alors ils vont du plus récent au plus ancien`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val ancien = créerMouvement("Ancien", "2026-11-05", TypeMouvement.ACHAT)
        val récent = créerMouvement("Récent", "2026-11-21", TypeMouvement.VENTE)
        val milieu = créerMouvement("Milieu", "2026-11-12", TypeMouvement.VENTE)

        Mockito.`when`(sourceDonnées.obtenirPortefeuille()).thenReturn(Portefeuille(48.0, 19.0))
        Mockito.`when`(sourceDonnées.listerMouvements()).thenReturn(listOf(ancien, récent, milieu))

        val porteMonnaie = ModèlePortefeuilleStandard(sourceDonnées).obtenirPorteMonnaie()

        assertEquals(listOf(récent, milieu, ancien), porteMonnaie.mouvements)
    }

    /** Vérifie que les montants sont arrondis au cent. */
    @Test
    public fun `étant donné des montants avec plus de deux décimales lorsqu'on obtient le porte-monnaie alors ils sont arrondis au cent`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)

        Mockito.`when`(sourceDonnées.obtenirPortefeuille()).thenReturn(Portefeuille(48.004, 19.996))
        Mockito.`when`(sourceDonnées.listerMouvements()).thenReturn(emptyList())

        val porteMonnaie = ModèlePortefeuilleStandard(sourceDonnées).obtenirPorteMonnaie()

        assertEquals(48.0, porteMonnaie.solde, 0.0)
        assertEquals(20.0, porteMonnaie.montantEnAttente, 0.0)
    }

    /** Vérifie qu'une vente est positive, et qu'un achat et un transfert sont négatifs. */
    @Test
    public fun `étant donné une vente, un achat et un transfert lorsqu'on calcule leur montant signé alors seule la vente est positive`() {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        val modèle = ModèlePortefeuilleStandard(sourceDonnées)

        assertEquals(10.0, modèle.montantSigné(créerMouvement("Vente", "2026-11-21", TypeMouvement.VENTE)), 0.0)
        assertEquals(-10.0, modèle.montantSigné(créerMouvement("Achat", "2026-11-12", TypeMouvement.ACHAT)), 0.0)
        assertEquals(-10.0, modèle.montantSigné(créerMouvement("", "2026-11-27", TypeMouvement.TRANSFERT)), 0.0)
    }


    /** Vérifie que le transfert enregistre un mouvement du montant disponible, daté d'aujourd'hui. */
    @Test
    public fun `étant donné un solde positif lorsqu'on transfère le solde alors un transfert de ce montant est enregistré`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        Mockito.`when`(sourceDonnées.obtenirPortefeuille()).thenReturn(Portefeuille(48.004, 19.0))

        val modèle = ModèlePortefeuilleStandard(sourceDonnées) { "2026-11-27" }

        val résultat = modèle.transférerSolde()

        assertEquals(RésultatTransfert.EFFECTUÉ, résultat)
        Mockito.verify(sourceDonnées).enregistrerTransfert(
            Mouvement(titre = "", montant = 48.0, date = "2026-11-27", type = TypeMouvement.TRANSFERT)
        )
    }

    /** Vérifie qu'un solde nul est refusé et que rien n'est enregistré. */
    @Test
    public fun `étant donné un solde nul lorsqu'on transfère le solde alors le transfert est refusé et rien n'est enregistré`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnées::class.java)
        Mockito.`when`(sourceDonnées.obtenirPortefeuille()).thenReturn(Portefeuille(0.0, 19.0))

        val modèle = ModèlePortefeuilleStandard(sourceDonnées) { "2026-11-27" }

        val résultat = modèle.transférerSolde()

        assertEquals(RésultatTransfert.SOLDE_VIDE, résultat)
        Mockito.verify(sourceDonnées, Mockito.never()).enregistrerTransfert(
            Mouvement(titre = "", montant = 0.0, date = "2026-11-27", type = TypeMouvement.TRANSFERT)
        )
    }
}