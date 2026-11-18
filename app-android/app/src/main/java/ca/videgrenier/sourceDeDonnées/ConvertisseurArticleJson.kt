package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article
import org.json.JSONArray
import org.json.JSONObject

object ConvertisseurArticleJson {

    /** Convertit un article en objet JSON. */
    public fun convertirEnJson(article: Article): JSONObject {
        return JSONObject().apply {
            put("identifiant", article.identifiant)
            put("titre", article.titre)
            put("prix", article.prix)
            put("taille", article.taille)
            put("categorie", article.categorie)
            put("etat", article.etat)
            put("marque", article.marque)
            put("genre", article.genre)
            put("description", article.description)
            put("vendeur", article.vendeur)
            put("quartier", article.quartier)
            put("largeurCm", article.largeurCm)
            put("longueurCm", article.longueurCm)
            put("prixLivraison", article.prixLivraison)
            put(
                "prixPrecedent",
                article.prixPrecedent ?: JSONObject.NULL
            )
            put("courrielVendeur", article.courrielVendeur)
            put("photoUri", article.photoUri ?: JSONObject.NULL)
            put("photosUri", JSONArray(article.photosUri))
        }
    }

    /** Reconstruit un article à partir d'un objet JSON. */
    public fun convertirEnArticle(
        objetJson: JSONObject
    ): Article {
        val tableauPhotos = objetJson.getJSONArray("photosUri")

        val photos = List(tableauPhotos.length()) { indice ->
            tableauPhotos.getString(indice)
        }

        return Article(
            identifiant = objetJson.getLong("identifiant"),
            titre = objetJson.getString("titre"),
            prix = objetJson.getDouble("prix"),
            taille = objetJson.getString("taille"),
            categorie = objetJson.getString("categorie"),
            etat = objetJson.getString("etat"),
            marque = objetJson.getString("marque"),
            genre = objetJson.getString("genre"),
            description = objetJson.getString("description"),
            vendeur = objetJson.getString("vendeur"),
            quartier = objetJson.getString("quartier"),
            largeurCm = objetJson.getInt("largeurCm"),
            longueurCm = objetJson.getInt("longueurCm"),
            prixLivraison = objetJson.getDouble("prixLivraison"),
            prixPrecedent = if (objetJson.isNull("prixPrecedent")) {
                null
            } else {
                objetJson.getDouble("prixPrecedent")
            },
            courrielVendeur = objetJson.getString("courrielVendeur"),
            photoUri = if (objetJson.isNull("photoUri")) {
                null
            } else {
                objetJson.getString("photoUri")
            },
            photosUri = photos
        )
    }
}