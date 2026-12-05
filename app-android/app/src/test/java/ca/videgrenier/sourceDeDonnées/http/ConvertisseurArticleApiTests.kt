package ca.videgrenier.sourceDeDonnées.http

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConvertisseurArticleApiTests {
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
