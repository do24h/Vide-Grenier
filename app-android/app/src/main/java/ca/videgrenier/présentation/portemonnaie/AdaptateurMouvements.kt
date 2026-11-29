package ca.videgrenier.présentation.portemonnaie

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ca.videgrenier.R
import ca.videgrenier.databinding.ElementMouvementBinding
import com.google.android.material.color.MaterialColors
import java.text.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

class AdaptateurMouvements : RecyclerView.Adapter<AdaptateurMouvements.SupportMouvement>() {

    private var mouvements: List<MouvementAffichage> = emptyList()

    class SupportMouvement(val liaison: ElementMouvementBinding) :
        RecyclerView.ViewHolder(liaison.root)

    /**
     * Remplace les mouvements affichés, puis actualise la liste.
     */
    public fun remplacerMouvements(nouveauxMouvements: List<MouvementAffichage>) {
        mouvements = nouveauxMouvements
        notifyDataSetChanged()
    }

    /**
     * Crée la ligne d'un mouvement.
     */
    public override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SupportMouvement {
        val liaison = ElementMouvementBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SupportMouvement(liaison)
    }

    /**
     * Retourne le nombre de mouvements affichés.
     */
    public override fun getItemCount(): Int = mouvements.size

    /**
     * Remplit la ligne avec le titre, la date et le montant signé, selon la langue du téléphone.
     * Une vente s'affiche avec la couleur principale, un achat avec la couleur du texte.
     */
    public override fun onBindViewHolder(holder: SupportMouvement, position: Int) {
        val mouvement = mouvements[position]
        val contexte = holder.itemView.context
        val langue = contexte.resources.configuration.locales[0]

        with(holder.liaison) {
            titreMouvement.text = if (mouvement.estTransfert) {
                contexte.getString(R.string.porte_monnaie_transfert_titre)
            } else {
                mouvement.titre
            }
            dateMouvement.text = formaterDate(mouvement.date, langue)

            val formatNombre = NumberFormat.getNumberInstance(langue).apply {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }
            val estPositif = mouvement.montantSigné >= 0

            montantMouvement.text = contexte.getString(
                if (estPositif) R.string.porte_monnaie_montant_positif
                else R.string.porte_monnaie_montant_negatif,
                formatNombre.format(abs(mouvement.montantSigné))
            )
            montantMouvement.setTextColor(
                MaterialColors.getColor(
                    montantMouvement,
                    if (estPositif) androidx.appcompat.R.attr.colorPrimary
                    else com.google.android.material.R.attr.colorOnSurface
                )
            )
        }
    }

    /**
     * Transforme une date AAAA-MM-JJ en date lisible selon la langue, par exemple « 21 nov. 2026 ».
     * Retourne la date telle quelle si elle ne peut pas être lue.
     */
    public fun formaterDate(date: String, langue: Locale): String {
        val dateLue = runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).parse(date)
        }.getOrNull() ?: return date

        return DateFormat.getDateInstance(DateFormat.MEDIUM, langue).format(dateLue)
    }
}