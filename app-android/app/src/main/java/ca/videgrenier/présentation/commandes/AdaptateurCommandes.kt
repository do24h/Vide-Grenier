package ca.videgrenier.présentation.commandes

import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ca.videgrenier.R
import ca.videgrenier.databinding.ElementCommandeBinding
import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.ÉtatCommande
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat

class AdaptateurCommandes(private val portée: CoroutineScope) : RecyclerView.Adapter<AdaptateurCommandes.SupportCommande>() {
    private var commandes = emptyList<EntitéCommande>()

    /** Remplace les cartes par la liste reçue de la vue. */
    fun afficherCommandes(commandes: List<EntitéCommande>) {
        this.commandes = commandes.toList()
        notifyDataSetChanged()
    }

    /** Crée une carte avec sa liaison de vues. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SupportCommande =
        SupportCommande(ElementCommandeBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    /** Retourne le nombre de commandes visibles. */
    override fun getItemCount(): Int = commandes.size

    /** Affiche le titre, le prix localisé, l'état traduit et la photo d'une commande. */
    override fun onBindViewHolder(support: SupportCommande, position: Int) {
        val commande = commandes[position]
        val liaison = support.liaison
        val contexte = liaison.root.context
        liaison.titreCommande.text = commande.article.titre
        val formatNombre = NumberFormat.getNumberInstance(contexte.resources.configuration.locales[0]).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        liaison.prixCommande.text = contexte.getString(R.string.format_prix_article, formatNombre.format(commande.prix))
        liaison.etatCommande.setText(when (commande.état) {
            ÉtatCommande.EN_COURS -> R.string.commandes_etat_en_cours
            ÉtatCommande.ANNULÉE -> R.string.commandes_etat_annulee
            ÉtatCommande.FINALISÉE -> R.string.commandes_etat_finalisee
        })
        liaison.photoCommande.contentDescription = contexte.getString(R.string.commandes_description_photo, commande.article.titre)
        chargerPhoto(support, commande.article.photoUri)
    }

    /** Charge la photo en arrière-plan et garde une image par défaut en cas d'absence ou d'erreur. */
    fun chargerPhoto(support: SupportCommande, photoUri: String?) {
        support.tâchePhoto?.cancel()
        support.liaison.photoCommande.setImageResource(R.drawable.photo_chemise)
        if (photoUri.isNullOrBlank()) return
        val résolveur = support.liaison.root.context.contentResolver
        support.tâchePhoto = portée.launch {
            try {
                val image = withContext(Dispatchers.IO) {
                    résolveur.openInputStream(Uri.parse(photoUri))?.use { flux -> BitmapFactory.decodeStream(flux) }
                }
                if (image != null) support.liaison.photoCommande.setImageBitmap(image)
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                support.liaison.photoCommande.setImageResource(R.drawable.photo_chemise)
            }
        }
    }

    /** Annule le chargement d'une photo lorsque sa carte est recyclée. */
    override fun onViewRecycled(support: SupportCommande) {
        support.tâchePhoto?.cancel()
        support.tâchePhoto = null
        super.onViewRecycled(support)
    }

    class SupportCommande(val liaison: ElementCommandeBinding) : RecyclerView.ViewHolder(liaison.root) {
        var tâchePhoto: Job? = null
    }
}
