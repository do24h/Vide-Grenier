package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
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

class SourceArticlesHttpTests {

    private lateinit var serveur: MockWebServer
    private lateinit var source: SourceArticlesHttp

    @Before
    fun initialiser() {
        serveur = MockWebServer()
        serveur.start()
        source = SourceArticlesHttp(ClientHttp(serveur.url("/").toString()), RegistreArticles())
    }

    @After
    fun nettoyer() {
        serveur.shutdown()
    }

    private fun articleJson(id: Int, nom: String, statut: String = "disponible"): String = """
        {"id": $id, "nom": "$nom", "description": "Peu porté", "marque": "Gap",
         "etat": "bon", "taille": "M", "genre": "femme", "prix": 35.0,
         "categorie": {"nom": "Pantalons"}, "quartier": {"nom": "Plateau"},
         "vendeur": {"id": 1, "prenom": "Camille", "photo": null},
         "photos": [], "statut": "$statut", "prixPrecedent": null, "fraisLivraison": 5.0}
    """.trimIndent()

    @Test
    fun `étant donné deux articles lorsqu'on liste sans tri alors le plus récent est en premier`() = runTest {
        serveur.enqueue(MockResponse().setBody("[${articleJson(3, "Jean slim")},${articleJson(4, "Robe")}]"))

        val articles = source.listerArticles(trierParPrix = false)

        assertEquals(listOf("Robe", "Jean slim"), articles.map { it.titre })
        assertEquals("/articles", serveur.takeRequest().path)
    }

    @Test
    fun `étant donné le tri par prix lorsqu'on liste alors l'ordre de l'API est gardé`() = runTest {
        serveur.enqueue(MockResponse().setBody("[${articleJson(3, "Jean slim")},${articleJson(4, "Robe")}]"))

        val articles = source.listerArticles(trierParPrix = true)

        assertEquals(listOf("Jean slim", "Robe"), articles.map { it.titre })
        assertEquals("/articles?tri=prix_asc", serveur.takeRequest().path)
    }

    @Test
    fun `étant donné un nouvel article lorsqu'on le publie alors la catégorie et le quartier viennent de l'API`() = runTest {
        serveur.enqueue(MockResponse().setBody("""[{"id": 1, "nom": "Hauts"}, {"id": 2, "nom": "Pantalons"}]"""))
        serveur.enqueue(MockResponse().setBody("""{"id": 1, "prenom": "Camille", "quartierId": 3}"""))
        serveur.enqueue(MockResponse().setResponseCode(201).setBody(articleJson(9, "Pantalon neuf")))
        val article = Article(
            titre = "Pantalon neuf", prix = 3500, taille = Taille.M, catégorie = Catégorie.PANTALONS,
            état = État.NEUF, marque = "Gap", genre = Genre.FEMME, description = "Jamais porté",
            vendeur = "Camille", quartier = "Plateau", largeurCm = 0, longueurCm = 0,
            prixLivraison = 500, photoUri = "content://photo/1"
        )

        source.publierArticle(article)

        assertEquals("/categories", serveur.takeRequest().path)
        assertEquals("/utilisateurs/1", serveur.takeRequest().path)
        val création = serveur.takeRequest()
        assertEquals("POST", création.method)
        assertEquals("/articles", création.path)
        val corps = JSONObject(création.body.readUtf8())
        assertEquals(2, corps.getInt("categorieId"))
        assertEquals(3, corps.getInt("quartierId"))
        assertEquals(1, corps.getInt("vendeurId"))
    }

    @Test
    fun `étant donné une catégorie absente de l'API lorsqu'on publie alors une donnée invalide est levée`() = runTest {
        serveur.enqueue(MockResponse().setBody("[]"))
        val article = Article(
            titre = "Sac", prix = 4000, taille = Taille.M, catégorie = Catégorie.ACCESSOIRES,
            état = État.BON, marque = "Coach", genre = Genre.FEMME, description = "Cuir",
            vendeur = "Camille", quartier = "Plateau", largeurCm = 0, longueurCm = 0, prixLivraison = 500
        )

        try {
            source.publierArticle(article)
            fail("Une donnée invalide était attendue")
        } catch (erreur: ErreurDonnées.DonnéeInvalide) {
            // attendu
        }
    }

    @Test
    fun `étant donné les articles de la vendeuse lorsqu'on liste les annonces alors on appelle ses articles`() = runTest {
        serveur.enqueue(MockResponse().setBody("[${articleJson(3, "Jean slim")},${articleJson(1, "Chandail", "vendu")}]"))

        val annonces = source.listerAnnonces()

        assertEquals(2, annonces.size)
        assertEquals("/utilisateurs/1/articles", serveur.takeRequest().path)
    }

    @Test
    fun `étant donné un JSON invalide lorsqu'on liste alors une erreur imprévue est levée`() = runTest {
        serveur.enqueue(MockResponse().setBody("invalide"))

        try {
            source.listerArticles(trierParPrix = false)
            fail("Une erreur imprévue était attendue")
        } catch (erreur: ErreurDonnées.Imprévue) {
            // attendu
        }
    }

    @Test
    fun `étant donné une erreur 404 de l'API lorsqu'on liste alors elle passe telle quelle`() = runTest {
        serveur.enqueue(MockResponse().setResponseCode(404))

        try {
            source.listerArticles(trierParPrix = false)
            fail("Une erreur introuvable était attendue")
        } catch (erreur: ErreurDonnées.Introuvable) {
            // attendu
        }
    }
}