package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article
import org.json.JSONArray
import org.json.JSONObject
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import org.json.JSONException

object ConvertisseurArticleJson {

    /** Convertit un article en objet JSON, avec la clé interne que la source lui attribue. */
    public fun convertirEnJson(article: Article, clé: Long): JSONObject {
        return JSONObject().apply {
            put("identifiant", clé)
            put("titre", article.titre)
            put("prixCents", article.prix)
            put("taille", article.taille.name)
            put("categorie", article.catégorie.name)
            put("etat", article.état.name)
            put("marque", article.marque)
            put("genre", article.genre.name)
            put("description", article.description)
            put("vendeur", article.vendeur)
            put("quartier", article.quartier)
            put("largeurCm", article.largeurCm)
            put("longueurCm", article.longueurCm)
            put("prixLivraisonCents", article.prixLivraison)
            put(
                "prixPrecedentCents",
                article.prixPrécédent ?: JSONObject.NULL
            )
            put("courrielVendeur", article.courrielVendeur)
            put("photoUri", article.photoUri ?: JSONObject.NULL)
            put("photosUri", JSONArray(article.photosUri))
        }
    }

    /** Retourne la clé interne enregistrée dans un objet JSON. */
    public fun lireClé(objetJson: JSONObject): Long =
        objetJson.getLong("identifiant")

    /** Reconstruit un article à partir d'un objet JSON. La clé interne ne fait pas partie de l'article. */
    public fun convertirEnArticle(
        objetJson: JSONObject
    ): Article {
        val tableauPhotos = objetJson.getJSONArray("photosUri")

        val photos = List(tableauPhotos.length()) { indice ->
            tableauPhotos.getString(indice)
        }

        return Article(
            titre = objetJson.getString("titre"),
            prix = MontantsJson.lireCents(objetJson, "prixCents", "prix")
                ?: throw JSONException("Prix manquant"),
            taille = lireValeur<Taille>(objetJson.getString("taille")),
            catégorie = lireValeur<Catégorie>(objetJson.getString("categorie")),
            état = lireValeur<État>(objetJson.getString("etat")),
            marque = objetJson.getString("marque"),
            genre = lireValeur<Genre>(objetJson.getString("genre")),
            description = objetJson.getString("description"),
            vendeur = objetJson.getString("vendeur"),
            quartier = objetJson.getString("quartier"),
            largeurCm = objetJson.getInt("largeurCm"),
            longueurCm = objetJson.getInt("longueurCm"),
            prixLivraison = MontantsJson.lireCents(objetJson, "prixLivraisonCents", "prixLivraison")
                ?: throw JSONException("Prix de livraison manquant"),
            prixPrécédent = MontantsJson.lireCents(objetJson, "prixPrecedentCents", "prixPrecedent"),
            courrielVendeur = objetJson.getString("courrielVendeur"),
            photoUri = if (objetJson.isNull("photoUri")) {
                null
            } else {
                objetJson.getString("photoUri")
            },
            photosUri = photos
        )
    }


    /**
     * Retrouve une valeur d'enum à partir du texte enregistré.
     * Accepte le nom de la valeur (« TRÈS_BON ») et l'ancien format en texte français (« Très bon »).
     * Retourne la première valeur si le texte ne correspond à aucune, par exemple un champ resté vide.
     */
    public inline fun <reified T : Enum<T>> lireValeur(texte: String): T {
        val nom = texte.trim().uppercase().replace(' ', '_')
        return enumValues<T>().firstOrNull { valeur -> valeur.name == nom }
            ?: enumValues<T>().first()
    }
}