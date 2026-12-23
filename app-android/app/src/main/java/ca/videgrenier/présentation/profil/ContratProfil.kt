package ca.videgrenier.présentation.profil

import ca.videgrenier.présentation.VueErreur
import ca.videgrenier.présentation.modèle.ProfilUtilisateur

/**
 * Contrat de l'écran Profil : ce que la vue affiche et les événements qu'elle signale au Présentateur.
 */
interface ContratProfil {

    interface Vue : VueErreur {

        /**
         * Affiche le prénom, le solde du porte-monnaie et l'état du mode vacances.
         */
        fun afficherProfil(profil: ProfilUtilisateur)

        /**
         * Affiche la photo à partir des octets de l'image téléchargée.
         */
        fun afficherPhoto(octets: ByteArray)

        /**
         * Affiche l'initiale du prénom à la place de la photo.
         */
        fun afficherInitiale()

        /**
         * Ouvre l'écran Mes annonces.
         */
        fun ouvrirMesAnnonces()

        /**
         * Ouvre l'écran Mon porte-monnaie.
         */
        fun ouvrirPorteMonnaie()

        /**
         * Ouvre l'écran Mes ventes et achats.
         */
        fun ouvrirVentesAchats()

        /**
         * Ouvre l'écran Mode vacances.
         */
        fun ouvrirModeVacances()

        /**
         * Ouvre la fenêtre de partage du téléphone.
         */
        fun ouvrirFenêtrePartage()

        /**
         * Ferme l'écran et revient à l'écran précédent.
         */
        fun fermerÉcran()
    }

    interface Présentateur {

        /**
         * Réagit à l'affichage de l'écran en chargeant le profil de l'utilisateur connecté, puis sa photo.
         */
        fun traiterDémarrage()

        /**
         * Réagit au toucher de la carte de l'utilisateur.
         */
        fun traiterSélectionMesAnnonces()

        /**
         * Réagit au toucher de la ligne Mon porte-monnaie.
         */
        fun traiterSélectionPorteMonnaie()

        /**
         * Réagit au toucher de la ligne Mes ventes et achats.
         */
        fun traiterSélectionVentesAchats()

        /**
         * Réagit au toucher de la ligne Mode vacances.
         */
        fun traiterSélectionModeVacances()

        /**
         * Traite la demande d'invitation d'un ami.
         */
        fun inviterUnAmi()

        /**
         * Réagit au toucher de la flèche retour.
         */
        fun traiterRetour()

        /**
         * Annule les tâches en cours et libère la référence à la vue.
         */
        fun détacherVue()
    }
}