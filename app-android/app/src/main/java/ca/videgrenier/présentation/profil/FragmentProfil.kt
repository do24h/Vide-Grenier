package ca.videgrenier.présentation.profil

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.navigation.fragment.findNavController
import androidx.fragment.app.Fragment
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentProfilBinding
import ca.videgrenier.présentation.modèle.ProfilUtilisateur
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import java.text.NumberFormat
import android.content.Intent

/**
 * Écran Profil : affiche ce que le Présentateur demande et lui transmet les choix de l'utilisateur.
 */
class FragmentProfil : Fragment(R.layout.fragment_profil), ContratProfil.Vue {

    private var liaison: FragmentProfilBinding? = null
    private var présentateur: ContratProfil.Présentateur? = null

    /**
     * Crée le Présentateur, branche les lignes du profil et charge le profil.
     */
    public override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val liaisonCreee = FragmentProfilBinding.bind(view)
        val présentateurCréé = FabriqueDépendances.créerPrésentateurProfil(this)

        liaison = liaisonCreee
        présentateur = présentateurCréé

        liaisonCreee.carteUtilisateur.setOnClickListener { présentateurCréé.traiterSélectionMesAnnonces() }
        liaisonCreee.lignePorteMonnaie.setOnClickListener { présentateurCréé.traiterSélectionPorteMonnaie() }
        liaisonCreee.ligneVentesAchats.setOnClickListener { présentateurCréé.traiterSélectionVentesAchats() }
        liaisonCreee.ligneModeVacances.setOnClickListener { présentateurCréé.traiterSélectionModeVacances() }
        liaisonCreee.boutonInviterAmi.setOnClickListener { présentateurCréé.inviterUnAmi() }
    }

    /**
     * Affiche le prénom, la photo ou l'initiale, le solde et l'état du mode vacances.
     */
    public override fun afficherProfil(profil: ProfilUtilisateur) {
        val liaisonActuelle = liaison ?: return
        val langue = resources.configuration.locales[0]

        with(liaisonActuelle) {
            texteErreurProfil.visibility = View.GONE
            contenuProfil.visibility = View.VISIBLE

            prenomProfil.text = profil.prénom
            initialeProfil.text = profil.prénom.take(1).uppercase(langue)
            photoProfil.contentDescription = getString(R.string.profil_description_photo, profil.prénom)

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
     * Ouvre l'écran Mes annonces depuis la carte de l'utilisateur.
     */
    public override fun ouvrirMesAnnonces() {
        findNavController().navigate(R.id.action_profil_to_annonces)
    }

    /**
     * Ouvre l'écran Mon porte-monnaie.
     */
    public override fun ouvrirPorteMonnaie() {
        findNavController().navigate(R.id.action_profil_to_porte_monnaie)
    }

    /**
     * Ouvre l'écran Mes ventes et achats depuis le profil.
     */
    public override fun ouvrirVentesAchats() {
        findNavController().navigate(R.id.commandesFragment)
    }

    /**
     * Ouvre le réglage du mode vacances.
     */
    public override fun ouvrirModeVacances() {
        findNavController().navigate(R.id.modeVacancesFragment)
    }

    /**
     * Ouvre la fenêtre de partage avec le message d'invitation.
     */
    public override fun ouvrirFenêtrePartage() {
        val intention = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, getString(R.string.profil_invitation_message))
        }

        startActivity(Intent.createChooser(intention, null))
    }

    /**
     * Libère le Présentateur et la liaison avec la vue.
     */
    public override fun onDestroyView() {
        présentateur?.détacherVue()
        présentateur = null
        liaison = null
        super.onDestroyView()
    }

    /** Recharge le profil au retour du réglage Mode vacances. */
    public override fun onResume() {
        super.onResume()
        présentateur?.traiterDémarrage()
    }
}