package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.entité.TypeMouvement
import ca.videgrenier.sourceDeDonnées.SourcePortefeuille
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito

class ModèlePortefeuilleCentsTests {
    /** Prépare les soldes en cents sans conversion intermédiaire. */
    suspend fun créerSource(solde: Long, attente: Long): SourcePortefeuille {
        val source = Mockito.mock(SourcePortefeuille::class.java)
        Mockito.`when`(source.obtenirPortefeuille()).thenReturn(Portefeuille(solde, attente))
        Mockito.`when`(source.listerMouvements()).thenReturn(emptyList())
        return source
    }

    /** Vérifie que les deux montants restent distincts et exacts. */
    @Test
    fun `étant donné 5 cents disponibles et 1 cent en attente lorsquon charge alors les montants restent exacts`() = runTest {
        val résultat = ModèlePortefeuilleStandard(créerSource(5L, 1L)).obtenirPorteMonnaie()
        assertEquals(5L, résultat.solde)
        assertEquals(1L, résultat.montantEnAttente)
    }

    /** Vérifie qu'un seul cent peut être transféré et que l'attente n'est pas incluse. */
    @Test
    fun `étant donné un cent disponible lorsquon transfère alors seul ce cent est enregistré`() = runTest {
        val source = créerSource(1L, 9999L)
        assertEquals(RésultatTransfert.EFFECTUÉ, ModèlePortefeuilleStandard(source) { "2026-11-29" }.transférerSolde())
        Mockito.verify(source).enregistrerTransfert(Mouvement("", 1L, "2026-11-29", TypeMouvement.TRANSFERT))
    }

    /** Vérifie que le modèle ne convertit pas un grand solde en Double. */
    @Test
    fun `étant donné un grand solde lorsquon transfère alors le montant entier reste inchangé`() = runTest {
        val montant = 9007199254740993L
        val source = créerSource(montant, 5L)
        ModèlePortefeuilleStandard(source) { "2026-11-29" }.transférerSolde()
        Mockito.verify(source).enregistrerTransfert(Mouvement("", montant, "2026-11-29", TypeMouvement.TRANSFERT))
    }

    /** Vérifie les signes de chaque type pour un mouvement d'un cent. */
    @Test
    fun `étant donné un mouvement dun cent lorsquon calcule le signe alors aucune précision nest perdue`() = runTest {
        val modèle = ModèlePortefeuilleStandard(créerSource(0L, 0L))
        assertEquals(1L, modèle.montantSigné(Mouvement("Vente", 1L, "2026-11-29", TypeMouvement.VENTE)))
        assertEquals(-1L, modèle.montantSigné(Mouvement("Achat", 1L, "2026-11-29", TypeMouvement.ACHAT)))
        assertEquals(-1L, modèle.montantSigné(Mouvement("", 1L, "2026-11-29", TypeMouvement.TRANSFERT)))
    }

    /** Vérifie qu'un montant en attente ne rend pas un solde nul transférable. */
    @Test
    fun `étant donné zéro disponible et un montant en attente lorsquon transfère alors aucun transfert nest créé`() = runTest {
        val source = créerSource(0L, 500L)
        assertEquals(RésultatTransfert.SOLDE_VIDE, ModèlePortefeuilleStandard(source).transférerSolde())
        Mockito.verify(source).obtenirPortefeuille()
        Mockito.verifyNoMoreInteractions(source)
    }

    /** Vérifie la protection contre les soldes négatifs. */
    @Test
    fun `étant donné un solde négatif lorsquon transfère alors le transfert est refusé`() = runTest {
        val source = créerSource(-1L, 0L)
        assertEquals(RésultatTransfert.SOLDE_VIDE, ModèlePortefeuilleStandard(source).transférerSolde())
        Mockito.verify(source).obtenirPortefeuille()
        Mockito.verifyNoMoreInteractions(source)
    }
}
