package ca.videgrenier.présentateur.détails

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentDetailBinding

/**
 * Écran de détail d'un article : affiche ce que le présentateur demande et lui transmet les actions de l'utilisateur.
 */
class DetailFragment : Fragment(R.layout.fragment_detail), DetailContract.View {

    private var liaison: FragmentDetailBinding? = null
    private val presentateur: DetailContract.Presenter = DetailPresenter()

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
        liaisonCreee.boutonSimilaire.setOnClickListener { presentateur.ouvrirArticleSimilaire() }
        presentateur.demarrer()
    }

    override fun obtenirIdentifiantArticleDemande(): Long =
        requireArguments().getLong(CLE_IDENTIFIANT_ARTICLE)

    override fun afficherArticle(article: ArticleDetail) {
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
    }

    override fun afficherMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun ouvrirArticle(identifiant: Long) {
        findNavController().navigate(
            R.id.detailFragment,
            bundleOf(CLE_IDENTIFIANT_ARTICLE to identifiant)
        )
    }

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