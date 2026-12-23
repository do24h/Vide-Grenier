package ca.videgrenier.domaine.erreur

/**
 * Erreur levée par une source de données, quel que soit son moyen de stockage.
 * Aucune exception propre au JSON, au fichier ou au HTTP ne sort d'une source :
 * la source la convertit toujours en l'un de ces cas.
 */
sealed class ErreurDonnées(message: String? = null) : Exception(message) {

    /** Le serveur ne répond pas ou le réseau est indisponible. */
    class ServeurInaccessible : ErreurDonnées()

    /** Personne n'est connecté, ou la session a expiré. */
    class NonAuthentifié : ErreurDonnées()

    /** La ressource demandée n'existe pas (ex. un article retiré). */
    class Introuvable(message: String? = null) : ErreurDonnées(message)

    /** Les données envoyées sont refusées (ex. un prix négatif). */
    class DonnéeInvalide(message: String? = null) : ErreurDonnées(message)

    /** L'action entre en conflit avec l'état actuel (ex. un article déjà vendu). */
    class Conflit(message: String? = null) : ErreurDonnées(message)

    /** Toute autre erreur que la source ne sait pas classer. */
    class Imprévue : ErreurDonnées()
}