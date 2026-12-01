package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Article
import org.json.JSONArray
import org.json.JSONObject

/**
 * Convertit les favoris JSON de l'API en articles du domaine.
 * Les identifiants restent dans la couche des données.
 */
internal object ConvertisseurFavoriApi {

    data class FavoriLu(
        val identifiant: Int,
        val article: Article
    )

    /** Lit un favori et convertit son article. */
    public fun lireFavori(
        objet: JSONObject,
        registre: RegistreArticles
    ): FavoriLu? {
        val article = ConvertisseurArticleApi.lireArticle(
            objet.getJSONObject("article"),
            registre
        ) ?: return null

        return FavoriLu(
            identifiant = objet.getInt("id"),
            article = article
        )
    }

    /** Lit la liste des favoris renvoyés par l'API. */
    public fun lireFavoris(
        corps: String,
        registre: RegistreArticles
    ): List<FavoriLu> {
        val tableau = JSONArray(corps)

        return List(tableau.length()) { indice ->
            tableau.getJSONObject(indice)
        }.mapNotNull { objet ->
            lireFavori(objet, registre)
        }
    }

    /** Construit le corps JSON pour POST /favoris. */
    public fun convertirEnJsonCréation(
        articleId: Int
    ): String =
        JSONObject().apply {
            put("articleId", articleId)
        }.toString()
}