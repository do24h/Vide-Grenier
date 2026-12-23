package ca.videgrenier.présentation.catalogue

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.widget.PopupMenu
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentCatalogueBinding
import ca.videgrenier.présentation.LibellésArticle
import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.présentation.modèle.CritèreClassement
import ca.videgrenier.présentation.modèle.FiltreCatalogue
import ca.videgrenier.présentation.modèle.OrdrePrix
import ca.videgrenier.présentation.modèle.ValeurFiltre
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import com.google.android.material.chip.Chip
import com.google.android.material.color.MaterialColors
import ca.videgrenier.présentation.afficherSnackbarErreur

class FragmentCatalogue : Fragment(R.layout.fragment_catalogue), ContratCatalogue.Vue {

    private var liaison: FragmentCatalogueBinding? = null
    private var présentateur: ContratCatalogue.Présentateur? = null
    private var adaptateur: AdaptateurCatalogue? = null

    /**
     * Crée le Présentateur, prépare la grille de deux colonnes et charge les articles.
     */
    public override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val liaisonCréée = FragmentCatalogueBinding.bind(view)
        val présentateurCréé = FabriqueDépendances.créerPrésentateurCatalogue(this)

        val adaptateurCréé = AdaptateurCatalogue(présentateurCréé)
        val nombreColonnes = resources.getInteger(R.integer.colonnes_catalogue)

        liaison = liaisonCréée
        présentateur = présentateurCréé
        adaptateur = adaptateurCréé

        liaisonCréée.listeArticles.layoutManager = GridLayoutManager(requireContext(), nombreColonnes)
        liaisonCréée.listeArticles.adapter = adaptateurCréé
        liaisonCréée.boutonTri.setOnClickListener { ouvrirMenuClassement() }
        liaisonCréée.iconeProfil.setOnClickListener { présentateurCréé.traiterSélectionProfil() }
        liaisonCréée.boutonRecherche.setOnClickListener { présentateurCréé.traiterSélectionRecherche() }

