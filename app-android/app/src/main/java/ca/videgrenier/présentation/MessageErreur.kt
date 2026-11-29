package ca.videgrenier.présentation

import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar

/**
 * Affiche un message d'erreur en bas de l'écran pendant quelques secondes.
 * Ne fait rien si la vue du fragment n'existe plus.
 */
fun Fragment.afficherSnackbarErreur(@StringRes message: Int) {
    val racine = view ?: return
    Snackbar.make(racine, message, Snackbar.LENGTH_LONG).show()
}