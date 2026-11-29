package ca.videgrenier.présentation

import androidx.annotation.StringRes
import ca.videgrenier.R
import ca.videgrenier.domaine.erreur.ErreurDonnées

/**
 * Donne le message à afficher pour chaque erreur du domaine.
 * Les présentateurs passent ce libellé à leur vue : le message de l'API n'est jamais affiché.
 */
object LibellésErreur {

    @StringRes
    public fun messageDe(erreur: ErreurDonnées): Int =
        when (erreur) {
            is ErreurDonnées.ServeurInaccessible -> R.string.erreur_serveur_inaccessible
            is ErreurDonnées.NonAuthentifié -> R.string.erreur_non_authentifie
            is ErreurDonnées.Introuvable -> R.string.erreur_introuvable
            is ErreurDonnées.DonnéeInvalide -> R.string.erreur_donnee_invalide
            is ErreurDonnées.Conflit -> R.string.erreur_conflit
            is ErreurDonnées.Imprévue -> R.string.erreur_imprevue
        }
}