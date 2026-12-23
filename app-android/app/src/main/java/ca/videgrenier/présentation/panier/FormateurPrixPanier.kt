package ca.videgrenier.présentation.panier

import android.content.Context
import ca.videgrenier.R
import ca.videgrenier.présentation.FormateurMontant

object FormateurPrixPanier {

    /** Formate un montant en cents avec la ressource monétaire de la langue active. */
    fun formaterPrix(contexte: Context, montant: Long): String =
        contexte.getString(
            R.string.format_prix_article,
            FormateurMontant.formater(montant, contexte.resources.configuration.locales[0])
        )
}