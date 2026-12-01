package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.ÉtatCommande
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.math.BigDecimal

object ConvertisseurCommandeApi {

    /** Lit les commandes de cet utilisateur sans exposer les identifiants ni le JSON au domaine. */
    public fun lireCommandes(
        corps: String,
        registre: RegistreArticles,
        identifiantUtilisateur: Int = 1
    ): List<EntitéCommande> {
        val tableau = JSONArray(corps)
        return List(tableau.length()) { position ->
            lireCommande(tableau.getJSONObject(position), registre, identifiantUtilisateur)
        }.filterNotNull()
    }

    /** Convertit une commande ; ignore celles d'autres membres ou dont l'article n'est pas pris en charge. */
    public fun lireCommande(
        objet: JSONObject,
        registre: RegistreArticles,
        identifiantUtilisateur: Int = 1
    ): EntitéCommande? {
        val rôle = when (identifiantUtilisateur) {
            objet.getInt("acheteurId") -> RôleCommande.ACHAT
            objet.getInt("vendeurId") -> RôleCommande.VENTE
            else -> return null
        }
        val état = when (objet.getString("statut")) {
            "en_attente" -> ÉtatCommande.EN_COURS
            "payee" -> ÉtatCommande.FINALISÉE
            "annulee" -> ÉtatCommande.ANNULÉE
            else -> throw JSONException("Statut de commande inconnu")
        }
        val prix = BigDecimal(objet.get("prixArticle").toString())
            .movePointRight(2)
            .longValueExact()
        if (prix < 0) throw JSONException("Prix de commande négatif")
        val article = ConvertisseurArticleApi.lireArticle(objet.getJSONObject("article"), registre)
            ?: return null

        return EntitéCommande(article = article, prix = prix, rôle = rôle, état = état)
    }
}
