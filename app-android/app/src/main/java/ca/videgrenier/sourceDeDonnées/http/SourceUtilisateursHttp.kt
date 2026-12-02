package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Utilisateur
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.sourceDeDonnées.SourceUtilisateurs
import org.json.JSONException

/**
 * Source de l'utilisateur connecté branchée sur l'API Vide Grenier.
 * Le mode vacances reste enregistré dans la source locale.
 */
class SourceUtilisateursHttp(
    private val client: ClientHttp,
    private val sourceLocale: SourceUtilisateurs,
    private val identifiantUtilisateur: Int = UTILISATEUR_COURANT
) : SourceUtilisateurs {

    /** Retourne le profil de l'API et le mode vacances enregistré localement. */
    public override suspend fun obtenirUtilisateurConnecté(): Utilisateur {
        val corps = client.get("/utilisateurs/$identifiantUtilisateur")
        val modeVacances = sourceLocale.obtenirUtilisateurConnecté().modeVacances

        return try {
            ConvertisseurUtilisateurApi.lireUtilisateur(corps, modeVacances)
        } catch (exception: JSONException) {
            throw ErreurDonnées.Imprévue()
        }
    }

    /** Enregistre le mode vacances dans la source locale. */
    public override suspend fun modifierModeVacances(estActivé: Boolean) {
        sourceLocale.modifierModeVacances(estActivé)
    }

    private companion object {
        const val UTILISATEUR_COURANT = 1
    }
}