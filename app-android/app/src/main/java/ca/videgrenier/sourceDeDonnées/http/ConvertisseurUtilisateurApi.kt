package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Utilisateur
import org.json.JSONException
import org.json.JSONObject

/**
 * Convertit le profil JSON de l'API en utilisateur du domaine.
 */
object ConvertisseurUtilisateurApi {

    /**
     * Lit le prénom et la photo de l'utilisateur et conserve
     * la valeur du mode vacances fournie par la source locale.
     */
    public fun lireUtilisateur(
        corps: String,
        modeVacances: Boolean
    ): Utilisateur {
        val objet = JSONObject(corps)

        val prénom = objet.get("prenom") as? String
            ?: throw JSONException("Prénom invalide")

        val photo = if (objet.isNull("photo")) {
            null
        } else {
            objet.get("photo") as? String
                ?: throw JSONException("Photo invalide")
        }

        return Utilisateur(
            prénom = prénom,
            photo = photo,
            modeVacances = modeVacances
        )
    }
}