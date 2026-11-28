package ca.videgrenier.présentation.recherche

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentRechercheBinding
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.présentation.catalogue.AdaptateurCatalogue
import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.présentation.modèle.FiltreCatalogue
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import com.google.android.material.chip.Chip

class FragmentRecherche :
    Fragment(R.layout.fragment_recherche),
    ContratRecherche.Vue {

    private var liaison: FragmentRechercheBinding? = null
    private var présentateur: ContratRecherche.Présentateur? = null
    private var adaptateur: AdaptateurCatalogue? = null
    private val filtresParIdentifiant = mutableMapOf<Int, FiltreCatalogue?>()

    /**
     * Relie la vue au présentateur et initialise les interactions.
     */
    public override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val liaisonCréée = FragmentRechercheBinding.bind(view)
        val présentateurCréé =
            FabriqueDépendances.créerPrésentateurRecherche(this)

        val adaptateurCréé = AdaptateurCatalogue(
            traiterSélectionArticle = présentateurCréé::traiterSélectionArticle,
            traiterFavori = présentateurCréé::traiterFavori,
            traiterAjoutPanier = présentateurCréé::traiterAjoutPanier
        )

        liaison = liaisonCréée
        présentateur = présentateurCréé
        adaptateur = adaptateurCréé

        val nombreColonnes = 2

        liaisonCréée.listeArticles.layoutManager =
            GridLayoutManager(requireContext(), nombreColonnes)

        liaisonCréée.listeArticles.adapter = adaptateurCréé

        initialiserCapsules()

        liaisonCréée.champRecherche.doAfterTextChanged { texte ->
            présentateurCréé.traiterModificationMotClé(
                texte?.toString().orEmpty()
            )
        }

        liaisonCréée.boutonRetour.setOnClickListener {
            présentateurCréé.traiterRetour()
        }

        présentateurCréé.traiterDémarrage()
    }

    /**
     * Initialise les capsules de recherche par genre et catégorie.
     */
    public fun initialiserCapsules() {
        val groupe = liaison?.groupeCategories ?: return

        groupe.removeAllViews()
        filtresParIdentifiant.clear()

        ajouterCapsule(
            R.string.recherche_categorie_toutes,
            null
        )

        ajouterCapsule(
            R.string.recherche_categorie_femmes,
            FiltreCatalogue.ParGenre(Genre.FEMME)
        )

        ajouterCapsule(
            R.string.recherche_categorie_hommes,
            FiltreCatalogue.ParGenre(Genre.HOMME)
        )

        ajouterCapsule(
            R.string.genre_unisexe,
            FiltreCatalogue.ParGenre(Genre.UNISEXE)
        )

        ajouterCapsule(
            R.string.categorie_hauts,
            FiltreCatalogue.ParCatégorie(Catégorie.HAUTS)
        )

        ajouterCapsule(
            R.string.categorie_pantalons,
            FiltreCatalogue.ParCatégorie(Catégorie.PANTALONS)
        )

        ajouterCapsule(
            R.string.categorie_robes,
            FiltreCatalogue.ParCatégorie(Catégorie.ROBES)
        )

        ajouterCapsule(
            R.string.categorie_accessoires,
            FiltreCatalogue.ParCatégorie(Catégorie.ACCESSOIRES)
        )

        afficherFiltreActif(null)
    }

    /**
     * Ajoute une capsule associée à un filtre de recherche.
     */
    public fun ajouterCapsule(
        identifiantTexte: Int,
        filtre: FiltreCatalogue?
    ) {
        val groupe = liaison?.groupeCategories ?: return

        val capsule = Chip(requireContext()).apply {
            id = View.generateViewId()
            text = getString(identifiantTexte)
            isCheckable = true

            setOnClickListener {
                présentateur?.traiterSélectionFiltre(filtre)
            }
        }

        filtresParIdentifiant[capsule.id] = filtre
        groupe.addView(capsule)
    }

    /**
     * Affiche les articles correspondant à la recherche.
     */
    public override fun afficherArticles(
        articles: List<ArticleCatalogue>
    ) {
        adaptateur?.remplacerArticles(articles)
    }

    /**
     * Affiche le nombre de résultats selon la langue active.
     */
    public override fun afficherNombreRésultats(
        nombreArticles: Int
    ) {
        liaison?.nombreResultats?.text = resources.getQuantityString(
            R.plurals.recherche_nombre_resultats,
            nombreArticles,
            nombreArticles
        )
    }

    /**
     * Sélectionne la capsule correspondant au filtre actif.
     */
    public override fun afficherFiltreActif(
        filtre: FiltreCatalogue?
    ) {
        val identifiantCapsule = filtresParIdentifiant.entries
            .firstOrNull { entrée -> entrée.value == filtre }
            ?.key ?: return

        liaison?.groupeCategories?.check(identifiantCapsule)
    }

    /**
     * Affiche ou masque le message d'absence de résultats.
     */
    public override fun afficherAucunArticle(visible: Boolean) {
        liaison?.messageAucunArticle?.visibility =
            if (visible) View.VISIBLE else View.GONE

        liaison?.listeArticles?.visibility =
            if (visible) View.GONE else View.VISIBLE
    }

    /**
     * Ouvre la fiche détaillée de l'article sélectionné.
     */
    public override fun ouvrirDétailArticle() {
        val arguments = bundleOf("origin" to "recherche")

        findNavController().navigate(
            R.id.action_recherche_to_detail,
            arguments
        )
    }

    /**
     * Revient à l'écran précédent du catalogue.
     */
    public override fun revenirAuCatalogue() {
        findNavController().popBackStack()
    }

    /**
     * Détache le présentateur et libère les références à la vue.
     */
    public override fun onDestroyView() {
        présentateur?.détacherVue()
        liaison?.listeArticles?.adapter = null
        présentateur = null
        adaptateur = null
        liaison = null
        filtresParIdentifiant.clear()

        super.onDestroyView()
    }
}