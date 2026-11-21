package ca.videgrenier.présentation.favoris

import android.graphics.BitmapFactory
import android.graphics.Paint
import com.google.android.material.snackbar.Snackbar
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ca.videgrenier.R
import ca.videgrenier.databinding.ElementFavoriBinding
import ca.videgrenier.databinding.FragmentFavorisBinding
import java.text.NumberFormat
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances

class FragmentFavoris :
    Fragment(R.layout.fragment_favoris),
    ContratFavoris.Vue {

    private var liaison: FragmentFavorisBinding? = null

    private val présentateur: ContratFavoris.Présentateur =
        FabriqueDépendances.créerPrésentateurFavoris(this)
    private val adaptateur = AdaptateurArticlesFavoris(présentateur)

    /**
     * Initialise la grille et associe la vue au Présentateur.
     */
    public override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val liaisonVue = FragmentFavorisBinding.bind(view)
        liaison = liaisonVue

        liaisonVue.iconeProfil.setOnClickListener {
            findNavController().navigate(R.id.action_global_profil)
        }

        liaisonVue.listeFavoris.layoutManager =
            GridLayoutManager(requireContext(), 2)

        liaisonVue.listeFavoris.adapter = adaptateur
        présentateur.attacherVue(this)
    }

    /**
     * Actualise les favoris lorsque l'écran redevient actif.
     */
    public override fun onResume() {
        super.onResume()
        présentateur.chargerFavoris()
    }

    /**
     * Affiche les favoris reçus du Présentateur.
     */
    public override fun afficherFavoris(
        articles: List<ArticleFavoriAffichage>
    ) {
        adaptateur.afficherArticles(articles)
    }

    /**
     * Affiche le message vide ou la liste des favoris.
     */
    public override fun afficherÉtatVide(estVide: Boolean) {
        liaison?.messageFavorisVides?.visibility =
            if (estVide) View.VISIBLE else View.GONE

        liaison?.listeFavoris?.visibility =
            if (estVide) View.GONE else View.VISIBLE
    }

    /**
     * Ouvre le détail avec l'identifiant et l'origine de navigation.
     */
    public override fun ouvrirDétailArticle(identifiant: Long) {
        findNavController().navigate(
            R.id.action_favorites_to_detail,
            bundleOf(
                "articleId" to identifiant,
                "origin" to "favorites"
            )
        )
    }

    /**
     * Libère les références liées à l'affichage détruit.
     */
    public override fun onDestroyView() {
        présentateur.détacherVue()
        liaison?.listeFavoris?.adapter = null
        liaison = null
        super.onDestroyView()
    }

    /** Affiche le message d’erreur des favoris dans les ressources. */
    override fun afficherErreurFavoris() {
        val racine = liaison?.root ?: return
        Snackbar.make(racine, R.string.erreur_operation_favoris, Snackbar.LENGTH_LONG).show()
    }

    private class AdaptateurArticlesFavoris(
        private val présentateur: ContratFavoris.Présentateur
    ) : RecyclerView.Adapter<AdaptateurArticlesFavoris.SupportFavori>() {

        private var articles: List<ArticleFavoriAffichage> = emptyList()

        /**
         * Remplace les articles affichés dans la grille.
         */
        public fun afficherArticles(
            articles: List<ArticleFavoriAffichage>
        ) {
            this.articles = articles.toList()
            notifyDataSetChanged()
        }

        /**
         * Crée une carte pour afficher un favori.
         */
        public override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): SupportFavori {
            val liaisonCarte = ElementFavoriBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

            return SupportFavori(liaisonCarte)
        }

        /**
         * Retourne le nombre de favoris affichés.
         */
        public override fun getItemCount(): Int = articles.size

        /**
         * Affiche un favori et transmet ses événements au Présentateur.
         */
        public override fun onBindViewHolder(
            holder: SupportFavori,
            position: Int
        ) {
            val article = articles[position]
            val liaisonCarte = holder.liaison
            val contexte = liaisonCarte.root.context
            val photoUri = article.photoUri

            liaisonCarte.imageArticle.setImageResource(R.drawable.photo_chemise)

            if (!photoUri.isNullOrBlank()) {
                try {
                    val image = contexte.contentResolver
                        .openInputStream(Uri.parse(photoUri))
                        ?.use { flux ->
                            BitmapFactory.decodeStream(flux)
                        }

                    if (image != null) {
                        liaisonCarte.imageArticle.setImageBitmap(image)
                    }
                } catch (exception: Exception) {
                    liaisonCarte.imageArticle.setImageResource(
                        R.drawable.photo_chemise
                    )
                }
            }

            val formatNombre = NumberFormat.getNumberInstance(
                contexte.resources.configuration.locales[0]
            ).apply {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }

            liaisonCarte.titreArticle.text = article.titre

            liaisonCarte.tailleArticle.text = contexte.getString(
                R.string.format_taille_article,
                article.taille
            )

            liaisonCarte.quartierArticle.text = article.quartier

            liaisonCarte.prixArticle.text = contexte.getString(
                R.string.format_prix_article,
                formatNombre.format(article.prix)
            )

            val prixPrécédent = article.prixPrécédent
            val afficherBaisse =
                article.baisseDePrix

            liaisonCarte.ancienPrixArticle.visibility =
                if (afficherBaisse) View.VISIBLE else View.GONE

            liaisonCarte.baissePrixArticle.visibility =
                if (afficherBaisse) View.VISIBLE else View.GONE

            liaisonCarte.ancienPrixArticle.text =
                if (afficherBaisse && prixPrécédent != null) {
                    contexte.getString(
                        R.string.format_prix_article,
                        formatNombre.format(prixPrécédent)
                    )
                } else {
                    null
                }

            liaisonCarte.ancienPrixArticle.paintFlags =
                liaisonCarte.ancienPrixArticle.paintFlags or
                        Paint.STRIKE_THRU_TEXT_FLAG

            liaisonCarte.imageArticle.contentDescription =
                contexte.getString(
                    R.string.description_photo_favori,
                    article.titre
                )

            liaisonCarte.retirerFavori.contentDescription =
                contexte.getString(
                    R.string.description_retirer_article_favori,
                    article.titre
                )

            liaisonCarte.root.setOnClickListener {
                présentateur.selectionnerArticle(holder.bindingAdapterPosition)
            }

            liaisonCarte.retirerFavori.setOnClickListener {
                présentateur.retirerFavori(holder.bindingAdapterPosition)
            }
        }

        class SupportFavori(
            val liaison: ElementFavoriBinding
        ) : RecyclerView.ViewHolder(liaison.root)
    }
}