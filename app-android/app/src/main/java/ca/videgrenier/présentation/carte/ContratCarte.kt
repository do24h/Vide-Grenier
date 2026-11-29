package ca.videgrenier.présentation.carte

import androidx.annotation.StringRes
import ca.videgrenier.présentation.VueErreur

/**
 * Contrat de l'écran de saisie d'une carte bancaire simulée.
 */
interface ContratCarte {

    interface Vue : VueErreur {

        /** Affiche l'erreur du numéro sous son champ, ou l'efface si null. */
        fun afficherErreurNuméro(@StringRes message: Int?)

        /** Affiche l'erreur de l'expiration sous son champ, ou l'efface si null. */
        fun afficherErreurExpiration(@StringRes message: Int?)

        /** Affiche l'erreur du CVC sous son champ, ou l'efface si null. */
        fun afficherErreurCvc(@StringRes message: Int?)

        /** Active le bouton « Payer » seulement si la carte est valide. */
        fun activerBoutonPayer(actif: Boolean)

        /** Confirme le paiement simulé ; seuls les 4 derniers chiffres sont transmis. */
        fun afficherCarteAcceptée(quatreDerniersChiffres: String)
    }

    interface Présentateur {

        /** Met à jour le bouton « Payer » pendant la saisie. */
        fun traiterSaisieCarte(numéro: String, expiration: String, cvc: String)

        /** Affiche l'erreur du champ que l'utilisatrice vient de quitter. */
        fun traiterFinSaisieChamp(champ: ChampCarte, numéro: String, expiration: String, cvc: String)

        /** Valide la carte et confirme le paiement simulé, ou affiche toutes les erreurs. */
        fun traiterPaiementCarte(numéro: String, expiration: String, cvc: String)

        /** Libère la référence à la vue. */
        fun détacherVue()
    }
}