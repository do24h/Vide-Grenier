package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.sourceDeDonnées.SourceCommandes
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class SourceCommandesHttp(
    private val clientHttp: ClientHttp,
    private val registre: RegistreArticles
) : SourceCommandes {

    /** Charge les commandes du membre 1 et convertit les réponses invalides en erreur du domaine. */
    public override suspend fun listerCommandes(): List<EntitéCommande> {
        val corps = clientHttp.get("/commandes")
        return try {
            ConvertisseurCommandeApi.lireCommandes(compléterArticles(corps), registre)
        } catch (exception: JSONException) {
            throw ErreurDonnées.Imprévue()
        } catch (exception: IllegalArgumentException) {
            throw ErreurDonnées.Imprévue()
        } catch (exception: ArithmeticException) {
            throw ErreurDonnées.Imprévue()
        }
    }

    /**
     * Dans GET /commandes, l'article d'une commande n'a pas de catégorie.
     * Sans elle, le convertisseur ignore l'article : on remplace donc cet article
     * par l'article complet de GET /articles/{id}, qui renvoie aussi les articles vendus.
     */
    private fun compléterArticles(corps: String): String {
        val commandes = JSONArray(corps)

        for (indice in 0 until commandes.length()) {
            val commande = commandes.getJSONObject(indice)
            val article = commande.getJSONObject("article")

            if (!article.has("categorie")) {
                val articleComplet = clientHttp.get("/articles/${article.getInt("id")}")
                commande.put("article", JSONObject(articleComplet))
            }
        }

        return commandes.toString()
    }
}
