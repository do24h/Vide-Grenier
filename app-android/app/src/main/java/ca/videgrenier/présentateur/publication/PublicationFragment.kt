package ca.videgrenier.présentateur.publication

import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ca.videgrenier.R
import ca.videgrenier.modèle.OptionsPublication
import com.google.android.material.textfield.TextInputLayout

class PublicationFragment : Fragment(R.layout.fragment_publication),
    ContratPublication.Vue {

    private lateinit var presentateur: PresentateurPublication

    private val choisirPhotos = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris: List<Uri> ->

        if (uris.isNotEmpty() && ::presentateur.isInitialized && view != null) {

            val nombreAvant =
                presentateur.obtenirPhotosSelectionnees().size

            presentateur.selectionnerPhotos(
                uris.map { it.toString() }
            )

            actualiserPhotos()

            val nombreApres =
                presentateur.obtenirPhotosSelectionnees().size

            if (nombreApres - nombreAvant < uris.size) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.publication_limite_photos),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * Initialise le formulaire et les événements.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        presentateur = PresentateurPublication(this)
        presentateur.demarrer()

        view.findViewById<View>(R.id.photos).setOnClickListener {

            if (presentateur.obtenirPhotosSelectionnees().size >= 5) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.publication_max_photos),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                choisirPhotos.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }
        }

        view.findViewById<Button>(R.id.publish).setOnClickListener {

            val titre = view.findViewById<EditText>(R.id.title)
                .text.toString()

            val description = view.findViewById<EditText>(R.id.description)
                .text.toString()

            val prix = view.findViewById<EditText>(R.id.price)
                .text.toString()

            val categorie = view.findViewById<Spinner>(R.id.category)
                .selectedItem.toString()

            val taille = view.findViewById<Spinner>(R.id.size)
                .selectedItem.toString()

            val etat = view.findViewById<Spinner>(R.id.condition)
                .selectedItem.toString()

            val marque = view.findViewById<EditText>(R.id.brand)
                .text.toString()

            val genre = view.findViewById<Spinner>(R.id.gender)
                .selectedItem.toString()

            presentateur.publier(
                titre,
                description,
                prix,
                categorie,
                taille,
                etat,
                marque,
                genre
            )
        }
    }

    /**
     * Initialise les listes déroulantes.
     */
    override fun afficherOptions(options: OptionsPublication) {

        fun remplirListe(id: Int, valeurs: List<String>) {
            val spinner = requireView().findViewById<Spinner>(id)

            val adaptateur = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                valeurs
            )

            adaptateur.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spinner.adapter = adaptateur
        }

        remplirListe(
            R.id.category,
            listOf(getString(R.string.publication_categorie)) + options.categories
        )

        remplirListe(
            R.id.size,
            listOf(getString(R.string.publication_taille)) + options.tailles
        )

        remplirListe(
            R.id.condition,
            listOf(getString(R.string.publication_etat)) + options.etats
        )

        remplirListe(
            R.id.gender,
            listOf(getString(R.string.publication_genre)) + options.genres
        )
    }

    /**
     * Affiche les erreurs de validation.
     */
    override fun afficherErreur(champ: String, message: String) {

        val messageAffiche = when (message) {
            "publication_erreur_titre" ->
                getString(R.string.publication_erreur_titre)

            "publication_erreur_description" ->
                getString(R.string.publication_erreur_description)

            "publication_erreur_prix" ->
                getString(R.string.publication_erreur_prix)

            else -> return
        }

        when (champ) {
            "titre" -> requireView()
                .findViewById<TextInputLayout>(R.id.champTitre)
                .error = messageAffiche

            "description" -> requireView()
                .findViewById<TextInputLayout>(R.id.champDescription)
                .error = messageAffiche

            "prix" -> requireView()
                .findViewById<TextInputLayout>(R.id.champPrix)
                .error = messageAffiche
        }
    }

    /**
     * Efface les erreurs de validation.
     */
    override fun effacerErreurs() {
        requireView()
            .findViewById<TextInputLayout>(R.id.champTitre).error = null

        requireView()
            .findViewById<TextInputLayout>(R.id.champDescription).error = null

        requireView()
            .findViewById<TextInputLayout>(R.id.champPrix).error = null
    }

    /**
     * Actualise les photos après une sélection.
     */
    override fun afficherPhotoSelectionnee(nomPhoto: String) {
        actualiserPhotos()
    }

    /**
     * Affiche la photo principale et les vignettes.
     */
    fun actualiserPhotos() {

        val vue = view ?: return
        val photos = presentateur.obtenirPhotosSelectionnees()
        val cadrePhotos = vue.findViewById<View>(R.id.photos)

        val hauteurDp = if (photos.isEmpty()) 120 else 240

        cadrePhotos.layoutParams = cadrePhotos.layoutParams.apply {
            height = (hauteurDp * resources.displayMetrics.density).toInt()
        }

        val photoPreview =
            vue.findViewById<ImageView>(R.id.photoPreview)

        val photoPlaceholder =
            vue.findViewById<View>(R.id.photoPlaceholder)

        val photoStatus =
            vue.findViewById<TextView>(R.id.photoStatus)

        val conteneur =
            vue.findViewById<LinearLayout>(R.id.photosVignettes)

        conteneur.removeAllViews()

        if (photos.isEmpty()) {
            photoPreview.setImageDrawable(null)
            photoPreview.visibility = View.GONE
            photoPlaceholder.visibility = View.VISIBLE
            photoStatus.visibility = View.GONE
            return
        }

        photoPreview.setImageURI(Uri.parse(photos.first()))
        photoPreview.visibility = View.VISIBLE
        photoPlaceholder.visibility = View.GONE

        photoStatus.text = getString(
            R.string.publication_nombre_photos,
            photos.size
        )
        photoStatus.visibility = View.VISIBLE

        photos.forEachIndexed { index, photo ->

            val densite = resources.displayMetrics.density
            val largeur = (90 * densite).toInt()
            val hauteur = (90 * densite).toInt()

            val cadre = FrameLayout(requireContext())

            val parametresCadre = LinearLayout.LayoutParams(
                largeur,
                hauteur
            ).apply {
                marginEnd = (8 * densite).toInt()
            }

            cadre.layoutParams = parametresCadre

            val image = ImageView(requireContext()).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )

                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageURI(Uri.parse(photo))

                contentDescription = getString(
                    R.string.publication_description_photo_numero,
                    index + 1
                )
            }

            cadre.addView(image)

            val supprimer = TextView(requireContext()).apply {

                text = getString(R.string.publication_symbole_supprimer)
                textSize = 22f

                setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.color_on_primary
                    )
                )

                gravity = Gravity.CENTER

                setBackgroundColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.color_primary
                    )
                )

                contentDescription = getString(
                    R.string.publication_supprimer_photo_numero,
                    index + 1
                )

                layoutParams = FrameLayout.LayoutParams(
                    (32 * densite).toInt(),
                    (32 * densite).toInt(),
                    Gravity.TOP or Gravity.END
                )

                setOnClickListener {
                    presentateur.supprimerPhoto(photo)
                    actualiserPhotos()
                }
            }

            cadre.addView(supprimer)
            conteneur.addView(cadre)
        }
    }

    /**
     * Retourne au catalogue après la publication.
     */
    override fun retournerAuCatalogue() {
        findNavController().navigate(
            R.id.action_publish_to_catalog
        )
    }

    /**
     * Libère le Présentateur.
     */
    override fun onDestroyView() {
        if (::presentateur.isInitialized) {
            presentateur.detacherVue()
        }
        super.onDestroyView()
    }
}
