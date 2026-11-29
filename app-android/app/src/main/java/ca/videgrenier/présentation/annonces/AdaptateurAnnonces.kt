package ca.videgrenier.présentation.annonces

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import ca.videgrenier.R
import ca.videgrenier.databinding.ElementAnnonceBinding
import java.text.NumberFormat

/**
 * Adaptateur qui affiche chaque annonce dans la grille de l'écran Mes annonces.
 */
class AdaptateurAnnonces(
    private val surClicAnnonce: (Int) -> Unit
) : RecyclerView.Adapter<AdaptateurAnnonces.SupportAnnonce>() {

    private var annonces: List<AnnonceAffichage> = emptyList()

    /**
     * Conserve les vues d'une carte d'annonce.
     */
    class SupportAnnonce(
        val liaison: ElementAnnonceBinding
    ) : RecyclerView.ViewHolder(liaison.root)

    /**
     * Remplace les annonces affichées dans la grille.
     */
    public fun afficherAnnonces(annonces: List<AnnonceAffichage>) {
        this.annonces = annonces.toList()
        notifyDataSetChanged()
    }

    /**
     * Crée la vue d'une carte d'annonce.
     */
    public override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SupportAnnonce {
        val liaison = ElementAnnonceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SupportAnnonce(liaison)
    }

    /**
     * Retourne le nombre d'annonces affichées.
     */
    public override fun getItemCount(): Int = annonces.size

    /**
     * Affiche la photo, le titre, le prix, les vues et les favoris d'une annonce.
     */
    public override fun onBindViewHolder(
        holder: SupportAnnonce,
        position: Int
    ) {
        val annonce = annonces[position]
        val liaison = holder.liaison
        val contexte = liaison.root.context

        val formatNombre = NumberFormat.getNumberInstance(
            contexte.resources.configuration.locales[0]
        ).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }

        liaison.titreAnnonce.text = contexte.getString(
            R.string.annonces_format_titre,
            annonce.titre,
            annonce.taille
        )
        liaison.prixAnnonce.text = contexte.getString(
            R.string.format_prix_article,
            formatNombre.format(annonce.prix)
        )
        liaison.vuesAnnonce.text = contexte.resources.getQuantityString(
            R.plurals.annonces_vues,
            annonce.nombreVues,
            annonce.nombreVues
        )
        liaison.favorisAnnonce.text = contexte.resources.getQuantityString(
            R.plurals.annonces_favoris,
            annonce.nombreFavoris,
            annonce.nombreFavoris
        )
        liaison.imageAnnonce.contentDescription = contexte.getString(
            R.string.annonces_description_photo,
            annonce.titre
        )

        afficherPhoto(liaison.imageAnnonce, annonce.photoUri)

        liaison.root.setOnClickListener {
            surClicAnnonce(holder.bindingAdapterPosition)
        }
    }

    /**
     * Affiche la photo ou l'illustration par défaut si elle est absente ou illisible.
     */
    public fun afficherPhoto(image: ImageView, photoUri: String?) {
        image.setImageResource(R.drawable.photo_chemise)

        if (photoUri.isNullOrBlank()) {
            return
        }

        try {
            image.setImageURI(Uri.parse(photoUri))

            if (image.drawable == null) {
                image.setImageResource(R.drawable.photo_chemise)
            }
        } catch (exception: Exception) {
            image.setImageResource(R.drawable.photo_chemise)
        }
    }
}