package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.TypeMouvement
import org.json.JSONException
import org.json.JSONObject

object ConvertisseurMouvementJson {

    /** Convertit un mouvement en objet JSON. */
    public fun convertirEnJson(mouvement: Mouvement): JSONObject {
        return JSONObject().apply {
            put("titre", mouvement.titre)
            put("montantCents", mouvement.montant)
            put("date", mouvement.date)
            put("type", mouvement.type.name)
        }
    }

    /** Reconstruit un mouvement à partir d'un objet JSON. */
    public fun convertirEnMouvement(objetJson: JSONObject): Mouvement {
        return Mouvement(
            titre = objetJson.getString("titre"),
            montant = MontantsJson.lireCents(objetJson, "montantCents", "montant")
                ?: throw JSONException("Montant manquant"),
            date = objetJson.getString("date"),
            type = ConvertisseurArticleJson.lireValeur<TypeMouvement>(objetJson.getString("type"))
        )
    }
}