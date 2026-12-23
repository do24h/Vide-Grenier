package ca.videgrenier.présentation.publication

import ca.videgrenier.domaine.entité.BrouillonPublication
import ca.videgrenier.présentation.modèle.OptionsPublication

interface ContratPublication {

    interface Vue {

        /** Affiche les options du formulaire. */
        fun afficherOptions(options: OptionsPublication)

        /** Restaure les informations du brouillon dans le formulaire. */
        fun afficherBrouillon(brouillon: BrouillonPublication)

        /** Affiche une erreur sur le champ concerné. */
        fun afficherErreur(champ: String, message: String)

        /** Efface les erreurs du formulaire. */
        fun effacerErreurs()

        /** Affiche les photos sélectionnées. */
        fun afficherPhotosSélectionnées(photos: List<String>)

        /** Libère le fichier temporaire d’une photo capturée refusée. */
        fun supprimerPhotoCapturéeRefusée(photo: String)

        /** Ouvre le sélecteur de photos. */
        fun ouvrirSélecteurPhotos()

        /** Affiche un message lorsque la limite de photos est atteinte. */
        fun afficherLimitePhotos()

        /** Affiche un message lorsqu'une photo est déjà sélectionnée. */
        fun afficherPhotoDoublon()

        /** Affiche un message lorsqu'une photo est invalide. */
        fun afficherPhotoInvalide()

        /** Demande le retour au catalogue. */
        fun retournerAuCatalogue()
    }

    interface Présentateur {

        /** Initialise les options du formulaire. */
        fun traiterDémarrage()

        /** Traite la sélection d'une photo. */
        fun traiterSélectionPhoto(nomPhoto: String)

        /** Vérifie si de nouvelles photos peuvent être ajoutées. */
        fun traiterDemandeAjoutPhotos()

        /** Transmet la sélection de plusieurs photos au modèle. */
        fun traiterSélectionPhotos(photos: List<String>)

        /** Demande au modèle de supprimer une photo sélectionnée. */
        fun traiterRetraitPhoto(photo: String)

        /** Sauvegarde le formulaire en cours avant de quitter l'écran. */
        fun traiterSauvegardeBrouillon(
            titre: String,
            description: String,
            prix: String,
            positionCatégorie: Int,
            positionTaille: Int,
            positionÉtat: Int,
            marque: String,
            positionGenre: Int
        )

        /** Valide les données et publie l'article ; chaque position vaut -1 si rien n'a été choisi. */
        fun traiterPublication(
            titre: String,
            description: String,
            prix: String,
            positionCatégorie: Int,
            positionTaille: Int,
            positionÉtat: Int,
            marque: String,
            positionGenre: Int
        )

        /** Libère la référence à la vue. */
        fun traiterDestructionVue()
    }
}