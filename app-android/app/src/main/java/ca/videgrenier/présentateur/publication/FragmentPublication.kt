package ca.videgrenier.présentateur.publication

import androidx.fragment.app.Fragment
import ca.videgrenier.R
import ca.videgrenier.modèle.OptionsPublication

class FragmentPublication : Fragment(R.layout.fragment_publication),
    ContratPublication.Vue {

    override fun afficherOptions(options: OptionsPublication) {
    }

    override fun afficherErreur(champ: String, message: String) {
    }

    override fun effacerErreurs() {
    }

    override fun afficherPhotoSelectionnee(nomPhoto: String) {
    }

    override fun retournerAuCatalogue() {
    }
}
