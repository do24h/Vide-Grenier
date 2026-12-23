package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.TypeMouvement
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertisseurPortefeuilleApiTests {

    private fun mouvementJson(type: String, montant: String, statut: String, commandeId: String = "null"): String =
        """{"id": 1, "utilisateurId": 1, "commandeId": $commandeId, "type": "$type",
            "montant": $montant, "date": "2026-12-01T15:22:10", "statut": "$statut"}"""

    @Test
    fun `étant donné un solde de 42,5 lorsqu'on lit le portefeuille alors il vaut 4250 cents`() {
        val portefeuille = ConvertisseurPortefeuilleApi.lirePortefeuille(
            """{"utilisateurId": 1, "solde": 42.5, "mouvements": []}"""
        )

        assertEquals(4250L, portefeuille.solde)
        assertEquals(0L, portefeuille.montantEnAttente)
    }

    @Test
    fun `étant donné plusieurs mouvements lorsqu'on lit le portefeuille alors seules les ventes en attente comptent`() {
        val mouvements = listOf(
            mouvementJson("vente_creditee", "25.0", "en_attente"),
            mouvementJson("vente_creditee", "10.0", "traite"),
            mouvementJson("achat_debite", "67.0", "traite"),
            mouvementJson("retrait", "5.0", "en_attente")
        ).joinToString(",")

        val portefeuille = ConvertisseurPortefeuilleApi.lirePortefeuille(
            """{"utilisateurId": 1, "solde": 42.5, "mouvements": [$mouvements]}"""
        )

        assertEquals(2500L, portefeuille.montantEnAttente)
    }

    @Test
    fun `étant donné les types de l'API lorsqu'on lit les mouvements alors ils deviennent Vente Achat et Transfert`() {
        val corps = "[" + listOf(
            mouvementJson("vente_creditee", "25.0", "en_attente"),
            mouvementJson("achat_debite", "67.0", "traite"),
            mouvementJson("retrait", "10.0", "traite"),
            mouvementJson("depot", "5.0", "traite")
        ).joinToString(",") + "]"

        val mouvements = ConvertisseurPortefeuilleApi.lireMouvements(corps, emptyMap())

        assertEquals(
            listOf(TypeMouvement.VENTE, TypeMouvement.ACHAT, TypeMouvement.TRANSFERT),
            mouvements.map { it.type }
        )
        assertEquals(listOf(2500L, 6700L, 1000L), mouvements.map { it.montant })
    }

    @Test
    fun `étant donné une date avec l'heure lorsqu'on lit un mouvement alors seul le jour est gardé`() {
        val mouvements = ConvertisseurPortefeuilleApi.lireMouvements(
            "[${mouvementJson("retrait", "10.0", "traite")}]", emptyMap()
        )

        assertEquals("2026-12-01", mouvements[0].date)
    }

    @Test
    fun `étant donné une commande connue lorsqu'on lit un mouvement alors son titre est le nom de l'article`() {
        val corps = "[" + mouvementJson("vente_creditee", "25.0", "en_attente", commandeId = "2") + "," +
                mouvementJson("retrait", "10.0", "traite") + "]"

        val mouvements = ConvertisseurPortefeuilleApi.lireMouvements(corps, mapOf(2 to "Chandail en laine"))

        assertEquals("Chandail en laine", mouvements[0].titre)
        assertEquals("", mouvements[1].titre)
    }

    @Test
    fun `étant donné des commandes lorsqu'on lit les titres alors chaque id donne le nom de son article`() {
        val titres = ConvertisseurPortefeuilleApi.lireTitresCommandes(
            """[{"id": 1, "article": {"nom": "Bottes d'hiver"}}, {"id": 2, "article": {"nom": "Chandail en laine"}}]"""
        )

        assertEquals(mapOf(1 to "Bottes d'hiver", 2 to "Chandail en laine"), titres)
    }

    @Test
    fun `étant donné 4250 cents lorsqu'on construit le retrait alors le corps contient le type et 42,5 dollars`() {
        val corps = JSONObject(ConvertisseurPortefeuilleApi.convertirEnJsonRetrait(4250))

        assertEquals("retrait", corps.getString("type"))
        assertEquals(42.5, corps.getDouble("montant"), 0.0)
    }

    // Tests de la conversion par arrondi simple (ticket 362, Doha)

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
