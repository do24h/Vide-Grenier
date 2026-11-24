package ca.videgrenier.présentation.modèle

import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlin.math.roundToLong

/**
 * Applique les règles du profil aux données de la source.
 */
class ModèleProfilStandard(
    private val sourceDonnées: SourceDonnées
) : ModèleProfil {

    /** Retourne le profil de l'utilisateur connecté avec son solde arrondi au cent. */
    public override suspend fun obtenirProfil(): ProfilUtilisateur {
        val utilisateur = sourceDonnées.obtenirUtilisateurConnecté()
        val portefeuille = sourceDonnées.obtenirPortefeuille()
        return ProfilUtilisateur(
            prénom = utilisateur.prénom,
            photo = utilisateur.photo,
            solde = (portefeuille.solde * 100).roundToLong() / 100.0,
            modeVacances = utilisateur.modeVacances
        )
    }
}