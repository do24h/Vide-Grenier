package ca.videgrenier.présentation

import androidx.annotation.StringRes
import ca.videgrenier.R
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.État

/**
 * Correspondance entre les valeurs limitées d'un article et leur texte dans strings.xml.
 * Les tailles s'écrivent pareil dans toutes les langues : on affiche directement leur nom.
 */
object LibellésArticle {

    /** Retourne la ressource du texte de la catégorie. */
    @StringRes
    public fun libellé(catégorie: Catégorie): Int = when (catégorie) {
        Catégorie.HAUTS -> R.string.categorie_hauts
        Catégorie.PANTALONS -> R.string.categorie_pantalons
        Catégorie.ROBES -> R.string.categorie_robes
        Catégorie.ACCESSOIRES -> R.string.categorie_accessoires
    }

    /** Retourne la ressource du texte de l'état. */
    @StringRes
    public fun libellé(état: État): Int = when (état) {
        État.NEUF -> R.string.etat_neuf
        État.TRÈS_BON -> R.string.etat_tres_bon
        État.BON -> R.string.etat_bon
    }

    /** Retourne la ressource du texte du genre. */
    @StringRes
    public fun libellé(genre: Genre): Int = when (genre) {
        Genre.FEMME -> R.string.genre_femme
        Genre.HOMME -> R.string.genre_homme
        Genre.UNISEXE -> R.string.genre_unisexe
    }
}