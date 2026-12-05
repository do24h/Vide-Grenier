package ca.videgrenier.sourceDeDonnées

import org.json.JSONObject

/**
 * Lecture des montants en cents dans le fichier local.
 */
object MontantsJson {

    /** Lit le montant en cents ; null si la clé est absente ou si sa valeur est nulle. */
    public fun lireCents(objet: JSONObject, cléCents: String): Long? =
        if (objet.has(cléCents) && !objet.isNull(cléCents)) {
            objet.getLong(cléCents)
        } else {
            null
        }
}