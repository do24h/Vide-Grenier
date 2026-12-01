package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.entité.TypeMouvement
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Convertit le JSON du porte-monnaie de l'API en entités du domaine, montants en cents.
 * Types de l'API : vente_creditee → VENTE, achat_debite → ACHAT, retrait → TRANSFERT.
 * Les autres types (depot, correction_moderateur) n'existent pas dans l'application et sont ignorés.
 */
object ConvertisseurPortefeuilleApi {

    /**
     * Lit GET /utilisateurs/{id}/portefeuille : le solde,
     * et le montant en attente = la somme des ventes créditées encore en attente.
     */
    public fun lirePortefeuille(corps: String): Portefeuille {
        val objet = JSONObject(corps)
        val mouvements = objet.optJSONArray("mouvements") ?: JSONArray()
        var montantEnAttente = 0L

        for (indice in 0 until mouvements.length()) {
            val mouvement = mouvements.getJSONObject(indice)
            if (mouvement.getString("type") == TYPE_VENTE &&
                mouvement.optString("statut") == STATUT_EN_ATTENTE
            ) {
                montantEnAttente += enCents(mouvement.get("montant"))
            }
        }

        return Portefeuille(
            solde = enCents(objet.get("solde")),
            montantEnAttente = montantEnAttente
        )
    }

    /**
     * Lit GET /utilisateurs/{id}/portefeuille/mouvements.
     * titresCommandes associe l'identifiant d'une commande au nom de son article :
     * c'est le titre affiché pour une vente ou un achat.
     */
    public fun lireMouvements(corps: String, titresCommandes: Map<Int, String>): List<Mouvement> {
        val tableau = JSONArray(corps)
        return (0 until tableau.length()).mapNotNull { indice ->
            lireMouvement(tableau.getJSONObject(indice), titresCommandes)
        }
    }

    /** Lit GET /commandes : associe l'identifiant de chaque commande au nom de son article. */
    public fun lireTitresCommandes(corps: String): Map<Int, String> {
        val tableau = JSONArray(corps)
        return (0 until tableau.length()).associate { indice ->
            val commande = tableau.getJSONObject(indice)
            commande.getInt("id") to commande.getJSONObject("article").getString("nom")
        }
    }

    /** Corps de POST /utilisateurs/{id}/portefeuille/mouvements pour un transfert : retrait, montant en dollars exacts. */
    public fun convertirEnJsonRetrait(montant: Long): String =
        JSONObject().apply {
            put("type", TYPE_RETRAIT)
            put("montant", BigDecimal.valueOf(montant, 2))
        }.toString()

    /** Convertit un mouvement de l'API, ou retourne null si son type n'existe pas dans l'application. */
    private fun lireMouvement(objet: JSONObject, titresCommandes: Map<Int, String>): Mouvement? {
        val type = when (objet.getString("type")) {
            TYPE_VENTE -> TypeMouvement.VENTE
            TYPE_ACHAT -> TypeMouvement.ACHAT
            TYPE_RETRAIT -> TypeMouvement.TRANSFERT
            else -> return null
        }
        val commandeId = if (objet.isNull("commandeId")) null else objet.getInt("commandeId")

        return Mouvement(
            titre = commandeId?.let { titresCommandes[it] } ?: "",
            montant = enCents(objet.get("montant")),
            // L'API envoie 2026-12-01T15:22:10 ; l'application garde AAAA-MM-JJ.
            date = objet.getString("date").take(LONGUEUR_DATE),
            type = type
        )
    }

    /** Convertit un montant de l'API (42.5) en cents (4250) sans passer par un calcul en Double. */
    private fun enCents(valeur: Any): Long =
        BigDecimal(valeur.toString())
            .movePointRight(2)
            .setScale(0, RoundingMode.HALF_UP)
            .longValueExact()

    private const val TYPE_VENTE = "vente_creditee"
    private const val TYPE_ACHAT = "achat_debite"
    private const val TYPE_RETRAIT = "retrait"
    private const val STATUT_EN_ATTENTE = "en_attente"
    private const val LONGUEUR_DATE = 10
}