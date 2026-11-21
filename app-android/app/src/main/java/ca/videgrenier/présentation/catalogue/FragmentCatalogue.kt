package ca.videgrenier.présentation.catalogue

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentCatalogueBinding
import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import android.content.res.ColorStateList
import android.graphics.Color
import com.google.android.material.color.MaterialColors
import android.widget.PopupMenu
import ca.videgrenier.présentation.modèle.CritèreClassement
import ca.videgrenier.présentation.modèle.OrdrePrix

class FragmentCatalogue : Fragment(R.layout.fragment_catalogue), ContratCatalogue.Vue {

    private var liaison: FragmentCatalogueBinding? = null
    private var présentateur: ContratCatalogue.Présentateur? = null
    private var adaptateur: AdaptateurCatalogue? = null

    /**
     * Crée le Présentateur, prépare la grille de deux colonnes et charge les articles.
     */
    public override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val liaisonCreee = FragmentCatalogueBinding.bind(view)
        val présentateurCréé = FabriqueDépendances.créerPrésentateurCatalogue(this)

        val adaptateurCréé = AdaptateurCatalogue(présentateurCréé)
        val nombreColonnes = 2

        liaison = liaisonCreee
        présentateur = présentateurCréé
        adaptateur = adaptateurCréé

        liaisonCreee.listeArticles.layoutManager = GridLayoutManager(requireContext(), nombreColonnes)
        liaisonCreee.listeArticles.adapter = adaptateurCréé
        liaisonCreee.boutonTri.setOnClickListener { ouvrirMenuClassement() }
        liaisonCreee.iconeProfil.setOnClickListener { présentateurCréé.choisirProfil() }

        présentateurCréé.chargerArticles()
    }

    /**
     * Ouvre le menu déroulant du classement et transmet l'option choisie au Présentateur.
     */
    public fun ouvrirMenuClassement() {
        val bouton = liaison?.boutonTri ?: return
        val présentateurActuel = présentateur ?: return
        PopupMenu(requireContext(), bouton).apply {
            menuInflater.inflate(R.menu.menu_classement_catalogue, menu)
            setOnMenuItemClickListener { option ->
                when (option.itemId) {
                    R.id.classerCategorie -> présentateurActuel.classerPar(CritèreClassement.CATÉGORIE)
                    R.id.classerTaille -> présentateurActuel.classerPar(CritèreClassement.TAILLE)
                    R.id.classerMarque -> présentateurActuel.classerPar(CritèreClassement.MARQUE)
                    R.id.classerGenre -> présentateurActuel.classerPar(CritèreClassement.GENRE)
                    R.id.prixCroissant -> présentateurActuel.trierPrix(OrdrePrix.CROISSANT)
                    R.id.prixDecroissant -> présentateurActuel.trierPrix(OrdrePrix.DÉCROISSANT)
                    R.id.reinitialiserClassement -> présentateurActuel.reinitialiserClassement()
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
     * Navigue vers le détail de l'article choisi, avec l'argument articleId.
     */
    public override fun ouvrirDétailArticle(identifiant: Long) {
        val arguments = bundleOf("articleId" to identifiant, "origin" to "catalog")
        findNavController().navigate(R.id.action_catalog_to_detail, arguments)
    }

    /**
     * Navigue vers l'écran Profil.
     */
    public override fun ouvrirProfil() {
        findNavController().navigate(R.id.action_catalog_to_profil)
    }

    /**
     * Remplit le bouton de classement avec la couleur principale quand un classement est actif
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