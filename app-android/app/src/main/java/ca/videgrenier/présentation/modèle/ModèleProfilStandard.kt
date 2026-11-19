package ca.videgrenier.présentation.modèle

import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlin.math.roundToLong

/**
 * Applique les règles du profil aux données de la source.
 */
class ModèleProfilStandard(
    private val sourceDonnées: SourceDonnées,
    private val identifiantUtilisateur: Long
) : ModèleProfil {

    /** Retourne le profil de l'utilisateur connecté avec son solde arrondi au cent. */
    public override suspend fun obtenirProfil(): ProfilUtilisateur {
        val utilisateur = sourceDonnées.obtenirUtilisateur(identifiantUtilisateur)
        val portefeuille = sourceDonnées.obtenirPortefeuille(identifiantUtilisateur)
        return ProfilUtilisateur(
            prenom = utilisateur.prenom,
            photo = utilisateur.photo,
            solde = (portefeuille.solde * 100).roundToLong() / 100.0,
            modeVacances = utilisateur.modeVacances
        )
    }
}