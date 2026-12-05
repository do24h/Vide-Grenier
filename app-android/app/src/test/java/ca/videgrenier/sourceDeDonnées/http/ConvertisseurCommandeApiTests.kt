package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.ÉtatCommande
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class ConvertisseurCommandeApiTests {

    /** Fournit une commande au format de l'API, avec un article complet. */
    public fun créerCommande(): JSONObject = JSONObject("""
        {
          "acheteurId": 1, "vendeurId": 2, "statut": "en_attente",
          "prixArticle": 25.00, "fraisLivraison": 7.00, "total": 32.00,
          "article": {
            "id": 12, "nom": "Chemise", "prix": 30.00, "taille": "M",
            "categorie": {"nom": "Hauts"}, "etat": "bon", "marque": "Simons",
            "genre": "unisexe", "description": "Chemise bleue",
            "vendeur": {"id": 2, "prenom": "Camille"}, "quartier": {"nom": "Rosemont"},
            "photos": ["https://exemple.test/chemise.jpg"], "statut": "vendu"
          }
        }
    """.trimIndent())

    /** Vérifie le rôle achat, le prix historique et le registre partagé pour un article vendu. */
    @Test
    public fun `un acheteur reçoit son achat au prix de la commande sans les frais`() {
        val registre = RegistreArticles()
        val commande = ConvertisseurCommandeApi.lireCommande(créerCommande(), registre)!!
        assertEquals(RôleCommande.ACHAT, commande.rôle)
        assertEquals(2500L, commande.prix)
        assertEquals(3000L, commande.article.prix)
        assertEquals("Chemise", commande.article.titre)
        assertEquals(12, registre.identifiantDe(commande.article))
    }

    /** Vérifie le rôle vente lorsque le membre courant est le vendeur. */
    @Test
    public fun `un vendeur reçoit sa vente`() {
        val objet = créerCommande().put("acheteurId", 2).put("vendeurId", 1)
        assertEquals(RôleCommande.VENTE,
            ConvertisseurCommandeApi.lireCommande(objet, RegistreArticles())!!.rôle)
    }

    /** Vérifie les trois correspondances de statut demandées. */
    @Test
    public fun `les statuts deviennent les états du domaine`() {
        for ((statut, état) in mapOf("en_attente" to ÉtatCommande.EN_COURS,
            "payee" to ÉtatCommande.FINALISÉE, "annulee" to ÉtatCommande.ANNULÉE)) {
            val commande = ConvertisseurCommandeApi.lireCommande(
                créerCommande().put("statut", statut), RegistreArticles())!!
            assertEquals(état, commande.état)
        }
    }

    /** Vérifie les montants usuels et zéro avec le calcul simple. */
    @Test
    public fun `les prix sont convertis en cents par arrondi simple`() {
        for ((prix, cents) in mapOf("25.00" to 2500L, "0.05" to 5L,
            "0" to 0L, "35.0" to 3500L)) {
            val commande = ConvertisseurCommandeApi.lireCommande(
                créerCommande().put("prixArticle", prix), RegistreArticles())!!
            assertEquals(cents, commande.prix)
        }
    }

    /** Vérifie que les commandes d'autres membres sont écartées. */
    @Test
    public fun `les commandes sans lien avec le membre sont ignorées`() {
        val objet = créerCommande().put("acheteurId", 3)
        val corps = JSONArray().put(objet).put(créerCommande()).toString()
        assertEquals(1, ConvertisseurCommandeApi.lireCommandes(corps, RegistreArticles()).size)
    }

    /** Vérifie la réponse vide de l'API. */
    @Test
    public fun `une liste vide reste vide`() {
        assertTrue(ConvertisseurCommandeApi.lireCommandes("[]", RegistreArticles()).isEmpty())
    }

    /** Vérifie qu'un statut inconnu ne devient pas silencieusement une commande en cours. */
    @Test(expected = JSONException::class)
    public fun `un statut inconnu est refusé`() {
        ConvertisseurCommandeApi.lireCommande(
            créerCommande().put("statut", "inconnu"), RegistreArticles())
    }

    /** Vérifie qu'une fraction de cent est arrondie. */
    @Test
    public fun `une fraction de cent est arrondie`() {
        val commande = ConvertisseurCommandeApi.lireCommande(
            créerCommande().put("prixArticle", 12.346), RegistreArticles())!!
        assertEquals(1235L, commande.prix)
    }

    /** Vérifie que les prix négatifs restent refusés. */
    @Test(expected = JSONException::class)
    public fun `un prix négatif est refusé`() {
        ConvertisseurCommandeApi.lireCommande(
            créerCommande().put("prixArticle", -1.0), RegistreArticles())
    }
}
