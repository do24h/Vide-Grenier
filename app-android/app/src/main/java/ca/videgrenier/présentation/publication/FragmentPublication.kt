package ca.videgrenier.présentation.publication

import android.content.res.ColorStateList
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
import ca.videgrenier.présentation.modèle.ModèlePublicationStandard
import ca.videgrenier.domaine.entité.OptionsPublication
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import com.google.android.material.textfield.TextInputLayout
import android.content.Intent

class FragmentPublication : Fragment(R.layout.fragment_publication),
    ContratPublication.Vue {

    private lateinit var presentateur: PresentateurPublication
    private lateinit var couleurNormaleEtatPhotos: ColorStateList

    private val choisirPhotos = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty() && ::presentateur.isInitialized && view != null) {
            val photosAccessibles = uris.filter { uri ->
                try {
                    requireContext().contentResolver
                        .takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    true
                } catch (exception: SecurityException) {
                    afficherPhotoInvalide()
                    false
                }
            }

            if (photosAccessibles.isNotEmpty()) {
                presentateur.selectionnerPhotos(
                    photosAccessibles.map { it.toString() }
                )
                actualiserPhotos()
            }
        }
    }

    /**
     * Initialise le formulaire et les événements.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        couleurNormaleEtatPhotos = view
            .findViewById<TextView>(R.id.etatPhotos)
            .textColors

        val modèlePublication = ModèlePublicationStandard(
            FabriqueDépendances.sourceDonnees
        )

        presentateur = PresentateurPublication(
            this,
            modèlePublication
        )

        presentateur.demarrer()

        view.findViewById<View>(R.id.photos).setOnClickListener {
            presentateur.demanderAjoutPhotos()
        }

        view.findViewById<Button>(R.id.boutonPublier).setOnClickListener {
            val titre = view.findViewById<EditText>(R.id.titre)
                .text.toString()

            val description = view.findViewById<EditText>(R.id.description)
                .text.toString()

            val prix = view.findViewById<EditText>(R.id.prix)
                .text.toString()

            val categorie = view.findViewById<Spinner>(R.id.categorie)
                .selectedItem.toString()

            val taille = view.findViewById<Spinner>(R.id.taille)
                .selectedItem.toString()

            val etat = view.findViewById<Spinner>(R.id.etat)
                .selectedItem.toString()

            val marque = view.findViewById<EditText>(R.id.marque)
                .text.toString()

            val genre = view.findViewById<Spinner>(R.id.genre)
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
     * Ouvre le sélecteur de photos.
     */
    override fun ouvrirSelecteurPhotos() {
        choisirPhotos.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }

    /**
     * Affiche un message lorsque la limite de photos est atteinte.
     */
    override fun afficherLimitePhotos() {
        Toast.makeText(
            requireContext(),
            getString(R.string.publication_max_photos),
            Toast.LENGTH_SHORT
        ).show()
    }

    /**
     * Affiche un message lorsqu'une photo est déjà sélectionnée.
     */
    override fun afficherPhotoDoublon() {
        Toast.makeText(
            requireContext(),
            getString(R.string.publication_photo_doublon),
            Toast.LENGTH_SHORT
        ).show()
    }

    /**
     * Affiche un message lorsqu'une photo est invalide.
     */
    override fun afficherPhotoInvalide() {
        Toast.makeText(
            requireContext(),
            getString(R.string.publication_photo_invalide),
            Toast.LENGTH_SHORT
        ).show()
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
            R.id.categorie,
            listOf(getString(R.string.publication_categorie)) + options.categories
        )

        remplirListe(
            R.id.taille,
            listOf(getString(R.string.publication_taille)) + options.tailles
        )

        remplirListe(
            R.id.etat,
            listOf(getString(R.string.publication_etat)) + options.etats
        )

        remplirListe(
            R.id.genre,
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

            "publication_erreur_photos" ->
                getString(R.string.publication_erreur_photos)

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

            "photos" -> {
                val etatPhotos = requireView()
                    .findViewById<TextView>(R.id.etatPhotos)

                val couleurErreur = requireView()
                    .findViewById<TextInputLayout>(R.id.champTitre)
                    .errorCurrentTextColors

                etatPhotos.setTextColor(couleurErreur)
                etatPhotos.text = messageAffiche
                etatPhotos.visibility = View.VISIBLE
            }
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

        actualiserPhotos()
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

        val apercuPhoto =
            vue.findViewById<ImageView>(R.id.apercuPhoto)

        val emplacementPhoto =
            vue.findViewById<View>(R.id.emplacementPhoto)

        val etatPhotos =
            vue.findViewById<TextView>(R.id.etatPhotos)

        etatPhotos.setTextColor(couleurNormaleEtatPhotos)

        val conteneur =
            vue.findViewById<LinearLayout>(R.id.photosVignettes)

        conteneur.removeAllViews()

        if (photos.isEmpty()) {
            apercuPhoto.setImageDrawable(null)
            apercuPhoto.visibility = View.GONE
            emplacementPhoto.visibility = View.VISIBLE
            etatPhotos.text = ""
            etatPhotos.visibility = View.GONE
            return
        }

        apercuPhoto.setImageURI(Uri.parse(photos.first()))
        apercuPhoto.visibility = View.VISIBLE
        emplacementPhoto.visibility = View.GONE

        etatPhotos.text = getString(
            R.string.publication_nombre_photos,
            photos.size
        )
        etatPhotos.visibility = View.VISIBLE

        photos.forEachIndexed { indice, photo ->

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
                    indice + 1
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
                    indice + 1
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