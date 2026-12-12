package ca.videgrenier.présentation.profil

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.navigation.fragment.findNavController
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import ca.videgrenier.R
import ca.videgrenier.présentation.FormateurMontant
import ca.videgrenier.databinding.FragmentProfilBinding
import ca.videgrenier.présentation.modèle.ProfilUtilisateur
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Écran Profil : affiche ce que le Présentateur demande et lui transmet les choix de l'utilisateur.
 */
class FragmentProfil : Fragment(R.layout.fragment_profil), ContratProfil.Vue {

    private var liaison: FragmentProfilBinding? = null
    private var présentateur: ContratProfil.Présentateur? = null
    private val clientPhotos = OkHttpClient()
    private var chargementPhoto: Job? = null
    private var appelPhoto: Call? = null

    /** Crée le Présentateur, branche les lignes du profil et charge le profil. */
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
        liaisonCreee.boutonRetour.setOnClickListener { présentateurCréé.traiterRetour() }
    }

    /** Affiche le prénom, la photo ou l'initiale, le solde et l'état du mode vacances. */
    public override fun afficherProfil(profil: ProfilUtilisateur) {
        val liaisonActuelle = liaison ?: return
        val langue = resources.configuration.locales[0]
        with(liaisonActuelle) {
            texteErreurProfil.visibility = View.GONE
            contenuProfil.visibility = View.VISIBLE
            prenomProfil.text = profil.prénom
            initialeProfil.text = profil.prénom.take(1).uppercase(langue)
            photoProfil.contentDescription = getString(R.string.profil_description_photo, profil.prénom)
            soldeProfil.text = getString(R.string.profil_solde, FormateurMontant.formater(profil.solde, langue))
            etatModeVacances.text = getString(
                if (profil.modeVacances) R.string.profil_mode_vacances_active
                else R.string.profil_mode_vacances_desactive
            )
        }
        afficherPhoto(profil.photo)
    }

    /** Charge la photo en arrière-plan et conserve l'initiale si elle est indisponible. */
    public fun afficherPhoto(photo: String?) {
        annulerChargementPhoto()
        val liaisonActuelle = liaison ?: return
        liaisonActuelle.photoProfil.setImageDrawable(null)
        liaisonActuelle.photoProfil.visibility = View.GONE
        liaisonActuelle.initialeProfil.visibility = View.VISIBLE
        if (photo.isNullOrBlank()) return
        val résolveur = requireContext().contentResolver
        chargementPhoto = viewLifecycleOwner.lifecycleScope.launch {
            try {
                val uri = Uri.parse(photo)
                val appel = if (uri.scheme.equals("http", ignoreCase = true) ||
                    uri.scheme.equals("https", ignoreCase = true)) {
                    clientPhotos.newCall(Request.Builder().url(photo).build())
                } else null
                appelPhoto = appel
                val image = withContext(Dispatchers.IO) {
                    if (appel != null) {
                        appel.execute().use { réponse ->
                            if (réponse.isSuccessful) {
                                réponse.body?.byteStream()?.use { flux -> BitmapFactory.decodeStream(flux) }
                            } else null
                        }
                    } else {
                        résolveur.openInputStream(uri)?.use { flux -> BitmapFactory.decodeStream(flux) }
                    }
                }
                if (image != null && liaison === liaisonActuelle) {
                    liaisonActuelle.photoProfil.setImageBitmap(image)
                    liaisonActuelle.photoProfil.visibility = View.VISIBLE
                    liaisonActuelle.initialeProfil.visibility = View.GONE
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (liaison === liaisonActuelle) {
                    liaisonActuelle.photoProfil.visibility = View.GONE
                    liaisonActuelle.initialeProfil.visibility = View.VISIBLE
                }
            }
        }
    }

    /** Annule la tâche et la requête HTTP de chargement de la photo. */
    public fun annulerChargementPhoto() {
        chargementPhoto?.cancel()
        appelPhoto?.cancel()
        chargementPhoto = null
        appelPhoto = null
    }

    /** Cache le contenu et affiche que le profil n'a pas pu être chargé. */
    public override fun afficherMessageErreur(message: Int) {
        annulerChargementPhoto()
        liaison?.apply {
            contenuProfil.visibility = View.GONE
            texteErreurProfil.setText(message)
            texteErreurProfil.visibility = View.VISIBLE
        }
    }

    /** Ouvre l'écran Mes annonces depuis la carte de l'utilisateur. */
    public override fun ouvrirMesAnnonces() {
        findNavController().navigate(R.id.action_profil_to_annonces)
    }

    /** Ouvre l'écran Mon porte-monnaie. */
    public override fun ouvrirPorteMonnaie() {
        findNavController().navigate(R.id.action_profil_to_porte_monnaie)
    }

    /** Ouvre l'écran Mes ventes et achats depuis le profil. */
    public override fun ouvrirVentesAchats() {
        findNavController().navigate(R.id.commandesFragment)
    }

    /** Ouvre le réglage du mode vacances. */
    public override fun ouvrirModeVacances() {
        findNavController().navigate(R.id.modeVacancesFragment)
    }

    /** Ouvre la fenêtre de partage avec le message d'invitation. */
    public override fun ouvrirFenêtrePartage() {
        val intention = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, getString(R.string.profil_invitation_message))
        }
        startActivity(Intent.createChooser(intention, null))
    }

    /** Revient à l'écran précédent. */
    public override fun fermerÉcran() {
        findNavController().navigateUp()
    }

    /** Libère le Présentateur et la liaison avec la vue. */
    public override fun onDestroyView() {
        annulerChargementPhoto()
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
