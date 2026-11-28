package ca.videgrenier.présentation.panier

import android.content.Context
import ca.videgrenier.R
import java.text.NumberFormat

object FormateurPrixPanier {

    /** Formate un montant avec deux décimales et la ressource monétaire de la langue active. */
    fun formaterPrix(contexte: Context, montant: Double): String {
        val langue = contexte.resources.configuration.locales[0]
        val formatNombre = NumberFormat.getNumberInstance(langue).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return contexte.getString(R.string.format_prix_article, formatNombre.format(montant))
    }
}