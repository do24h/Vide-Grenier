package ca.videgrenier.présentation.catalogue

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ca.videgrenier.R
import ca.videgrenier.databinding.ElementArticleCatalogueBinding
import ca.videgrenier.présentation.modèle.ArticleCatalogue
import java.text.NumberFormat
import android.view.View
import android.graphics.BitmapFactory
import android.net.Uri
import android.graphics.Paint

class AdaptateurCatalogue(
    private val traiterSélectionArticle: (Int) -> Unit,
    private val traiterFavori: (Int) -> Unit,
    private val traiterAjoutPanier: (Int) -> Unit
) : RecyclerView.Adapter<AdaptateurCatalogue.SupportArticle>() {

    /**
     * Crée l'adaptateur à partir du présentateur du catalogue.
     */
    constructor(présentateur: ContratCatalogue.Présentateur) : this(
        traiterSélectionArticle = présentateur::traiterSélectionArticle,
        traiterFavori = présentateur::traiterFavori,
        traiterAjoutPanier = présentateur::traiterAjoutPanier
    )

    private var articles: List<ArticleCatalogue> = emptyList()

    class SupportArticle(val liaison: ElementArticleCatalogueBinding) :
        RecyclerView.ViewHolder(liaison.root)

    /**
     * Remplace les articles affichés, puis actualise la grille.
     */
    public fun remplacerArticles(nouveauxArticles: List<ArticleCatalogue>) {
        articles = nouveauxArticles
        notifyDataSetChanged()
    }

    /**
     * Crée la carte d'un article.
     */
    public override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SupportArticle {
        val liaison = ElementArticleCatalogueBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SupportArticle(liaison)
    }

    /**
     * Retourne le nombre d'articles affichés.
     */
    public override fun getItemCount(): Int = articles.size

    /**
     * Remplit la carte avec l'article et transmet les clics au Présentateur.
     */
    public override fun onBindViewHolder(
        holder: SupportArticle,
        position: Int
    ) {
        val articleCatalogue = articles[position]
        val article = articleCatalogue.article
        val contexte = holder.itemView.context
        val estFavori = articleCatalogue.estFavori

        with(holder.liaison) {
            titreArticle.text = article.titre

            tailleArticle.text = contexte.getString(
                R.string.catalogue_taille,
                article.taille.name
            )

            val formatNombre = NumberFormat.getNumberInstance(
                contexte.resources.configuration.locales[0]
            ).apply {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }

            prixArticle.text = contexte.getString(
                R.string.catalogue_prix,
                formatNombre.format(article.prix)
            )

            val prixPrécédent = article.prixPrécédent
            if (articleCatalogue.aBaisseDePrix && prixPrécédent != null) {
                val ancienPrix = contexte.getString(
                    R.string.catalogue_prix,
                    formatNombre.format(prixPrécédent)
                )
                ancienPrixArticle.text = ancienPrix
                ancienPrixArticle.paintFlags =
                    ancienPrixArticle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                ancienPrixArticle.contentDescription = contexte.getString(
                    R.string.catalogue_description_ancien_prix,
                    ancienPrix
                )
                ancienPrixArticle.visibility = View.VISIBLE
            } else {
                ancienPrixArticle.visibility = View.GONE
            }

            quartierArticle.text = article.quartier

            photoArticle.contentDescription = contexte.getString(
                R.string.catalogue_description_photo,
                article.titre
            )

            photoArticle.setImageResource(R.drawable.photo_chemise)

            val photoUri = article.photoUri
            if (!photoUri.isNullOrBlank()) {
                try {
                    val image = contexte.contentResolver
                        .openInputStream(Uri.parse(photoUri))
                        ?.use { flux -> BitmapFactory.decodeStream(flux) }
                    if (image != null) {
                        photoArticle.setImageBitmap(image)
                    }
                } catch (exception: Exception) {
                    photoArticle.setImageResource(R.drawable.photo_chemise)
                }
            }

            capsuleBaissePrix.visibility = if (articleCatalogue.aBaisseDePrix) {
                View.VISIBLE
            } else {
                View.GONE
            }

            boutonFavori.setImageResource(
                if (estFavori) {
                    R.drawable.icone_coeur_rempli
                } else {
                    R.drawable.icone_coeur
                }
            )

            boutonFavori.contentDescription = contexte.getString(
                if (estFavori) {
                    R.string.catalogue_retirer_favori
                } else {
                    R.string.catalogue_ajouter_favori
                }
            )

            boutonPanier.text = contexte.getString(
                if (articleCatalogue.estDansPanier) {
                    R.string.catalogue_bouton_panier_ajoute
                } else {
                    R.string.catalogue_bouton_panier
                }
            )
            boutonPanier.isEnabled = !articleCatalogue.estDansPanier

            carteArticle.setOnClickListener {
                traiterSélectionArticle(holder.bindingAdapterPosition)
            }

            boutonFavori.setOnClickListener {
                traiterFavori(holder.bindingAdapterPosition)
            }

            boutonPanier.setOnClickListener {
                traiterAjoutPanier(holder.bindingAdapterPosition)
            }
        }
    }
}