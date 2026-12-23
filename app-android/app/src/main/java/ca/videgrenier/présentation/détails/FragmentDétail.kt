package ca.videgrenier.présentation.détails

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.app.Dialog
import androidx.viewpager2.widget.ViewPager2
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentDetailBinding
import ca.videgrenier.présentation.modèle.ModèleDétailAffichage
import ca.videgrenier.présentation.LibellésArticle
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayoutMediator
import ca.videgrenier.présentation.afficherSnackbarErreur


/**
 * Écran de détail d'un article : affiche les informations demandées par le présentateur.
 */
class FragmentDétail :
    Fragment(R.layout.fragment_detail),
    ContratDétail.Vue {

    private var liaison: FragmentDetailBinding? = null
    private var présentateur: ContratDétail.Présentateur? = null
    private var photosAffichées: List<String>? = null
    private var médiateurPoints: TabLayoutMediator? = null
    private var dialoguePhoto: Dialog? = null

    /**
     * Relie la vue au présentateur, branche les boutons et démarre le chargement.
     */
    public override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val liaisonCreee = FragmentDetailBinding.bind(view)
        liaison = liaisonCreee

        val présentateurCréé =
            FabriqueDépendances.créerPrésentateurDétail(
                vue = this,
                messageArticleIntrouvable = getString(
                    R.string.detail_article_introuvable
                ),
                formatDimensions = getString(
                    R.string.detail_format_dimensions
                ),
                formatLivraison = getString(
                    R.string.detail_format_livraison
                ),
                formatVendeur = getString(
                    R.string.detail_format_vendeur
                ),
                texteRetirerFavori = getString(
                    R.string.detail_retirer_favori
                ),
                texteAjouterFavori = getString(
                    R.string.detail_ajouter_favori
                ),
                formatPrix = getString(
                    R.string.detail_format_prix
                )
            )

        présentateur = présentateurCréé
        présentateurCréé.attacherVue(this)

        liaisonCreee.boutonAcheter.setOnClickListener {
            présentateurCréé.traiterBasculementPanier()
        }
        liaisonCreee.iconeProfil.setOnClickListener {
            findNavController().navigate(R.id.action_global_profil)
        }
        liaisonCreee.boutonFavori.setOnClickListener {
            présentateurCréé.traiterBasculementFavori()
        }
        liaisonCreee.boutonContacter.setOnClickListener {
            présentateurCréé.traiterContactVendeur()
        }

        présentateurCréé.traiterDémarrage()
    }

    /**
     * Affiche les informations de l'article et l'état de ses boutons.
     */
    public override fun afficherArticle(article: ModèleDétailAffichage) {
        liaison?.apply {
            titre.text = article.titre
            prix.text = article.prix
            attributs.text = getString(
                R.string.detail_format_attributs,
                article.taille.name,
                getString(LibellésArticle.libellé(article.état)),
                getString(LibellésArticle.libellé(article.genre)),
                article.marque,
                getString(LibellésArticle.libellé(article.catégorie))
            )
            description.text = article.description
            dimensions.text = article.dimensions
            livraison.text = article.livraison
            vendeur.text = article.vendeur

            val ancienPrixAffiché = article.ancienPrix
            if (ancienPrixAffiché == null) {
                ancienPrix.visibility = View.GONE
            } else {
                ancienPrix.text = ancienPrixAffiché
                ancienPrix.paintFlags = ancienPrix.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                ancienPrix.contentDescription = getString(
                    R.string.detail_description_ancien_prix,
                    ancienPrixAffiché
                )
                ancienPrix.visibility = View.VISIBLE
            }

            boutonAcheter.text = getString(
                if (article.estDansPanier) {
                    R.string.detail_bouton_retirer_panier
                } else {
                    R.string.detail_bouton_acheter
                }
            )
            boutonAcheter.isEnabled = true

            boutonFavori.text = null
            boutonFavori.setIconResource(
                if (article.estFavori) {
                    R.drawable.icone_coeur_rempli
                } else {
                    R.drawable.icone_coeur
                }
            )
            boutonFavori.contentDescription = article.libelléFavori
        }

        afficherPhotos(article.photosUri)
    }

    /**
     * Affiche les photos de l'article dans le carrousel, sans le réinitialiser si elles n'ont pas changé.
     */
    public fun afficherPhotos(photosUri: List<String>) {
        val liaisonActuelle = liaison ?: return

        if (photosUri == photosAffichées) {
            return
        }
        photosAffichées = photosUri

        liaisonActuelle.pagePhotos.adapter = AdaptateurPhotosDétail(
            photosUri,
            resources.getBoolean(R.bool.photo_detail_entiere)
        ) { positionTouchée ->
            afficherPhotoPleinÉcran(positionTouchée)
        }
        liaisonActuelle.pointsPhotos.visibility = if (photosUri.size > 1) {
            View.VISIBLE
        } else {
            View.GONE
        }

        médiateurPoints?.detach()
        médiateurPoints = TabLayoutMediator(
            liaisonActuelle.pointsPhotos,
            liaisonActuelle.pagePhotos
        ) { _, _ -> }
        médiateurPoints?.attach()
    }

    /**
     * Affiche les photos en plein écran, à partir de celle touchée, jusqu'à ce qu'on en touche une.
     */
    public fun afficherPhotoPleinÉcran(positionPhoto: Int) {
        val dialogue = Dialog(
            requireContext(),
            android.R.style.Theme_Material_NoActionBar_Fullscreen
        )

        val pagesPleinÉcran = ViewPager2(requireContext())
        pagesPleinÉcran.adapter = AdaptateurPhotosDétail(
            photosAffichées ?: emptyList(),
            true
        ) {
            dialogue.dismiss()
        }
        pagesPleinÉcran.setCurrentItem(positionPhoto, false)

        dialogue.setContentView(pagesPleinÉcran)
        dialoguePhoto = dialogue
        dialogue.show()
    }

    /**
     * Affiche un message avec une barre de notification.
     */
    public override fun afficherMessage(message: String) {
        Snackbar.make(
            requireView(),
            message,
            Snackbar.LENGTH_LONG
        ).show()
    }

    /**
     * Ouvre l'application de courriel avec un message adressé au vendeur.
     */
    public override fun ouvrirCourrielVendeur(
        courriel: String,
        titreArticle: String
    ) {
        val intention = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(courriel))
            putExtra(
                Intent.EXTRA_SUBJECT,
                getString(R.string.detail_courriel_sujet, titreArticle)
            )
        }

        try {
            startActivity(intention)
        } catch (exception: ActivityNotFoundException) {
            afficherMessage(
                getString(R.string.detail_courriel_aucune_application)
            )
        }
    }

    /**
     * Ferme l'écran et revient à l'écran précédent.
     */
    public override fun fermerÉcran() {
        findNavController().popBackStack()
    }

    /** Affiche le message d'une erreur du domaine en bas de l'écran. */
    public override fun afficherMessageErreur(message: Int) = afficherSnackbarErreur(message)

    /**
     * Détache le présentateur et libère la liaison avec la vue.
     */
    public override fun onDestroyView() {
        présentateur?.détacherVue()
        présentateur = null
        photosAffichées = null
        médiateurPoints?.detach()
        médiateurPoints = null
        dialoguePhoto?.dismiss()
        dialoguePhoto = null
        liaison = null
        super.onDestroyView()
    }
}