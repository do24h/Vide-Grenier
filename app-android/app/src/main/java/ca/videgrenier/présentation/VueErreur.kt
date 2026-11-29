package ca.videgrenier.présentation

import androidx.annotation.StringRes

/**
 * Vue capable d'afficher le message d'une erreur du domaine.
 * Chaque contrat de vue l'hérite : les présentateurs passent le libellé donné par LibellésErreur.
 */
interface VueErreur {

    /** Affiche un message d'erreur temporaire. */
    fun afficherMessageErreur(@StringRes message: Int)
}