package ca.videgrenier.présentation.détails

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentDetailBinding
import ca.videgrenier.domaine.entité.ModèleArticleDétail
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import com.google.android.material.snackbar.Snackbar

/**
 * Écran de détail d'un article : affiche les informations demandées par le présentateur.
 */
class FragmentDétail :
    Fragment(R.layout.fragment_detail),
    ContratDétail.Vue {

    private var liaison: FragmentDetailBinding? = null
    private var presentateur: ContratDétail.Presentateur? = null

    companion object {

        /**
         * Clé de l'argument qui transporte l'identifiant de l'article à afficher.
         */
        const val CLE_IDENTIFIANT_ARTICLE = "articleId"
    }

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

        val presentateurCree =
            FabriqueDépendances.créerPrésentateurDétail(
                vue = this,
                messageArticleIntrouvable = getString(
                    R.string.detail_article_introuvable
                ),
                formatAttributs = getString(
                    R.string.detail_format_attributs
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

        presentateur = presentateurCree
        presentateurCree.attacherVue(this)

        liaisonCreee.boutonAcheter.setOnClickListener {
            presentateurCree.basculerPanier()
        }
        liaisonCreee.iconeProfil.setOnClickListener {
            findNavController().navigate(R.id.action_global_profil)
        }
        liaisonCreee.boutonFavori.setOnClickListener {
            presentateurCree.basculerFavori()
        }
        liaisonCreee.boutonContacter.setOnClickListener {
            presentateurCree.contacterVendeur()
        }

        presentateurCree.demarrer()
    }

    /**
     * Retourne l'identifiant de l'article reçu en argument de l'écran.
     */
    public override fun obtenirIdentifiantArticleDemande(): Long =
        requireArguments().getLong(CLE_IDENTIFIANT_ARTICLE)

    /**
     * Affiche les informations de l'article et l'état de ses boutons.
     */
    public override fun afficherArticle(article: ModèleArticleDétail) {
        liaison?.apply {
            titre.text = article.titre
            prix.text = article.prix
            photo.contentDescription = article.titre
            attributs.text = article.attributs
            description.text = article.description
            dimensions.text = article.dimensions
            livraison.text = article.livraison
            vendeur.text = article.vendeur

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
            boutonFavori.contentDescription = article.libelleFavori
        }

        afficherPhoto(article.photoUri)
    }

    /**
     * Affiche la photo ou l'illustration par défaut si elle est absente ou illisible.
     */
    public fun afficherPhoto(photoUri: String?) {
        val imagePhoto = liaison?.photo ?: return
        imagePhoto.setImageResource(R.drawable.photo_chemise)

        if (photoUri.isNullOrBlank()) {
            return
        }

        try {
            imagePhoto.setImageURI(Uri.parse(photoUri))

            if (imagePhoto.drawable == null) {
                imagePhoto.setImageResource(R.drawable.photo_chemise)
            }
        } catch (exception: Exception) {
            imagePhoto.setImageResource(R.drawable.photo_chemise)
        }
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
    public override fun fermerEcran() {
        findNavController().popBackStack()
    }

    /**
     * Détache le présentateur et libère la liaison avec la vue.
     */
    public override fun onDestroyView() {
        presentateur?.detacherVue()
        presentateur = null
        liaison = null
        super.onDestroyView()
    }
}
