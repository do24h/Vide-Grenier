package ca.videgrenier.présentation.carte

import androidx.annotation.StringRes
import ca.videgrenier.R
import ca.videgrenier.domaine.paiement.ErreurCarte

/** Donne le message à afficher pour chaque erreur de carte. */
object LibellésCarte {

    @StringRes
    public fun messageDe(erreur: ErreurCarte): Int =
        when (erreur) {
            ErreurCarte.NUMÉRO_INVALIDE -> R.string.carte_erreur_numero
            ErreurCarte.EXPIRATION_INVALIDE -> R.string.carte_erreur_expiration
            ErreurCarte.CARTE_EXPIRÉE -> R.string.carte_erreur_expiree
            ErreurCarte.CVC_INVALIDE -> R.string.carte_erreur_cvc
        }
}