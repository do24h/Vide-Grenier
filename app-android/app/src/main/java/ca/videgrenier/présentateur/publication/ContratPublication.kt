package ca.videgrenier.présentateur.publication

import ca.videgrenier.modèle.OptionsPublication

interface ContratPublication {

    interface Vue {

        /** Affiche les options du formulaire. */
        fun afficherOptions(options: OptionsPublication)

        /** Affiche une erreur sur le champ concerné. */
        fun afficherErreur(champ: String, message: String)

        /** Efface les erreurs du formulaire. */
        fun effacerErreurs()

        /** Affiche la photo sélectionnée. */
        fun afficherPhotoSelectionnee(nomPhoto: String)

        /** Demande le retour au catalogue. */
        fun retournerAuCatalogue()
    }

    interface Presentateur {

        /** Initialise les options du formulaire. */
        fun demarrer()

        /** Simule la sélection d'une photo. */
        fun selectionnerPhoto(nomPhoto: String)

        /** Valide les données et publie l'article. */
        fun publier(
            titre: String,
            description: String,
            prix: String,
            categorie: String,
            taille: String,
            etat: String,
            marque: String,
            genre: String
        )

        /** Libère la référence à la vue. */
        fun detacherVue()
    }
}
