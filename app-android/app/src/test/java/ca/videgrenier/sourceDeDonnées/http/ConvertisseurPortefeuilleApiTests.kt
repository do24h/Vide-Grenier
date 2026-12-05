package ca.videgrenier.sourceDeDonnées.http

import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertisseurPortefeuilleApiTests {
    /** Vérifie le solde reçu en dollars et les ventes encore en attente. */
    @Test
    public fun `le solde et les montants en attente sont convertis en cents`() {
        val portefeuille = ConvertisseurPortefeuilleApi.lirePortefeuille("""
            {"solde":35.0,"mouvements":[
              {"type":"vente_creditee","statut":"en_attente","montant":2.346},
              {"type":"vente_creditee","statut":"en_attente","montant":1.0},
              {"type":"vente_creditee","statut":"traite","montant":50.0}
            ]}
        """.trimIndent())
        assertEquals(3500L, portefeuille.solde)
        assertEquals(335L, portefeuille.montantEnAttente)
    }

    /** Vérifie un solde nul sans mouvements. */
    @Test
    public fun `un solde nul reste nul`() {
        val portefeuille = ConvertisseurPortefeuilleApi.lirePortefeuille("""{"solde":0}""")
        assertEquals(0L, portefeuille.solde)
        assertEquals(0L, portefeuille.montantEnAttente)
    }

    /** Vérifie que les mouvements utilisent aussi l'arrondi simple. */
    @Test
    public fun `le montant des mouvements est arrondi en cents`() {
        val mouvements = ConvertisseurPortefeuilleApi.lireMouvements("""
            [{"type":"achat_debite","montant":2.346,"date":"2026-12-05T12:00:00","commandeId":1}]
        """.trimIndent(), mapOf(1 to "Chemise"))
        assertEquals(235L, mouvements.single().montant)
        assertEquals("Chemise", mouvements.single().titre)
    }
}
