package ca.videgrenier.présentation.profil

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentProfilBinding
import ca.videgrenier.présentation.modèle.ProfilUtilisateur
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import android.content.Intent
import android.os.Build
import android.provider.Settings
import java.text.NumberFormat

/**
 * Écran Profil : affiche ce que le Présentateur demande et lui transmet les choix de l'utilisateur.
 */
class FragmentProfil : Fragment(R.layout.fragment_profil), ContratProfil.Vue {

    private var liaison: FragmentProfilBinding? = null
    private var presentateur: ContratProfil.Presentateur? = null

    /**
     * Crée le Présentateur, branche les lignes du profil et charge le profil.
     */
    public override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val liaisonCreee = FragmentProfilBinding.bind(view)
        val presentateurCree = FabriqueDépendances.créerPrésentateurProfil(this)

        liaison = liaisonCreee
        presentateur = presentateurCree

        liaisonCreee.boutonRetour.setOnClickListener { findNavController().popBackStack() }
        liaisonCreee.carteUtilisateur.setOnClickListener { presentateurCree.choisirMesAnnonces() }
        liaisonCreee.lignePorteMonnaie.setOnClickListener { presentateurCree.choisirPorteMonnaie() }
        liaisonCreee.ligneVentesAchats.setOnClickListener { presentateurCree.choisirVentesAchats() }
        liaisonCreee.ligneModeVacances.setOnClickListener { presentateurCree.choisirModeVacances() }
        liaisonCreee.ligneParametres.setOnClickListener { presentateurCree.choisirParametres() }

        presentateurCree.chargerProfil()
    }

    /**
     * Affiche le prénom, la photo ou l'initiale, le solde, l'état du mode vacances et la langue.
     */
    public override fun afficherProfil(profil: ProfilUtilisateur) {
        val liaisonActuelle = liaison ?: return
        val langue = resources.configuration.locales[0]

        with(liaisonActuelle) {
            texteErreurProfil.visibility = View.GONE
            contenuProfil.visibility = View.VISIBLE

            prenomProfil.text = profil.prenom
            initialeProfil.text = profil.prenom.take(1).uppercase(langue)
            photoProfil.contentDescription = getString(R.string.profil_description_photo, profil.prenom)

            if (profil.photo.isNullOrBlank()) {
                photoProfil.visibility = View.GONE
                initialeProfil.visibility = View.VISIBLE
            } else {
                photoProfil.setImageURI(Uri.parse(profil.photo))
                photoProfil.visibility = View.VISIBLE
                initialeProfil.visibility = View.GONE
            }

            val formatNombre = NumberFormat.getNumberInstance(langue).apply {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }
            soldeProfil.text = getString(R.string.profil_solde, formatNombre.format(profil.solde))

            etatModeVacances.text = getString(
                if (profil.modeVacances) {
                    R.string.profil_mode_vacances_active
                } else {
                    R.string.profil_mode_vacances_desactive
                }
            )

            langueProfil.text = getString(
                R.string.profil_langue,
                langue.getDisplayLanguage(langue).replaceFirstChar { it.uppercase(langue) }
            )
        }
    }

    /**
     * Cache le contenu et affiche que le profil n'a pas pu être chargé.
     */
    public override fun afficherErreurChargement() {
        liaison?.apply {
            contenuProfil.visibility = View.GONE
            texteErreurProfil.visibility = View.VISIBLE
        }
    }

    /**
     * Ouvrira l'écran Mes annonces ; la destination est ajoutée par la tâche de navigation.
     */
    public override fun ouvrirMesAnnonces() = Unit

    /**
     * Ouvrira l'écran Mon porte-monnaie ; la destination est ajoutée par la tâche de navigation.
     */
    public override fun ouvrirPorteMonnaie() = Unit

    /**
     * Ouvrira l'écran Mes ventes et achats ; la destination est ajoutée par la tâche de navigation.
     */
    public override fun ouvrirVentesAchats() = Unit

    /**
     * Ouvrira l'écran Mode vacances ; la destination est ajoutée par la tâche de navigation.
     */
    public override fun ouvrirModeVacances() = Unit

    /**
     * Ouvre le réglage de langue de l'application dans Android, ou le réglage de langue du téléphone avant Android 13.
     */
    public override fun ouvrirParametres() {
        val intention = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Intent(
                Settings.ACTION_APP_LOCALE_SETTINGS,
                Uri.fromParts("package", requireContext().packageName, null)
            )
        } else {
            Intent(Settings.ACTION_LOCALE_SETTINGS)
        }
        startActivity(intention)
    }
    /**
     * Libère le Présentateur et la liaison avec la vue.
     */
    public override fun onDestroyView() {
        presentateur?.detacherVue()
        presentateur = null
        liaison = null
        super.onDestroyView()
    }
}