package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Utilisateur

/**
 * Source de l'utilisateur connecté.
 * La source sait qui est connecté : l'identifiant ne sort pas de la couche des données.
 */
interface SourceUtilisateurs {

    /** Retourne l'utilisateur connecté. */
    suspend fun obtenirUtilisateurConnecté(): Utilisateur

    /** Active ou désactive le mode vacances de l'utilisateur connecté. */
    suspend fun modifierModeVacances(estActivé: Boolean)

    /**
     * Retourne les octets de la photo à cette adresse complète.
     * Une source qui ne télécharge pas rend null.
     */
    suspend fun obtenirPhoto(url: String): ByteArray?
}