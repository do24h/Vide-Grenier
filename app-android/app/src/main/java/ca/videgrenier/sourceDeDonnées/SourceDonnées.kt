package ca.videgrenier.sourceDeDonnées

/**
 * Ancienne interface unique, gardée le temps de la transition : elle regroupe les sources par domaine.
 * Elle sera supprimée dès que plus rien ne l'utilise.
 */
interface SourceDonnées :
    SourceArticles,
    SourceFavoris,
    SourcePanier,
    SourceUtilisateurs,
    SourcePortefeuille,
    SourceCommandes