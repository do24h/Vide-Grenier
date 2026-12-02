package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.domaine.entité.Annonce
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Convertit les articles JSON de l'API en entités du domaine.
 * Utilisé seulement par les sources HTTP : aucun JSON n'en sort.
 */
object ConvertisseurArticleApi {

    /** Frais de l'API quand l'article n'en précise pas (FRAIS_LIVRAISON = 7,00 $). */
    private const val FRAIS_LIVRAISON_PAR_DÉFAUT = 700L
    /** Statuts montrés dans Mes annonces : les articles retirés ou suspendus par la modération n'y sont pas. */
    private val STATUTS_ANNONCE = setOf("disponible", "vendu")

    /**
     * Lit une liste d'articles et retient l'identifiant de chacun dans le registre.
     * Seulement les articles disponibles si demandé ; un article que l'app ne sait pas
     * encore afficher (taille ou catégorie inconnue) est ignoré.
     */
    public fun lireArticles(
        corps: String,
        registre: RegistreArticles,
        seulementDisponibles: Boolean = true
    ): List<Article> {
        val tableau = JSONArray(corps)
        return List(tableau.length()) { indice -> tableau.getJSONObject(indice) }
            .filter { objet -> !seulementDisponibles || objet.optString("statut") == "disponible" }
            .mapNotNull { objet -> lireArticle(objet, registre) }
    }

    /**
     * Lit les articles d'une vendeuse en annonces : actives (disponibles) ou vendues.
     * Le nombre de favoris vaut 0 tant que l'API ne le fournit pas (champ nombreFavoris).
     */
    public fun lireAnnonces(corps: String, registre: RegistreArticles): List<Annonce> {
        val tableau = JSONArray(corps)
        return List(tableau.length()) { indice -> tableau.getJSONObject(indice) }
            .filter { objet -> objet.optString("statut") in STATUTS_ANNONCE }
            .mapNotNull { objet ->
                lireArticle(objet, registre)?.let { article ->
                    Annonce(
                        article = article,
                        estVendue = objet.optString("statut") == "vendu",
                        nombreFavoris = objet.optInt("nombreFavoris", 0)
                    )
                }
            }
    }

    /** Lit un article et retient son identifiant ; null si l'app ne sait pas encore l'afficher. */
    public fun lireArticle(objet: JSONObject, registre: RegistreArticles): Article? {
        val taille = lireTaille(objet.getString("taille")) ?: return null
        val catégorie = lireCatégorie(objet.optJSONObject("categorie")?.optString("nom")) ?: return null
        val photos = objet.optJSONArray("photos")
            ?.let { tableau -> List(tableau.length()) { indice -> tableau.getString(indice) } }
            ?: emptyList()

        val article = Article(
            titre = objet.getString("nom"),
            prix = enCents(objet, "prix") ?: 0L,
            taille = taille,
            catégorie = catégorie,
            état = lireÉtat(objet.getString("etat")),
            marque = objet.getString("marque"),
            genre = lireGenre(objet.getString("genre")),
            description = objet.getString("description"),
            vendeur = objet.optJSONObject("vendeur")?.optString("prenom").orEmpty(),
            quartier = objet.optJSONObject("quartier")?.optString("nom").orEmpty(),
            largeurCm = objet.optDouble("largeurCm", 0.0).toInt(),
            longueurCm = objet.optDouble("longueurCm", 0.0).toInt(),
            prixLivraison = enCents(objet, "fraisLivraison") ?: FRAIS_LIVRAISON_PAR_DÉFAUT,
            prixPrécédent = enCents(objet, "prixPrecedent"),
            photoUri = photos.firstOrNull(),
            photosUri = photos
        )

        registre.retenir(article, objet.getInt("id"))
        return article
    }

    /**
     * Construit le corps de POST /articles. Les montants en cents redeviennent des dollars exacts
     * (1250 → 12.50) ; les dimensions à 0 et la couleur sont omises (champs facultatifs de l'API).
     */
    public fun convertirEnJsonCréation(
        article: Article,
        catégorieId: Int,
        quartierId: Int,
        vendeurId: Int
    ): String {
        val photos = article.photosUri.ifEmpty { listOfNotNull(article.photoUri) }

        return JSONObject().apply {
            put("nom", article.titre)
            put("description", article.description)
            put("marque", article.marque)
            put("etat", écrireÉtat(article.état))
            put("taille", article.taille.name)
            put("genre", article.genre.name.lowercase())
            put("prix", BigDecimal.valueOf(article.prix, 2))
            put("photos", JSONArray(photos))
            put("categorieId", catégorieId)
            put("quartierId", quartierId)
            put("vendeurId", vendeurId)
            put("fraisLivraison", BigDecimal.valueOf(article.prixLivraison, 2))
            if (article.largeurCm > 0) put("largeurCm", article.largeurCm)
            if (article.longueurCm > 0) put("longueurCm", article.longueurCm)
        }.toString()
    }

    /** Nom de la catégorie tel que l'API l'écrit (« Hauts »). */
    public fun nomCatégorie(catégorie: Catégorie): String =
        when (catégorie) {
            Catégorie.HAUTS -> "Hauts"
            Catégorie.PANTALONS -> "Pantalons"
            Catégorie.ROBES -> "Robes"
            Catégorie.ACCESSOIRES -> "Accessoires"
        }

    private fun écrireÉtat(état: État): String =
        when (état) {
            État.NEUF -> "neuf"
            État.TRÈS_BON -> "tres_bon"
            État.BON -> "bon"
        }

    /** Convertit un montant de l'API (25.0) en cents (2500) sans passer par un calcul en Double. */
    private fun enCents(objet: JSONObject, clé: String): Long? {
        if (!objet.has(clé) || objet.isNull(clé)) {
            return null
        }
        return BigDecimal(objet.get(clé).toString())
            .movePointRight(2)
            .setScale(0, RoundingMode.HALF_UP)
            .longValueExact()
    }

    /** XS à XL ; les pointures (EU, US) seront lues après le ticket 248. */
    private fun lireTaille(texte: String): Taille? =
        Taille.entries.firstOrNull { taille -> taille.name == texte }

    /** Catégorie d'après son nom dans l'API ; Chaussures sera ajoutée au ticket 248. */
    private fun lireCatégorie(nom: String?): Catégorie? =
        when (nom?.lowercase()) {
            "hauts" -> Catégorie.HAUTS
            "pantalons" -> Catégorie.PANTALONS
            "robes" -> Catégorie.ROBES
            "accessoires" -> Catégorie.ACCESSOIRES
            else -> null
        }

    private fun lireÉtat(texte: String): État =
        when (texte) {
            "neuf" -> État.NEUF
            "tres_bon" -> État.TRÈS_BON
            else -> État.BON
        }

    private fun lireGenre(texte: String): Genre =
        when (texte) {
            "femme" -> Genre.FEMME
            "homme" -> Genre.HOMME
            else -> Genre.UNISEXE
        }
}