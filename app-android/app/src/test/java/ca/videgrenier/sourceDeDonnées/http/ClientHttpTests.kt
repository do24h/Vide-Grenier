package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.erreur.ErreurDonnées
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.Buffer
import org.junit.Assert.assertArrayEquals
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class ClientHttpTests {

    private lateinit var serveur: MockWebServer
    private lateinit var clientHttp: ClientHttp

    @Before
    fun initialiser() {
        serveur = MockWebServer()
        serveur.start()
        clientHttp = ClientHttp(serveur.url("/").toString())
    }

    @After
    fun nettoyer() {
        serveur.shutdown()
    }

    @Test
    fun `une réponse réussie retourne le corps de la réponse`() {
        val corps = """{"message":"Succès"}"""

        serveur.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(corps)
        )

        val résultat = clientHttp.get("/articles")

        assertEquals(corps, résultat)
        val requête = serveur.takeRequest()
        assertEquals("GET", requête.method)
        assertEquals("/articles", requête.path)
    }

    @Test
    fun `une réponse 400 produit une erreur donnée invalide`() {
        serveur.enqueue(
            MockResponse()
                .setResponseCode(400)
                .setBody("""{"message":"Prix invalide"}""")
        )

        val erreur = assertThrows(
            ErreurDonnées.DonnéeInvalide::class.java
        ) {
            clientHttp.get("/articles")
        }

        assertEquals("Prix invalide", erreur.message)
    }

    @Test
    fun `une réponse 404 produit une erreur introuvable`() {
        serveur.enqueue(
            MockResponse()
                .setResponseCode(404)
                .setBody("""{"message":"Article introuvable"}""")
        )

        val erreur = assertThrows(
            ErreurDonnées.Introuvable::class.java
        ) {
            clientHttp.get("/articles/1")
        }

        assertEquals("Article introuvable", erreur.message)
    }

    @Test
    fun `une réponse 409 produit une erreur conflit`() {
        serveur.enqueue(
            MockResponse()
                .setResponseCode(409)
                .setBody("""{"message":"Article déjà vendu"}""")
        )

        val erreur = assertThrows(
            ErreurDonnées.Conflit::class.java
        ) {
            clientHttp.get("/articles/1")
        }

        assertEquals("Article déjà vendu", erreur.message)
    }

    @Test
    fun `une réponse 500 produit une erreur imprévue`() {
        serveur.enqueue(
            MockResponse()
                .setResponseCode(500)
                .setBody("""{"message":"Erreur interne"}""")
        )

        assertThrows(
            ErreurDonnées.Imprévue::class.java
        ) {
            clientHttp.get("/articles")
        }
    }

    @Test
    fun `un serveur arrêté produit une erreur serveur inaccessible`() {
        serveur.shutdown()

        assertThrows(
            ErreurDonnées.ServeurInaccessible::class.java
        ) {
            clientHttp.get("/articles")
        }
    }

    @Test
    fun `une réponse réussie en octets retourne le contenu binaire`() {
        val octets = byteArrayOf(1, 2, 3, 4)

        serveur.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(Buffer().write(octets))
        )

        val résultat = clientHttp.obtenirOctets(serveur.url("/photos/emma.jpg").toString())

        assertArrayEquals(octets, résultat)
        val requête = serveur.takeRequest()
        assertEquals("GET", requête.method)
        assertEquals("/photos/emma.jpg", requête.path)
    }

    @Test
    fun `une réponse 404 en octets produit une erreur introuvable`() {
        serveur.enqueue(MockResponse().setResponseCode(404))

        assertThrows(ErreurDonnées.Introuvable::class.java) {
            clientHttp.obtenirOctets(serveur.url("/photos/absente.jpg").toString())
        }
    }

    @Test
    fun `une adresse invalide en octets produit une erreur donnée invalide`() {
        assertThrows(ErreurDonnées.DonnéeInvalide::class.java) {
            clientHttp.obtenirOctets("ceci n'est pas une adresse")
        }
    }

    @Test
    fun `un serveur arrêté en octets produit une erreur serveur inaccessible`() {
        val adresse = serveur.url("/photos/emma.jpg").toString()
        serveur.shutdown()

        assertThrows(ErreurDonnées.ServeurInaccessible::class.java) {
            clientHttp.obtenirOctets(adresse)
        }
    }
}