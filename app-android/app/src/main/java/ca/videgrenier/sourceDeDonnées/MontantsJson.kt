package ca.videgrenier.sourceDeDonnées

import org.json.JSONObject
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Lecture des montants en cents dans le fichier local.
 * Les anciens fichiers enregistraient des dollars en Double sous une autre clé : ils sont convertis sans perte.
 */
object MontantsJson {

    /** Lit le montant en cents, ou convertit l'ancienne valeur en dollars ; null si aucune des deux n'existe. */
    public fun lireCents(objet: JSONObject, cléCents: String, ancienneClé: String): Long? =
        when {
            objet.has(cléCents) && !objet.isNull(cléCents) -> objet.getLong(cléCents)
            objet.has(ancienneClé) && !objet.isNull(ancienneClé) ->
                BigDecimal(objet.getString(ancienneClé))
                    .movePointRight(2)
                    .setScale(0, RoundingMode.HALF_UP)
                    .longValueExact()
            else -> null
        }
}