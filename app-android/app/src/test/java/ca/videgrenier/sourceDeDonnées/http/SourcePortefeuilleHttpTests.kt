package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.TypeMouvement
import ca.videgrenier.domaine.erreur.ErreurDonnées
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class SourcePortefeuilleHttpTests {

    private lateinit var serveur: MockWebServer
    private lateinit var source: SourcePortefeuilleHttp

    @Before
    fun initialiser() {
        serveur = MockWebServer()
        serveur.start()
        source = SourcePortefeuilleHttp(ClientHttp(serveur.url("/").toString()))
    }

    @After
    fun nettoyer() {
        serveur.shutdown()
    }

    @Test
    fun `étant donné l'utilisateur 1 lorsqu'on obtient le portefeuille alors on appelle son portefeuille`() = runTest {
        serveur.enqueue(MockResponse().setBody("""{"utilisateurId": 1, "solde": 42.5, "mouvements": []}"""))

        val portefeuille = source.obtenirPortefeuille()

        assertEquals(4250L, portefeuille.solde)
        assertEquals("/utilisateurs/1/portefeuille", serveur.takeRequest().path)
    }

    @Test
    fun `étant donné des mouvements lorsqu'on les liste alors les commandes sont lues avant les mouvements`() = runTest {
        serveur.enqueue(MockResponse().setBody("""[{"id": 2, "article": {"nom": "Chandail en laine"}}]"""))
        serveur.enqueue(MockResponse().setBody(
            """[{"id": 1, "commandeId": 2, "type": "vente_creditee", "montant": 25.0,
                "date": "2026-12-01T15:22:10", "statut": "en_attente"}]"""
        ))

        val mouvements = source.listerMouvements()

        assertEquals("/commandes", serveur.takeRequest().path)
        assertEquals("/utilisateurs/1/portefeuille/mouvements", serveur.takeRequest().path)
        assertEquals("Chandail en laine", mouvements[0].titre)
        assertEquals(2500L, mouvements[0].montant)
    }

    @Test
    fun `étant donné un transfert lorsqu'on l'enregistre alors un POST de type retrait est envoyé`() = runTest {
        serveur.enqueue(MockResponse().setResponseCode(201).setBody("{}"))

        source.enregistrerTransfert(Mouvement("", 4250, "2026-12-05", TypeMouvement.TRANSFERT))

        val requête = serveur.takeRequest()
        assertEquals("POST", requête.method)
        assertEquals("/utilisateurs/1/portefeuille/mouvements", requête.path)
        val corps = JSONObject(requête.body.readUtf8())
        assertEquals("retrait", corps.getString("type"))
        assertEquals(42.5, corps.getDouble("montant"), 0.0)
    }

    @Test
    fun `étant donné un solde insuffisant lorsqu'on transfère alors un conflit est levé`() = runTest {
        serveur.enqueue(MockResponse().setResponseCode(409).setBody("""{"code": "SOLDE_INSUFFISANT", "message": "Solde insuffisant"}"""))

        try {
            source.enregistrerTransfert(Mouvement("", 999999, "2026-12-05", TypeMouvement.TRANSFERT))
            fail("Un conflit était attendu")
        } catch (erreur: ErreurDonnées.Conflit) {
            // attendu
        }
    }

    @Test
    fun `étant donné un JSON invalide lorsqu'on obtient le portefeuille alors une erreur imprévue est levée`() = runTest {
        serveur.enqueue(MockResponse().setBody("invalide"))

        try {
            source.obtenirPortefeuille()
            fail("Une erreur imprévue était attendue")
        } catch (erreur: ErreurDonnées.Imprévue) {
            // attendu
        }
    }
}