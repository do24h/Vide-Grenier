package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ConvertisseurArticleApiTests {

    private lateinit var registre: RegistreArticles

    @Before
    fun initialiser() {
        registre = RegistreArticles()
    }

    /** Construit un article JSON comme ceux de GET /articles. */
    private fun articleJson(
        id: Int = 3,
        nom: String = "Jean slim",
        prix: String = "35.0",
        taille: String = "M",
        catégorie: String = "Pantalons",
        statut: String = "disponible",
        prixPrécédent: String = "45.0",
        fraisLivraison: String = "5.0"
    ): String = """
        {"id": $id, "nom": "$nom", "description": "Peu porté", "marque": "Gap",
         "etat": "bon", "taille": "$taille", "genre": "femme", "prix": $prix,
         "categorie": {"nom": "$catégorie"}, "quartier": {"nom": "Plateau"},
         "vendeur": {"id": 1, "prenom": "Camille", "photo": null},
         "photos": ["https://exemple.com/photos/3.jpg"], "statut": "$statut",
         "prixPrecedent": $prixPrécédent, "fraisLivraison": $fraisLivraison}
    """.trimIndent()

    @Test
    fun `étant donné un article de l'API lorsqu'on le lit alors ses montants sont en cents`() {
        val articles = ConvertisseurArticleApi.lireArticles("[${articleJson()}]", registre)

        assertEquals(1, articles.size)
        val article = articles[0]
        assertEquals("Jean slim", article.titre)
        assertEquals(3500L, article.prix)
        assertEquals(4500L, article.prixPrécédent)
        assertEquals(500L, article.prixLivraison)
        assertEquals(Taille.M, article.taille)
        assertEquals(Catégorie.PANTALONS, article.catégorie)
        assertEquals(État.BON, article.état)
        assertEquals(Genre.FEMME, article.genre)
        assertEquals("Camille", article.vendeur)
        assertEquals("Plateau", article.quartier)
        assertEquals("https://exemple.com/photos/3.jpg", article.photoUri)
    }

    @Test
    fun `étant donné un article sans frais ni prix précédent lorsqu'on le lit alors les frais valent 7 dollars`() {
        val json = articleJson(prixPrécédent = "null", fraisLivraison = "null")

        val article = ConvertisseurArticleApi.lireArticles("[$json]", registre)[0]

        assertEquals(700L, article.prixLivraison)
        assertNull(article.prixPrécédent)
    }

    @Test
    fun `étant donné une pointure ou une catégorie inconnue lorsqu'on lit les articles alors l'article est ignoré`() {
        val pointure = articleJson(id = 8, taille = "EU 38")
        val chaussures = articleJson(id = 9, catégorie = "Chaussures")

        val articles = ConvertisseurArticleApi.lireArticles("[$pointure,$chaussures]", registre)

        assertTrue(articles.isEmpty())
    }

    @Test
    fun `étant donné un article vendu lorsqu'on lit le catalogue alors il n'apparaît pas`() {
        val articles = ConvertisseurArticleApi.lireArticles("[${articleJson(statut = "vendu")}]", registre)

        assertTrue(articles.isEmpty())
    }

    @Test
    fun `étant donné un article lu lorsqu'on consulte le registre alors son identifiant de l'API est retenu`() {
        val article = ConvertisseurArticleApi.lireArticles("[${articleJson(id = 42)}]", registre)[0]

        assertEquals(42, registre.identifiantDe(article))
    }

    @Test
    fun `étant donné un article actif et un vendu lorsqu'on lit les annonces alors chacune a son statut`() {
        val active = articleJson(id = 3)
        val vendue = articleJson(id = 1, nom = "Chandail en laine", statut = "vendu")

        val annonces = ConvertisseurArticleApi.lireAnnonces("[$active,$vendue]", registre)

        assertEquals(2, annonces.size)
        assertFalse(annonces[0].estVendue)
        assertTrue(annonces[1].estVendue)
        assertEquals(0, annonces[0].nombreFavoris)
    }

    @Test
    fun `étant donné un article à publier lorsqu'on construit le corps alors les montants sont en dollars`() {
        val article = Article(
            titre = "T-shirt", prix = 1250, taille = Taille.M, catégorie = Catégorie.HAUTS,
            état = État.TRÈS_BON, marque = "Simons", genre = Genre.FEMME, description = "Coton",
            vendeur = "Camille", quartier = "Plateau", largeurCm = 0, longueurCm = 0,
            prixLivraison = 500, photoUri = "content://photo/1",
            photosUri = listOf("content://photo/1", "content://photo/2")
        )

        val corps = JSONObject(ConvertisseurArticleApi.convertirEnJsonCréation(article, 2, 3, 1))

        assertEquals(12.5, corps.getDouble("prix"), 0.0)
        assertEquals(5.0, corps.getDouble("fraisLivraison"), 0.0)
        assertEquals("tres_bon", corps.getString("etat"))
        assertEquals("femme", corps.getString("genre"))
        assertEquals("M", corps.getString("taille"))
        assertEquals(2, corps.getInt("categorieId"))
        assertEquals(3, corps.getInt("quartierId"))
        assertEquals(1, corps.getInt("vendeurId"))
        assertEquals(2, corps.getJSONArray("photos").length())
        assertFalse(corps.has("largeurCm"))
    }

    // Tests de la conversion par arrondi simple (ticket 362, Doha)

    /** Fournit un article au format de l'API. */
    public fun créerArticle(): JSONObject = JSONObject("""
        {"id":1,"nom":"Chemise","prix":35.0,"taille":"M","categorie":{"nom":"Hauts"},
         "etat":"bon","marque":"Simons","genre":"unisexe","description":"Chemise bleue"}
    """.trimIndent())

    /** Vérifie la conversion du prix et l'arrondi des frais de livraison. */
    @Test
    public fun `les montants sont convertis par arrondi simple`() {
        val objet = créerArticle().put("fraisLivraison", 2.346).put("prixPrecedent", 40.0)
        val article = ConvertisseurArticleApi.lireArticle(objet, RegistreArticles())!!
        assertEquals(3500L, article.prix)
        assertEquals(235L, article.prixLivraison)
        assertEquals(4000L, article.prixPrécédent)
    }

    /** Vérifie les valeurs par défaut lorsque les montants facultatifs sont absents. */
    @Test
    public fun `un prix précédent absent reste nul`() {
        val article = ConvertisseurArticleApi.lireArticle(créerArticle(), RegistreArticles())!!
        assertNull(article.prixPrécédent)
        assertEquals(700L, article.prixLivraison)
    }

    /** Vérifie les valeurs par défaut lorsque les montants facultatifs sont nuls. */
    @Test
    public fun `un prix précédent nul reste nul`() {
        val objet = créerArticle().put("prixPrecedent", JSONObject.NULL)
            .put("fraisLivraison", JSONObject.NULL)
        val article = ConvertisseurArticleApi.lireArticle(objet, RegistreArticles())!!
        assertNull(article.prixPrécédent)
        assertEquals(700L, article.prixLivraison)
    }
}