        présentateurCréé.traiterDémarrage()
    }

    /**
     * Ouvre le menu déroulant des filtres et du classement, et transmet l'option choisie au Présentateur.
     */
    public fun ouvrirMenuClassement() {
        val bouton = liaison?.boutonTri ?: return
        val présentateurActuel = présentateur ?: return
        PopupMenu(requireContext(), bouton).apply {
            menuInflater.inflate(R.menu.menu_classement_catalogue, menu)
            setOnMenuItemClickListener { option ->
                when (option.itemId) {
                    R.id.filtrerCategorie -> présentateurActuel.traiterDemandeValeursFiltre(CritèreClassement.CATÉGORIE)
                    R.id.filtrerTaille -> présentateurActuel.traiterDemandeValeursFiltre(CritèreClassement.TAILLE)
                    R.id.filtrerMarque -> présentateurActuel.traiterDemandeValeursFiltre(CritèreClassement.MARQUE)
                    R.id.filtrerGenre -> présentateurActuel.traiterDemandeValeursFiltre(CritèreClassement.GENRE)
                    R.id.classerCategorie -> présentateurActuel.traiterClassement(CritèreClassement.CATÉGORIE)
                    R.id.classerTaille -> présentateurActuel.traiterClassement(CritèreClassement.TAILLE)
                    R.id.classerMarque -> présentateurActuel.traiterClassement(CritèreClassement.MARQUE)
                    R.id.classerGenre -> présentateurActuel.traiterClassement(CritèreClassement.GENRE)
                    R.id.prixCroissant -> présentateurActuel.traiterTri(OrdrePrix.CROISSANT)
                    R.id.prixDecroissant -> présentateurActuel.traiterTri(OrdrePrix.DÉCROISSANT)
                    R.id.reinitialiserClassement -> présentateurActuel.traiterRéinitialisation()
                    else -> return@setOnMenuItemClickListener false
                }
                true
            }
            show()
        }
    }

    /**
     * Affiche la grille d'articles avec leur état de favori.
     */
    public override fun afficherArticles(articles: List<ArticleCatalogue>) {
        adaptateur?.remplacerArticles(articles)
    }

    /**
     * Ouvre sous le bouton un menu des valeurs du critère, avec leur nombre d'articles,
     * et transmet au Présentateur la position de la valeur choisie.
     */
    public override fun afficherValeursFiltre(valeurs: List<ValeurFiltre>) {
        val bouton = liaison?.boutonTri ?: return
        val présentateurActuel = présentateur ?: return
        PopupMenu(requireContext(), bouton).apply {
            valeurs.forEachIndexed { position, valeur ->
                menu.add(
                    Menu.NONE,
                    position,
                    position,
                    getString(
                        R.string.catalogue_valeur_filtre,
                        texteValeur(valeur.filtre),
                        valeur.nombreArticles
                    )
                )
            }
            setOnMenuItemClickListener { option ->
                présentateurActuel.traiterSélectionValeurFiltre(option.itemId)
                true
            }
            show()
        }
    }

    /**
     * Remplace les capsules par une capsule pour chaque filtre actif, avec un ✕ pour le retirer.
     */
    public override fun afficherFiltresActifs(filtres: List<FiltreCatalogue>) {
        val groupe = liaison?.groupeFiltresActifs ?: return
        groupe.removeAllViews()

        filtres.forEachIndexed { position, filtre ->
            val capsule = Chip(requireContext()).apply {
                text = texteFiltre(filtre)
                isCloseIconVisible = true
                closeIconContentDescription = getString(R.string.catalogue_retirer_filtre, texteFiltre(filtre))
                chipBackgroundColor = ColorStateList.valueOf(
                    MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurface)
                )
                chipStrokeColor = ColorStateList.valueOf(
                    MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary)
                )
                chipStrokeWidth = resources.displayMetrics.density
                setOnCloseIconClickListener { présentateur?.traiterRetraitFiltre(position) }
            }
            groupe.addView(capsule)
        }

        groupe.visibility = if (filtres.isEmpty()) View.GONE else View.VISIBLE
    }

    /**
     * Affiche le message « aucun article » à la place de la grille, ou l'inverse.
     */
    public override fun afficherAucunArticle(visible: Boolean) {
        val liaisonActuelle = liaison ?: return
        liaisonActuelle.messageAucunArticle.visibility = if (visible) View.VISIBLE else View.GONE
        liaisonActuelle.listeArticles.visibility = if (visible) View.GONE else View.VISIBLE
    }

    /**
     * Retourne le texte d'une capsule, par exemple « Catégorie : Hauts ».
     */
    public fun texteFiltre(filtre: FiltreCatalogue): String =
        getString(R.string.catalogue_filtre_actif, nomCritère(filtre.critère), texteValeur(filtre))

    /**
     * Retourne le texte de la valeur d'un filtre, traduit selon la langue du téléphone.
     */
    public fun texteValeur(filtre: FiltreCatalogue): String = when (filtre) {
        is FiltreCatalogue.ParCatégorie -> getString(LibellésArticle.libellé(filtre.catégorie))
        is FiltreCatalogue.ParTaille -> filtre.taille.name
        is FiltreCatalogue.ParMarque -> filtre.marque
        is FiltreCatalogue.ParGenre -> getString(LibellésArticle.libellé(filtre.genre))
    }

    /**
     * Retourne le nom d'un critère, traduit selon la langue du téléphone.
     */
    public fun nomCritère(critère: CritèreClassement): String = getString(
        when (critère) {
            CritèreClassement.CATÉGORIE -> R.string.catalogue_option_categorie
            CritèreClassement.TAILLE -> R.string.catalogue_option_taille
            CritèreClassement.MARQUE -> R.string.catalogue_option_marque
            CritèreClassement.GENRE -> R.string.catalogue_option_genre
        }
    )

    /**
     * Navigue vers le détail de l'article choisi.
     */
    public override fun ouvrirDétailArticle() {
        val arguments = bundleOf("origin" to "catalog")
        findNavController().navigate(R.id.action_catalog_to_detail, arguments)
    }

    /**
     * Navigue vers l'écran Profil.
     */
    public override fun ouvrirProfil() {
        findNavController().navigate(R.id.action_catalog_to_profil)
    }

    /**
     * Navigue vers l'écran de recherche.
     */
    public override fun ouvrirRecherche() {
        findNavController().navigate(R.id.action_catalog_to_recherche)
    }

    /**
     * Remplit le bouton de classement avec la couleur principale quand un classement, un tri ou un filtre est actif.
     */
    public override fun afficherClassementActif(actif: Boolean) {
        val bouton = liaison?.boutonTri ?: return
        val couleurFond = if (actif) {
            MaterialColors.getColor(bouton, androidx.appcompat.R.attr.colorPrimary)
        } else {
            Color.TRANSPARENT
        }
        val couleurTexte = MaterialColors.getColor(
            bouton,
            if (actif) com.google.android.material.R.attr.colorOnPrimary
            else com.google.android.material.R.attr.colorOnSurface
        )
        bouton.backgroundTintList = ColorStateList.valueOf(couleurFond)
        bouton.setTextColor(couleurTexte)
        bouton.iconTint = ColorStateList.valueOf(couleurTexte)
    }

    /** Affiche le message d'une erreur du domaine en bas de l'écran. */
    public override fun afficherMessageErreur(message: Int) = afficherSnackbarErreur(message)

    /**
     * Libère le Présentateur, l'adaptateur et la liaison avec la vue.
     */
    public override fun onDestroyView() {
        présentateur?.détacherVue()
        présentateur = null
        adaptateur = null
        liaison = null
        super.onDestroyView()
    }
}