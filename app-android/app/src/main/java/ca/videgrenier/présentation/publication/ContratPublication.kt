package ca.videgrenier.présentation.publication

import ca.videgrenier.domaine.entité.OptionsPublication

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

        /** Ouvre le sélecteur de photos. */
        fun ouvrirSelecteurPhotos()

        /** Affiche un message lorsque la limite de photos est atteinte. */
        fun afficherLimitePhotos()

        /** Affiche un message lorsqu'une photo est déjà sélectionnée. */
        fun afficherPhotoDoublon()

        /** Affiche un message lorsqu'une photo est invalide. */
        fun afficherPhotoInvalide()

        /** Demande le retour au catalogue. */
        fun retournerAuCatalogue()
    }

    interface Presentateur {

        /** Initialise les options du formulaire. */
        fun demarrer()

        /** Simule la sélection d'une photo. */
        fun selectionnerPhoto(nomPhoto: String)

        /** Vérifie si de nouvelles photos peuvent être ajoutées. */
        fun demanderAjoutPhotos()

        /** Transmet la sélection de plusieurs photos au modèle. */
        fun selectionnerPhotos(photos: List<String>)

        /** Demande au modèle de supprimer une photo sélectionnée. */
        fun supprimerPhoto(photo: String)

        /** Retourne les photos sélectionnées dans le modèle. */
        fun obtenirPhotosSelectionnees(): List<String>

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