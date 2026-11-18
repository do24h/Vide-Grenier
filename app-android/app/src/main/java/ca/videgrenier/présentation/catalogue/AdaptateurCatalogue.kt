package ca.videgrenier.présentation.catalogue

import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ca.videgrenier.R
import ca.videgrenier.databinding.ElementArticleCatalogueBinding
import ca.videgrenier.domaine.entité.Article
import java.util.Locale

class AdaptateurCatalogue(
    private val presentateur: ContratCatalogue.Presentateur
) : RecyclerView.Adapter<AdaptateurCatalogue.SupportArticle>() {

    private var articles: List<Article> = emptyList()
    private var identifiantsFavoris: Set<Long> = emptySet()

    class SupportArticle(val liaison: ElementArticleCatalogueBinding) :
        RecyclerView.ViewHolder(liaison.root)

    /**
     *
     * Remplace les articles affichés et les favoris, puis actualise la grille.
     */
    public fun remplacerArticles(
        nouveauxArticles: List<Article>,
        nouveauxIdentifiantsFavoris: Set<Long>
    ) {
        articles = nouveauxArticles
        identifiantsFavoris = nouveauxIdentifiantsFavoris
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
        val article = articles[position]
        val contexte = holder.itemView.context
        val estFavori = article.identifiant in identifiantsFavoris

        with(holder.liaison) {
            titreArticle.text = article.titre

            tailleArticle.text = contexte.getString(
                R.string.catalogue_taille,
                article.taille
            )

            prixArticle.text = String.format(
                Locale.CANADA_FRENCH,
                contexte.getString(R.string.catalogue_prix),
                article.prix
            )

            quartierArticle.text = article.quartier

            photoArticle.contentDescription = contexte.getString(
                R.string.catalogue_description_photo,
                article.titre
            )

            photoArticle.setImageDrawable(null)

            if (!article.photoUri.isNullOrBlank()) {
                try {
                    val image = contexte.contentResolver
                        .openInputStream(Uri.parse(article.photoUri))
                        ?.use { flux ->
                            BitmapFactory.decodeStream(flux)
                        }

                    if (image != null) {
                        photoArticle.setImageBitmap(image)
                    }
                } catch (exception: Exception) {
                    photoArticle.setImageDrawable(null)
                }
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

            carteArticle.setOnClickListener {
                presentateur.choisirArticle(article.identifiant)
            }

            boutonFavori.setOnClickListener {
                presentateur.basculerFavori(article.identifiant)
            }

            boutonPanier.setOnClickListener {
                presentateur.ajouterAuPanier(article.identifiant)
            }
        }
    }
}