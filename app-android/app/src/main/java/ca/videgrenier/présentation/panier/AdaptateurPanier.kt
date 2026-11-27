package ca.videgrenier.présentation.panier

import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ca.videgrenier.R
import ca.videgrenier.databinding.ElementPanierBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat

class AdaptateurPanier(
    private val présentateur: ContratPanier.Présentateur,
    private val portée: CoroutineScope
) : RecyclerView.Adapter<AdaptateurPanier.SupportPanier>() {

    private var articles: List<ArticlePanierAffichage> = emptyList()

    /** Remplace les cartes affichées par celles reçues du présentateur. */
    fun afficherArticles(articles: List<ArticlePanierAffichage>) {
        this.articles = articles.toList()
        notifyDataSetChanged()
    }

    /** Crée une carte du panier à partir de sa mise en page. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SupportPanier =
        SupportPanier(
            ElementPanierBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    /** Retourne le nombre de cartes du panier. */
    override fun getItemCount(): Int = articles.size

    /** Affiche une carte et transmet les événements selon sa position actuelle. */
    override fun onBindViewHolder(support: SupportPanier, position: Int) {
        val article = articles[position]
        val liaison = support.liaison
        val contexte = liaison.root.context
        val formatNombre = NumberFormat.getNumberInstance(
            contexte.resources.configuration.locales[0]
        ).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        liaison.titreArticlePanier.text = article.titre
        liaison.tailleArticlePanier.text = contexte.getString(
            R.string.format_taille_article,
            article.taille.name
        )
        liaison.prixArticlePanier.text = contexte.getString(
            R.string.format_prix_article,
            formatNombre.format(article.prix)
        )
        val prixLivraison = contexte.getString(
            R.string.format_prix_article,
            formatNombre.format(article.prixLivraison)
        )
        liaison.livraisonArticlePanier.text = contexte.getString(
            R.string.panier_format_livraison,
            prixLivraison
        )
        liaison.photoArticlePanier.contentDescription = contexte.getString(
            R.string.panier_description_photo,
            article.titre
        )
        liaison.boutonRetirerPanier.contentDescription = contexte.getString(
            R.string.panier_description_retirer,
            article.titre
        )
        liaison.root.setOnClickListener {
            val positionActuelle = support.bindingAdapterPosition
            if (positionActuelle != RecyclerView.NO_POSITION) {
                présentateur.traiterSélection(positionActuelle)
            }
        }
        liaison.boutonRetirerPanier.setOnClickListener {
            val positionActuelle = support.bindingAdapterPosition
            if (positionActuelle != RecyclerView.NO_POSITION) {
                présentateur.traiterRetrait(positionActuelle)
            }
        }
        chargerPhoto(support, article.photoUri)
    }

    /** Charge la photo hors du fil principal en conservant l'image par défaut si elle est absente. */
    fun chargerPhoto(support: SupportPanier, photoUri: String?) {
        support.tâchePhoto?.cancel()
        support.liaison.photoArticlePanier.setImageResource(R.drawable.photo_chemise)
        if (photoUri.isNullOrBlank()) return
        val résolveur = support.liaison.root.context.contentResolver
        support.tâchePhoto = portée.launch {
            try {
                val image = withContext(Dispatchers.IO) {
                    résolveur.openInputStream(Uri.parse(photoUri))?.use { flux ->
                        BitmapFactory.decodeStream(flux)
                    }
                }
                if (image != null) {
                    support.liaison.photoArticlePanier.setImageBitmap(image)
                }
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                support.liaison.photoArticlePanier.setImageResource(R.drawable.photo_chemise)
            }
        }
    }

    /** Annule le chargement de la photo lorsque la carte est recyclée. */
    override fun onViewRecycled(support: SupportPanier) {
        support.tâchePhoto?.cancel()
        support.tâchePhoto = null
        super.onViewRecycled(support)
    }

    class SupportPanier(val liaison: ElementPanierBinding) : RecyclerView.ViewHolder(liaison.root) {
        var tâchePhoto: Job? = null
    }
}
