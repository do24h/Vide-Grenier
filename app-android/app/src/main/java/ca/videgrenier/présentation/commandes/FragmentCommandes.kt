package ca.videgrenier.présentation.commandes

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentCommandesBinding
import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.ÉtatCommande
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import com.google.android.material.tabs.TabLayout

class FragmentCommandes : Fragment(R.layout.fragment_commandes), ContratCommandes.Vue {
    private var liaison: FragmentCommandesBinding? = null
    private var présentateur: ContratCommandes.Présentateur? = null
    private var adaptateur: AdaptateurCommandes? = null
    private var actualisationSélection = false

    /** Prépare les cartes et transmet les changements d'onglet et de capsule au présentateur. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val liaisonCréée = FragmentCommandesBinding.bind(view)
        liaison = liaisonCréée
        val présentateurCréé = FabriqueDépendances.créerPrésentateurCommandes(this)
        présentateur = présentateurCréé
        présentateurCréé.attacherVue(this)
        adaptateur = AdaptateurCommandes(viewLifecycleOwner.lifecycleScope)
        liaisonCréée.listeCommandes.layoutManager = LinearLayoutManager(requireContext())
        liaisonCréée.listeCommandes.adapter = adaptateur
        liaisonCréée.boutonRetourCommandes.setOnClickListener { findNavController().navigateUp() }
        liaisonCréée.ongletsCommandes.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            /** Transmet le rôle choisi par l'utilisateur. */
            override fun onTabSelected(onglet: TabLayout.Tab) {
                if (!actualisationSélection) {
                    présentateurCréé.traiterSélectionRôle(
                        if (onglet.position == 0) RôleCommande.VENTE else RôleCommande.ACHAT
                    )
                }
            }
            /** Conserve la sélection lors du retrait d'un autre onglet. */
            override fun onTabUnselected(onglet: TabLayout.Tab) = Unit
            /** Conserve les données lorsqu'un onglet est touché à nouveau. */
            override fun onTabReselected(onglet: TabLayout.Tab) = Unit
        })
        liaisonCréée.filtresCommandes.setOnCheckedStateChangeListener { _, identifiants ->
            if (!actualisationSélection) {
                val état = when (identifiants.firstOrNull()) {
                    R.id.filtre_en_cours -> ÉtatCommande.EN_COURS
                    R.id.filtre_annulees -> ÉtatCommande.ANNULÉE
                    R.id.filtre_finalisees -> ÉtatCommande.FINALISÉE
                    else -> null
                }
                présentateurCréé.traiterSélectionÉtat(état)
            }
        }
        présentateurCréé.traiterDémarrage()
    }

    /** Affiche les cartes fournies par le présentateur et masque une ancienne erreur. */
    override fun afficherCommandes(commandes: List<EntitéCommande>) {
        liaison?.erreurCommandes?.visibility = View.GONE
        adaptateur?.afficherCommandes(commandes)
    }

    /** Synchronise les commandes visuelles sans déclencher un autre chargement. */
    override fun afficherSélection(rôle: RôleCommande, état: ÉtatCommande?) {
        val liaisonActuelle = liaison ?: return
        actualisationSélection = true
        try {
            liaisonActuelle.ongletsCommandes.getTabAt(if (rôle == RôleCommande.VENTE) 0 else 1)?.select()
            liaisonActuelle.filtresCommandes.check(when (état) {
                ÉtatCommande.EN_COURS -> R.id.filtre_en_cours
                ÉtatCommande.ANNULÉE -> R.id.filtre_annulees
                ÉtatCommande.FINALISÉE -> R.id.filtre_finalisees
                null -> R.id.filtre_toutes
            })
        } finally {
            actualisationSélection = false
        }
    }

    /** Affiche le message sans commande uniquement pour une liste vide. */
    override fun afficherÉtatVide(estVide: Boolean) {
        liaison?.messageCommandesVide?.visibility = if (estVide) View.VISIBLE else View.GONE
        liaison?.listeCommandes?.visibility = if (estVide) View.GONE else View.VISIBLE
    }

    /** Cache les résultats précédents et affiche une erreur traduite dans l'écran. */
    override fun afficherErreurCommandes() {
        liaison?.erreurCommandes?.visibility = View.VISIBLE
        liaison?.messageCommandesVide?.visibility = View.GONE
        liaison?.listeCommandes?.visibility = View.GONE
    }

    /** Annule les tâches et libère l'adaptateur ainsi que la liaison. */
    override fun onDestroyView() {
        présentateur?.détacherVue()
        liaison?.listeCommandes?.adapter = null
        présentateur = null
        adaptateur = null
        liaison = null
        super.onDestroyView()
    }
}
