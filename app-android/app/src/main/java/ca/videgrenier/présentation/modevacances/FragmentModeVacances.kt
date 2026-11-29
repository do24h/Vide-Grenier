package ca.videgrenier.présentation.modevacances

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentModeVacancesBinding
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances

class FragmentModeVacances : Fragment(R.layout.fragment_mode_vacances), ContratModeVacances.Vue {
    private var liaison: FragmentModeVacancesBinding? = null
    private var présentateur: ContratModeVacances.Présentateur? = null
    private var actualisationÉtat = false
    private var étatChargé = false

    /** Prépare l'interrupteur et transmet les événements au présentateur injecté. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val liaisonCréée = FragmentModeVacancesBinding.bind(view)
        liaison = liaisonCréée
        val présentateurCréé = FabriqueDépendances.créerPrésentateurModeVacances(this)
        présentateur = présentateurCréé
        liaisonCréée.retourModeVacances.setOnClickListener { findNavController().navigateUp() }
        liaisonCréée.interrupteurModeVacances.setOnCheckedChangeListener { _, estCoché ->
            if (!actualisationÉtat) présentateurCréé.traiterModificationÉtat(estCoché)
        }
        présentateurCréé.traiterDémarrage()
    }

    /** Met à jour l'interrupteur sans déclencher une nouvelle sauvegarde. */
    override fun afficherÉtat(estActivé: Boolean) {
        étatChargé = true
        actualisationÉtat = true
        try {
            liaison?.interrupteurModeVacances?.isChecked = estActivé
            liaison?.etatModeVacances?.setText(if (estActivé) R.string.mode_vacances_active else R.string.mode_vacances_desactive)
            liaison?.erreurModeVacances?.visibility = View.GONE
        } finally {
            actualisationÉtat = false
        }
    }

    /** Bloque les changements pendant l'accès aux données et avant la première lecture réussie. */
    override fun afficherChargement(enCours: Boolean) {
        liaison?.interrupteurModeVacances?.isEnabled = !enCours && étatChargé
        liaison?.progressionModeVacances?.visibility = if (enCours) View.VISIBLE else View.GONE
    }

    /** Affiche une erreur directement dans l'écran. */
    override fun afficherErreur() {
        liaison?.erreurModeVacances?.visibility = View.VISIBLE
    }

    /** Annule les opérations et libère la liaison. */
    override fun onDestroyView() {
        présentateur?.détacherVue()
        présentateur = null
        liaison = null
        étatChargé = false
        super.onDestroyView()
    }
}
