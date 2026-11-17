package ca.videgrenier.présentation.catalogue

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentCatalogueBinding
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances

class FragmentCatalogue : Fragment(R.layout.fragment_catalogue), ContratCatalogue.Vue {

    private var liaison: FragmentCatalogueBinding? = null
    private var presentateur: ContratCatalogue.Presentateur? = null
    private var adaptateur: AdaptateurCatalogue? = null

    /**
     * Crée le Présentateur, prépare la grille de deux colonnes et charge les articles.
     */
    public override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val liaisonCreee = FragmentCatalogueBinding.bind(view)
        val presentateurCree = PrésentateurCatalogue(
            vue = this,
            sourceDonnees = FabriqueDépendances.sourceDonnees,
            modèleFavoris = FabriqueDépendances.modèleFavoris,
            messageTriPrix = getString(R.string.catalogue_message_tri_prix),
            messageOrdreInitial = getString(R.string.catalogue_message_ordre_initial),
            messageAjoutPanier = getString(R.string.catalogue_message_ajout_panier)
        )
        val adaptateurCree = AdaptateurCatalogue(presentateurCree)
        val nombreColonnes = 2

        liaison = liaisonCreee
        presentateur = presentateurCree
        adaptateur = adaptateurCree

        liaisonCreee.listeArticles.layoutManager = GridLayoutManager(requireContext(), nombreColonnes)
        liaisonCreee.listeArticles.adapter = adaptateurCree
        liaisonCreee.boutonTri.setOnClickListener { presentateurCree.basculerTriParPrix() }

        presentateurCree.chargerArticles()
    }

    /**
     * Affiche la grille d'articles et marque les favoris.
     */
    public override fun afficherArticles(articles: List<Article>, identifiantsFavoris: Set<Long>) {
        adaptateur?.remplacerArticles(articles, identifiantsFavoris)
    }

    /**
     * Navigue vers le détail de l'article choisi, avec l'argument articleId.
     */
    public override fun ouvrirDetailArticle(identifiant: Long) {
        val arguments = bundleOf("articleId" to identifiant, "origin" to "catalog")
        findNavController().navigate(R.id.action_catalog_to_detail, arguments)
    }

    /**
     * Affiche un message court à l'utilisateur.
     */
    public override fun afficherMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    /**
     * Libère le Présentateur, l'adaptateur et la liaison avec la vue.
     */
    public override fun onDestroyView() {
        presentateur?.detacherVue()
        presentateur = null
        adaptateur = null
        liaison = null
        super.onDestroyView()
    }
}