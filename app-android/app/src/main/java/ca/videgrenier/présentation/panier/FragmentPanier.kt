package ca.videgrenier.présentation.panier

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentPanierBinding
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import com.google.android.material.snackbar.Snackbar
import java.text.NumberFormat

class FragmentPanier : Fragment(R.layout.fragment_panier), ContratPanier.Vue {

    private var liaison: FragmentPanierBinding? = null
    private lateinit var présentateur: ContratPanier.Présentateur
    private var adaptateur: AdaptateurPanier? = null

    /** Initialise la liste, le présentateur et les événements de l'écran. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val liaisonVue = FragmentPanierBinding.bind(view)
        liaison = liaisonVue
        présentateur = FabriqueDépendances.créerPrésentateurPanier(this)
        présentateur.attacherVue(this)
        adaptateur = AdaptateurPanier(présentateur, viewLifecycleOwner.lifecycleScope)
        liaisonVue.listePanier.layoutManager = LinearLayoutManager(requireContext())
        liaisonVue.listePanier.adapter = adaptateur
        liaisonVue.iconeProfil.setOnClickListener {
            findNavController().navigate(R.id.action_global_profil)
        }
    }

    /** Recharge le panier quand l'écran redevient visible. */
    override fun onResume() {
        super.onResume()
        if (::présentateur.isInitialized) {
            présentateur.traiterDémarrage()
        }
    }

    /** Transmet les cartes du panier à l'adaptateur. */
    override fun afficherArticles(articles: List<ArticlePanierAffichage>) {
        adaptateur?.afficherArticles(articles)
    }

    /** Affiche le total fourni par le modèle. */
    override fun afficherTotal(total: Double) {
        val contexte = context ?: return
        val formatNombre = NumberFormat.getNumberInstance(
            contexte.resources.configuration.locales[0]
        ).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        liaison?.montantTotalPanier?.text = contexte.getString(
            R.string.format_prix_article,
            formatNombre.format(total)
        )
    }

    /** Affiche le message vide ou la liste, et masque le total d'un panier vide. */
    override fun afficherÉtatVide(estVide: Boolean) {
        liaison?.messagePanierVide?.visibility = if (estVide) View.VISIBLE else View.GONE
        liaison?.listePanier?.visibility = if (estVide) View.GONE else View.VISIBLE
        liaison?.blocTotalPanier?.visibility = if (estVide) View.GONE else View.VISIBLE
    }

    /** Affiche une erreur du panier dans un message traduit. */
    override fun afficherErreurPanier() {
        val racine = liaison?.root ?: return
        Snackbar.make(racine, R.string.panier_erreur, Snackbar.LENGTH_LONG).show()
    }

    /** Ouvre l'article retenu par le modèle Détail avec son origine Panier. */
    override fun ouvrirDétailArticle() {
        findNavController().navigate(
            R.id.detailFragment,
            bundleOf("origin" to "panier")
        )
    }

    /** Annule les tâches du présentateur et libère les références à la vue. */
    override fun onDestroyView() {
        if (::présentateur.isInitialized) {
            présentateur.détacherVue()
        }
        liaison?.listePanier?.adapter = null
        adaptateur = null
        liaison = null
        super.onDestroyView()
    }
}
