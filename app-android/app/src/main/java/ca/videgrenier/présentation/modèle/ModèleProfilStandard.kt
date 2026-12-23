package ca.videgrenier.présentation.modèle

import ca.videgrenier.sourceDeDonnées.SourcePortefeuille
import ca.videgrenier.sourceDeDonnées.SourceUtilisateurs

/**
 * Applique les règles du profil aux données de la source.
 */
class ModèleProfilStandard(
    private val sourceUtilisateurs: SourceUtilisateurs,
    private val sourcePortefeuille: SourcePortefeuille
) : ModèleProfil {

    /** Retourne le profil de l'utilisateur connecté avec son solde en cents. */
    public override suspend fun obtenirProfil(): ProfilUtilisateur {
        val utilisateur = sourceUtilisateurs.obtenirUtilisateurConnecté()
        val portefeuille = sourcePortefeuille.obtenirPortefeuille()
        return ProfilUtilisateur(
            prénom = utilisateur.prénom,
            photo = utilisateur.photo,
            solde = portefeuille.solde,
            modeVacances = utilisateur.modeVacances
        )
    }

    /** Demande la photo à la source seulement si le profil en a une. */
    public override suspend fun obtenirPhoto(profil: ProfilUtilisateur): ByteArray? {
        val adresse = profil.photo

        if (adresse.isNullOrBlank()) {
            return null
        }

        return sourceUtilisateurs.obtenirPhoto(adresse)
    }
}