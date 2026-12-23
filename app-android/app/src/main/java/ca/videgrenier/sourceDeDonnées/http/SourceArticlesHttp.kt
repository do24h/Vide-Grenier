package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Annonce
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.sourceDeDonnées.SourceArticles
import ca.videgrenier.domaine.entité.Catégorie
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONException

/**
 * Source des articles branchée sur l'API Vide Grenier.
 * Elle rend des entités du domaine : le JSON et les identifiants de l'API ne sortent pas d'ici.
 * Elle ne change pas de fil d'exécution : les présentateurs appellent les modèles en arrière-plan.
 */
class SourceArticlesHttp(
    private val client: ClientHttp,
    private val registre: RegistreArticles,
    private val identifiantUtilisateur: Int = UTILISATEUR_COURANT
) : SourceArticles {

    /**
     * Retourne les articles disponibles (GET /articles).
     * Triés par prix si demandé ; sinon du plus récent au plus ancien,
     * car l'API les renvoie par identifiant croissant.
     */
    public override suspend fun listerArticles(trierParPrix: Boolean): List<Article> {
        try {
            if (trierParPrix) {
                return ConvertisseurArticleApi.lireArticles(client.get("/articles?tri=prix_asc"), registre)
            }
            return ConvertisseurArticleApi.lireArticles(client.get("/articles"), registre).reversed()
        } catch (e: JSONException) {
            throw ErreurDonnées.Imprévue()
        } catch (e: IllegalArgumentException) {
            throw ErreurDonnées.Imprévue()
        }
    }

    /**
     * Publie l'article (POST /articles) avec la catégorie et le quartier de l'API, puis retient l'identifiant de l'article créé.
     */
    public override suspend fun publierArticle(article: Article) {
        try {
            val corps = ConvertisseurArticleApi.convertirEnJsonCréation(
                article = article,
                catégorieId = trouverCatégorie(article.catégorie),
                quartierId = trouverQuartierUtilisateur(),
                vendeurId = identifiantUtilisateur
            )
            ConvertisseurArticleApi.lireArticle(JSONObject(client.post("/articles", corps)), registre)
        } catch (e: JSONException) {
            throw ErreurDonnées.Imprévue()
        } catch (e: IllegalArgumentException) {
            throw ErreurDonnées.Imprévue()
        }
    }

    /** Retourne les annonces de l'utilisateur connecté, actives et vendues (GET /utilisateurs/{id}/articles). */
    public override suspend fun listerAnnonces(): List<Annonce> {
        try {
            return ConvertisseurArticleApi.lireAnnonces(
                client.get("/utilisateurs/$identifiantUtilisateur/articles"),
                registre
            )
        } catch (e: JSONException) {
            throw ErreurDonnées.Imprévue()
        } catch (e: IllegalArgumentException) {
            throw ErreurDonnées.Imprévue()
        }
    }

    /** Retrouve l'identifiant de la catégorie dans l'API (GET /categories), d'après son nom. */
    private fun trouverCatégorie(catégorie: Catégorie): Int {
        val nom = ConvertisseurArticleApi.nomCatégorie(catégorie)
        val catégories = JSONArray(client.get("/categories"))

        for (indice in 0 until catégories.length()) {
            val objet = catégories.getJSONObject(indice)
            if (objet.getString("nom").equals(nom, ignoreCase = true)) {
                return objet.getInt("id")
            }
        }

        throw ErreurDonnées.DonnéeInvalide("Catégorie absente de l'API : $nom")
    }

    /** Quartier de l'utilisateur connecté (GET /utilisateurs/{id}), ou le premier quartier s'il n'en a pas. */
    private fun trouverQuartierUtilisateur(): Int =
        JSONObject(client.get("/utilisateurs/$identifiantUtilisateur"))
            .optInt("quartierId", QUARTIER_PAR_DÉFAUT)


    private companion object {
        /** Utilisateur courant de l'API tant que la connexion n'est pas branchée. */
        const val UTILISATEUR_COURANT = 1
        /** Quartier utilisé quand l'utilisateur n'en a pas (1 = Plateau-Mont-Royal). */
        const val QUARTIER_PAR_DÉFAUT = 1
    }
}