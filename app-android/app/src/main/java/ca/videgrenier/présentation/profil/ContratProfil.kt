package ca.videgrenier.présentation.profil

import ca.videgrenier.présentation.modèle.ProfilUtilisateur

/**
 * Contrat de l'écran Profil : ce que la vue affiche et ce que l'utilisateur déclenche.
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
        fun ouvrirParametres()
    }

    interface Présentateur {

        /**
         * Charge le profil de l'utilisateur connecté et l'envoie à la vue.
         */
        fun chargerProfil()

        /**
         * Demande à la vue d'ouvrir l'écran Mes annonces.
         */
        fun choisirMesAnnonces()

        /**
         * Demande à la vue d'ouvrir l'écran Mon porte-monnaie.
         */
        fun choisirPorteMonnaie()

        /**
         * Demande à la vue d'ouvrir l'écran Mes ventes et achats.
         */
        fun choisirVentesAchats()

        /**
         * Demande à la vue d'ouvrir l'écran Mode vacances.
         */
        fun choisirModeVacances()

        /**
         * Demande à la vue d'ouvrir les paramètres.
         */
        fun choisirParametres()

        /**
         * Annule les tâches en cours et libère la référence à la vue.
         */
        fun détacherVue()
    }
}