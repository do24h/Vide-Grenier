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
import androidx.core.content.ContextCompat
import android.content.res.ColorStateList
import ca.videgrenier.présentation.afficherSnackbarErreur

class FragmentRecherche :
    Fragment(R.layout.fragment_recherche),
    ContratRecherche.Vue {

    private var liaison: FragmentRechercheBinding? = null
    private var présentateur: ContratRecherche.Présentateur? = null
    private var adaptateur: AdaptateurCatalogue? = null
    private val filtresParIdentifiant = mutableMapOf<Int, FiltreCatalogue?>()
    private var filtreActif: FiltreCatalogue? = null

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

        liaisonCréée.listeArticles.layoutManager =
            GridLayoutManager(requireContext(), 2)

        liaisonCréée.listeArticles.adapter = adaptateurCréé

        liaisonCréée.listeArticles.visibility = View.GONE
        liaisonCréée.nombreResultats.visibility = View.GONE
        liaisonCréée.messageAucunArticle.visibility = View.GONE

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

    public fun initialiserCapsules() {
        val groupe = liaison?.groupeCategories ?: return

        groupe.removeAllViews()
        filtresParIdentifiant.clear()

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

    public fun ajouterCapsule(
        identifiantTexte: Int,
        filtre: FiltreCatalogue?
    ) {
        val groupe = liaison?.groupeCategories ?: return

        val capsule = Chip(requireContext()).apply {
            id = View.generateViewId()
            text = getString(identifiantTexte)
            isCheckable = true

            chipBackgroundColor = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.paper)
            )

            setTextColor(
                ContextCompat.getColor(requireContext(), R.color.ink)
            )

            chipStrokeColor = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.olive)
            )

            chipStrokeWidth = resources.displayMetrics.density

            setOnCheckedChangeListener { _, estCochée ->
                chipBackgroundColor = ColorStateList.valueOf(
                    ContextCompat.getColor(
                        requireContext(),
                        if (estCochée) R.color.olive else R.color.paper
                    )
                )

                setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        if (estCochée) R.color.white else R.color.ink
                    )
                )
            }

            setOnClickListener {
                présentateur?.traiterSélectionFiltre(
                    if (isChecked) filtre else null
                )
            }
        }

        filtresParIdentifiant[capsule.id] = filtre
        groupe.addView(capsule)
    }

    public override fun afficherArticles(
        articles: List<ArticleCatalogue>
    ) {
        adaptateur?.remplacerArticles(articles)

        liaison?.listeArticles?.visibility =
            if (articles.isEmpty()) View.GONE else View.VISIBLE
    }

    public override fun afficherNombreRésultats(
        nombreArticles: Int
    ) {
        val liaisonActuelle = liaison ?: return

        liaisonActuelle.nombreResultats.text =
            resources.getQuantityString(
                R.plurals.recherche_nombre_resultats,
                nombreArticles,
                nombreArticles
            )

        actualiserVisibilitéNombreRésultats()
    }

    public fun actualiserVisibilitéNombreRésultats() {
        val liaisonActuelle = liaison ?: return

        val rechercheEffectuée =
            !liaisonActuelle.champRecherche.text.isNullOrBlank() ||
                    filtreActif != null

        liaisonActuelle.nombreResultats.visibility =
            if (rechercheEffectuée) View.VISIBLE else View.GONE
    }

    public override fun afficherFiltreActif(
        filtre: FiltreCatalogue?
    ) {
        filtreActif = filtre

        val groupe = liaison?.groupeCategories ?: return

        if (filtre == null) {
            groupe.clearCheck()
        } else {
            val identifiantCapsule = filtresParIdentifiant.entries
                .firstOrNull { entrée -> entrée.value == filtre }
                ?.key

            if (identifiantCapsule != null) {
                groupe.check(identifiantCapsule)
            }
        }

        actualiserVisibilitéNombreRésultats()
    }

    public override fun afficherAucunArticle(visible: Boolean) {
        liaison?.messageAucunArticle?.visibility =
            if (visible) View.VISIBLE else View.GONE

        if (visible) {
            liaison?.listeArticles?.visibility = View.GONE
        } else if (adaptateur?.itemCount ?: 0 > 0) {
            liaison?.listeArticles?.visibility = View.VISIBLE
        }
    }

    public override fun ouvrirDétailArticle() {
        val arguments = bundleOf("origin" to "recherche")

        findNavController().navigate(
            R.id.action_recherche_to_detail,
            arguments
        )
    }

    public override fun revenirAuCatalogue() {
        findNavController().popBackStack()
    }

    /** Affiche le message d'une erreur du domaine en bas de l'écran. */
    public override fun afficherMessageErreur(message: Int) = afficherSnackbarErreur(message)

    public override fun onDestroyView() {
        présentateur?.détacherVue()
        liaison?.listeArticles?.adapter = null

        présentateur = null
        adaptateur = null
        liaison = null
        filtreActif = null
        filtresParIdentifiant.clear()

        super.onDestroyView()
    }
}
