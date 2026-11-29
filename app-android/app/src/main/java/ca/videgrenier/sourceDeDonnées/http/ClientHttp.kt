package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.erreur.ErreurDonnées
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException

/**
 * Client HTTP commun à toutes les sources HTTP.
 * Il envoie les requêtes à l'API et rend le corps de la réponse en texte.
 * Il ne change pas de fil d'exécution : ce sont les présentateurs qui le choisissent.
 * Il ne sort jamais de la couche des données.
 */
class ClientHttp(
    private val urlBase: String,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(DÉLAI_SECONDES, TimeUnit.SECONDS)
        .readTimeout(DÉLAI_SECONDES, TimeUnit.SECONDS)
        .build()
) {

    /** Envoie GET à ce chemin (ex. « /articles ») et rend le corps de la réponse. */
    public fun get(chemin: String): String =
        exécuter(Request.Builder().url(construireUrl(chemin)).get())

    /** Envoie POST avec un corps JSON et rend le corps de la réponse. */
    public fun post(chemin: String, corpsJson: String): String =
        exécuter(Request.Builder().url(construireUrl(chemin)).post(corpsJson.toRequestBody(TYPE_JSON)))

    /** Envoie PATCH avec un corps JSON et rend le corps de la réponse. */
    public fun patch(chemin: String, corpsJson: String): String =
        exécuter(Request.Builder().url(construireUrl(chemin)).patch(corpsJson.toRequestBody(TYPE_JSON)))

    /** Envoie DELETE à ce chemin et rend le corps de la réponse (souvent vide). */
    public fun delete(chemin: String): String =
        exécuter(Request.Builder().url(construireUrl(chemin)).delete())

    /** Colle le chemin à l'adresse de l'API, sans doubler la barre oblique. */
    private fun construireUrl(chemin: String): String =
        urlBase.trimEnd('/') + "/" + chemin.trimStart('/')

    /**
     * Exécute la requête et rend le corps de la réponse si elle a réussi.
     * Une panne réseau ou un code d'erreur de l'API devient une ErreurDonnées :
     * aucune exception d'OkHttp ne sort du client.
     */
    private fun exécuter(requête: Request.Builder): String {
        try {
            client.newCall(requête.build()).execute().use { réponse ->
                val corps = réponse.body?.string().orEmpty()

                if (!réponse.isSuccessful) {
                    throw convertirErreur(réponse.code, lireMessage(corps))
                }

                return corps
            }
        } catch (exception: IOException) {
            throw ErreurDonnées.ServeurInaccessible()
        }
    }

    /** Associe un code HTTP de l'API à l'erreur du domaine correspondante. */
    private fun convertirErreur(code: Int, message: String?): ErreurDonnées =
        when (code) {
            400, 422 -> ErreurDonnées.DonnéeInvalide(message)
            401, 403 -> ErreurDonnées.NonAuthentifié()
            404 -> ErreurDonnées.Introuvable(message)
            409 -> ErreurDonnées.Conflit(message)
            else -> ErreurDonnées.Imprévue()
        }

    /** Lit le champ « message » d'une erreur de l'API ({code, message}), s'il existe. */
    private fun lireMessage(corps: String): String? =
        try {
            JSONObject(corps).optString("message").ifBlank { null }
        } catch (exception: JSONException) {
            null
        }

    private companion object {
        const val DÉLAI_SECONDES = 10L
        val TYPE_JSON = "application/json; charset=utf-8".toMediaType()
    }
}