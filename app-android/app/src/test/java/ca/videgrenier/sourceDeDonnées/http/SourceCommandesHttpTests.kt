package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.ÉtatCommande
import ca.videgrenier.domaine.erreur.ErreurDonnées
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

class SourceCommandesHttpTests {
    private lateinit var serveur: MockWebServer
    private lateinit var source: SourceCommandesHttp
    private lateinit var registre: RegistreArticles

    /** Démarre un serveur HTTP de test et fournit un registre partagé à la source. */
    @Before
    public fun initialiser() {
        serveur = MockWebServer()
        serveur.start()
        registre = RegistreArticles()
        source = SourceCommandesHttp(ClientHttp(serveur.url("/").toString()), registre)
    }

    /** Ferme le serveur de test. */
    @After
    public fun nettoyer() {
        serveur.shutdown()
    }

    /** Vérifie la requête et les entités réellement reçues par HTTP. */
    @Test
    public fun `la source appelle GET commandes et convertit les achats et les ventes`() = runTest {
        val commande = """
            {
              "acheteurId": 1, "vendeurId": 2, "statut": "payee", "prixArticle": 25.00,
              "article": {
                "id": 12, "nom": "Chemise", "prix": 25.00, "taille": "M",
                "categorie": {"nom": "Hauts"}, "etat": "bon", "marque": "Simons",
                "genre": "unisexe", "description": "Chemise bleue",
                "vendeur": {"prenom": "Camille"}, "quartier": {"nom": "Rosemont"},
                "photos": [], "statut": "vendu"
              }
            }
        """.trimIndent()
        val vente = commande.replace("\"acheteurId\": 1, \"vendeurId\": 2",
            "\"acheteurId\": 2, \"vendeurId\": 1")
        serveur.enqueue(MockResponse().setBody("[$commande,$vente]"))
        val commandes = source.listerCommandes()
        assertEquals(2, commandes.size)
        assertEquals(RôleCommande.ACHAT, commandes[0].rôle)
        assertEquals(RôleCommande.VENTE, commandes[1].rôle)
        assertEquals(ÉtatCommande.FINALISÉE, commandes[0].état)
        assertEquals(2500L, commandes[0].prix)
        assertEquals(12, registre.identifiantDe(commandes[0].article))
        val requête = serveur.takeRequest(1, TimeUnit.SECONDS)
        assertNotNull(requête)
        assertEquals("GET", requête!!.method)
        assertEquals("/commandes", requête.path)
    }

    /** Vérifie que l'absence de commandes ne déclenche pas de données de démonstration. */
    @Test
    public fun `une réponse vide retourne une liste vide`() = runTest {
        serveur.enqueue(MockResponse().setBody("[]"))
        assertTrue(source.listerCommandes().isEmpty())
    }

    /** Vérifie que les erreurs du serveur restent des erreurs du domaine. */
    @Test
    public fun `une panne serveur est propagée`() = runTest {
        serveur.enqueue(MockResponse().setResponseCode(500))
        try {
            source.listerCommandes()
            fail("Une erreur du domaine était attendue")
        } catch (erreur: ErreurDonnées.Imprévue) {
            assertNotNull(erreur)
        }
    }

    /** Vérifie que la source conserve l'erreur de session du client HTTP. */
    @Test
    public fun `une session refusée est propagée`() = runTest {
        serveur.enqueue(MockResponse().setResponseCode(401))
        try {
            source.listerCommandes()
            fail("Une erreur de session était attendue")
        } catch (erreur: ErreurDonnées.NonAuthentifié) {
            assertNotNull(erreur)
        }
    }

    /** Vérifie que les détails JSON et les erreurs de conversion ne sortent pas de la source. */
    @Test
    public fun `les réponses malformées deviennent des erreurs du domaine`() = runTest {
        for (corps in listOf("invalide", "[{}]",
            """[{"acheteurId":1,"vendeurId":2,"statut":"payee","prixArticle":"invalide"}]""")) {
            serveur.enqueue(MockResponse().setBody(corps))
            try {
                source.listerCommandes()
                fail("Une réponse invalide devait être refusée")
            } catch (erreur: ErreurDonnées.Imprévue) {
                assertNotNull(erreur)
            }
        }
    }
}
