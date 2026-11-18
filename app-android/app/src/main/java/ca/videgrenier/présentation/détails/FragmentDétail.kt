package ca.videgrenier.présentation.détails

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentDetailBinding
import ca.videgrenier.présentation.modèle.ModeleDetailStandard
import ca.videgrenier.présentation.modèle.ModèleArticleDétail
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances

/**
 * Écran de détail d'un article : affiche ce que le présentateur demande et lui transmet les actions de l'utilisateur.
 */
class FragmentDétail : Fragment(R.layout.fragment_detail), ContratDétail.Vue {

    private var liaison: FragmentDetailBinding? = null
    private val presentateur: ContratDétail.Presentateur by lazy {
        PrésentateurDétail(
            modele = ModeleDetailStandard(FabriqueDépendances.sourceDonnees),
            messageArticleIntrouvable = getString(
                R.string.detail_article_introuvable
            ),
            messageAjoutPanier = getString(
                R.string.detail_confirmation_panier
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
    }

    companion object {

        /**
         * Clé de l'argument qui transporte l'identifiant de l'article à afficher.
         */
        const val CLE_IDENTIFIANT_ARTICLE = "articleId"
    }

    /**
     * Relie la vue au présentateur, branche les boutons et démarre le chargement de l'article.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val liaisonCreee = FragmentDetailBinding.bind(view)
        liaison = liaisonCreee
        presentateur.attacherVue(this)
        liaisonCreee.boutonAcheter.setOnClickListener { presentateur.acheter() }
        liaisonCreee.boutonFavori.setOnClickListener { presentateur.basculerFavori() }
        liaisonCreee.boutonContacter.setOnClickListener { presentateur.contacterVendeur() }
        presentateur.demarrer()
    }

    /**
     * Retourne l'identifiant de l'article reçu en argument de l'écran.
     */
    override fun obtenirIdentifiantArticleDemande(): Long =
        requireArguments().getLong(CLE_IDENTIFIANT_ARTICLE)

    /**
     * Affiche les informations de l'article et sa photo.
     */
    override fun afficherArticle(article: ModèleArticleDétail) {
        liaison?.apply {
            titre.text = article.titre
            prix.text = article.prix
            photo.contentDescription = article.titre
            attributs.text = article.attributs
            description.text = article.description
            dimensions.text = article.dimensions
            livraison.text = article.livraison
            vendeur.text = article.vendeur
            boutonFavori.text = article.libelleFavori
        }
        afficherPhoto(article.photoUri)
    }

    /**
     * Affiche la photo de l'article, ou l'illustration par défaut si elle est absente ou illisible.
     */
    fun afficherPhoto(photoUri: String?) {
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
     * Affiche un message court à l'utilisateur.
     */
    override fun afficherMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    /**
     * Ouvre l'application de courriel avec un message adressé au vendeur.
     */
    override fun ouvrirCourrielVendeur(courriel: String, titreArticle: String) {
        val intention = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(courriel))
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.detail_courriel_sujet, titreArticle))
        }
        try {
            startActivity(intention)
        } catch (exception: ActivityNotFoundException) {
            afficherMessage(getString(R.string.detail_courriel_aucune_application))
        }
    }

    /**
     * Ferme l'écran et revient à l'écran précédent.
     */
    override fun fermerEcran() {
        findNavController().popBackStack()
    }

    /**
     * Libère la liaison avec la vue pour éviter une fuite de mémoire, après avoir détaché le présentateur.
     */
    override fun onDestroyView() {
        presentateur.detacherVue()
        liaison = null
        super.onDestroyView()
    }
}