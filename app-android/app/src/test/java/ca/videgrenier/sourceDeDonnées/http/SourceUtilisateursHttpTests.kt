package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Utilisateur
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.sourceDeDonnées.SourceUtilisateurs
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class SourceUtilisateursHttpTests {

    private lateinit var serveur: MockWebServer
    private lateinit var sourceLocale: SourceLocaleTest
    private lateinit var source: SourceUtilisateursHttp

    @Before
    fun préparer() {
        serveur = MockWebServer()
        serveur.start()
        sourceLocale = SourceLocaleTest()

        source = SourceUtilisateursHttp(
            ClientHttp(serveur.url("/").toString()),
            sourceLocale
        )
    }

    @After
    fun nettoyer() {
        serveur.shutdown()
    }

    @Test
    fun `le profil provient de API`() = runBlocking {
        serveur.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """{"id":1,"prenom":"Emma","photo":"https://exemple.com/photo.jpg"}"""
                )
        )

        val utilisateur = source.obtenirUtilisateurConnecté()

        assertEquals("Emma", utilisateur.prénom)
        assertEquals(
            "https://exemple.com/photo.jpg",
            utilisateur.photo
        )
    }

    @Test
    fun `la requête utilise GET et identifiant 1`() = runBlocking {
        serveur.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"id":1,"prenom":"Emma","photo":null}""")
        )

        source.obtenirUtilisateurConnecté()

        val requête = serveur.takeRequest()

        assertEquals("GET", requête.method)
        assertEquals("/utilisateurs/1", requête.path)
    }

    @Test
    fun `une photo nulle reste nulle`() = runBlocking {
        serveur.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"id":1,"prenom":"Emma","photo":null}""")
        )

        val utilisateur = source.obtenirUtilisateurConnecté()

        assertNull(utilisateur.photo)
    }

    @Test
    fun `un serveur inaccessible produit une erreur réseau`() {
        serveur.shutdown()

        assertThrows(ErreurDonnées.ServeurInaccessible::class.java) {
            runBlocking {
                source.obtenirUtilisateurConnecté()
            }
        }
    }

    @Test
    fun `un utilisateur inexistant produit une erreur introuvable`() {
        serveur.enqueue(
            MockResponse().setResponseCode(404)
        )

        assertThrows(ErreurDonnées.Introuvable::class.java) {
            runBlocking {
                source.obtenirUtilisateurConnecté()
            }
        }
    }

    @Test
    fun `un JSON invalide produit une erreur imprévue`() {
        serveur.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("JSON invalide")
        )

        assertThrows(ErreurDonnées.Imprévue::class.java) {
            runBlocking {
                source.obtenirUtilisateurConnecté()
            }
        }
    }

    @Test
    fun `le mode vacances activé localement est conservé`() = runBlocking {
        sourceLocale.modifierModeVacances(true)

        serveur.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"id":1,"prenom":"Emma","photo":null}""")
        )

        val utilisateur = source.obtenirUtilisateurConnecté()

        assertTrue(utilisateur.modeVacances)
    }

    @Test
    fun `le mode vacances désactivé localement est conservé`() = runBlocking {
        sourceLocale.modifierModeVacances(false)

        serveur.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"id":1,"prenom":"Emma","photo":null}""")
        )

        val utilisateur = source.obtenirUtilisateurConnecté()

        assertFalse(utilisateur.modeVacances)
    }

    @Test
    fun `la modification du mode vacances reste locale`() = runBlocking {
        source.modifierModeVacances(true)

        assertTrue(
            sourceLocale.obtenirUtilisateurConnecté().modeVacances
        )

        source.modifierModeVacances(false)

        assertFalse(
            sourceLocale.obtenirUtilisateurConnecté().modeVacances
        )

        assertEquals(0, serveur.requestCount)
    }

    @Test
    fun `la photo est téléchargée à l'adresse reçue`() = runBlocking {
        val octets = byteArrayOf(9, 8, 7)

        serveur.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(okio.Buffer().write(octets))
        )

        val résultat = source.obtenirPhoto(serveur.url("/photos/emma.jpg").toString())

        assertArrayEquals(octets, résultat)
        assertEquals("/photos/emma.jpg", serveur.takeRequest().path)
    }

    private class SourceLocaleTest : SourceUtilisateurs {

        private var modeVacances = false
        public override suspend fun obtenirPhoto(url: String): ByteArray? = null

        public override suspend fun obtenirUtilisateurConnecté(): Utilisateur {
            return Utilisateur(
                prénom = "Utilisateur local",
                photo = null,
                modeVacances = modeVacances
            )
        }

        public override suspend fun modifierModeVacances(estActivé: Boolean) {
            modeVacances = estActivé
        }
    }
}