package ca.videgrenier.présentation.détails

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import ca.videgrenier.R
import ca.videgrenier.databinding.ElementPhotoDetailBinding

/**
 * Adaptateur qui affiche chaque photo d'un article sur sa propre page.
 */
class AdaptateurPhotosDétail(
    private val photosUri: List<String>,
    private val photoEntière: Boolean,
    private val surClicPhoto: (Int) -> Unit
) : RecyclerView.Adapter<AdaptateurPhotosDétail.VuePhoto>() {

    /**
     * Conserve les vues d'une page de photo.
     */
    class VuePhoto(
        val liaison: ElementPhotoDetailBinding
    ) : RecyclerView.ViewHolder(liaison.root)

    /**
     * Crée la vue d'une page de photo.
     */
    public override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VuePhoto {
        val liaison = ElementPhotoDetailBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VuePhoto(liaison)
    }

    /**
     * Retourne le nombre de pages, au moins une pour l'image par défaut.
     */
    public override fun getItemCount(): Int {
        return maxOf(photosUri.size, 1)
    }

    /**
     * Affiche la photo de la page demandée.
     */
    public override fun onBindViewHolder(
        holder: VuePhoto,
        position: Int
    ) {
        val image = holder.liaison.imagePhoto

        image.scaleType = if (photoEntière) {
            ImageView.ScaleType.FIT_CENTER
        } else {
            ImageView.ScaleType.CENTER_CROP
        }
        image.contentDescription = image.context.getString(
            R.string.detail_description_photo_numero,
            position + 1,
            itemCount
        )
        image.setOnClickListener {
            surClicPhoto(position)
        }

        afficherPhoto(image, photosUri.getOrNull(position))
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