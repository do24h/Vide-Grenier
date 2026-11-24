package ca.videgrenier.présentation.profil

import ca.videgrenier.présentation.modèle.ProfilUtilisateur

/**
 * Contrat de l'écran Profil : ce que la vue affiche et les événements qu'elle signale au Présentateur.
 */
interface ContratProfil {

    interface Vue {

        /**
         * Affiche le prénom, la photo, le solde du porte-monnaie et l'état du mode vacances.
         */
        fun afficherProfil(profil: ProfilUtilisateur)

        /**
         * Affiche dans l'écran que le profil n'a pas pu être chargé.
         */
        fun afficherErreurChargement()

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
         * Ouvre les paramètres de l'application.
         */
        fun ouvrirParamètres()
    }

    interface Présentateur {

        /**
         * Réagit à l'affichage de l'écran en chargeant le profil de l'utilisateur connecté.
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
         * Réagit au toucher de la ligne Paramètres.
         */
        fun traiterSélectionParamètres()

        /**
         * Annule les tâches en cours et libère la référence à la vue.
         */
        fun détacherVue()
    }
}