package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.sourceDeDonnées.SourcePortefeuille
import org.json.JSONException

/**
 * Source du porte-monnaie branchée sur l'API Vide Grenier.
 * Elle rend des entités du domaine : le JSON de l'API ne sort pas d'ici.
 * Elle ne change pas de fil d'exécution : les présentateurs appellent les modèles en arrière-plan.
 */
class SourcePortefeuilleHttp(
    private val client: ClientHttp,
    private val identifiantUtilisateur: Int = UTILISATEUR_COURANT
) : SourcePortefeuille {

    private val cheminPortefeuille: String
        get() = "/utilisateurs/$identifiantUtilisateur/portefeuille"

    /** Retourne le solde et le montant en attente */
    public override suspend fun obtenirPortefeuille(): Portefeuille {
        try {
            return ConvertisseurPortefeuilleApi.lirePortefeuille(client.get(cheminPortefeuille))
        } catch (e: JSONException) {
            throw ErreurDonnées.Imprévue()
        } catch (e: IllegalArgumentException) {
            throw ErreurDonnées.Imprévue()
        }
    }

    /**
     * Retourne les mouvements avec le nom de l'article de leur commande
     */
    public override suspend fun listerMouvements(): List<Mouvement> {
        try {
            val titresCommandes = ConvertisseurPortefeuilleApi.lireTitresCommandes(client.get("/commandes"))
            return ConvertisseurPortefeuilleApi.lireMouvements(
                client.get("$cheminPortefeuille/mouvements"),
                titresCommandes
            )
        } catch (e: JSONException) {
            throw ErreurDonnées.Imprévue()
        } catch (e: IllegalArgumentException) {
            throw ErreurDonnées.Imprévue()
        }
    }

    /**
     * Demande le transfert du montant vers la banque
     * L'API retire le montant du solde et crée le mouvement,
     * un montant supérieur au solde donne ErreurDonnées.Conflit
     */
    public override suspend fun enregistrerTransfert(mouvement: Mouvement) {
        try {
            client.post(
                "$cheminPortefeuille/mouvements",
                ConvertisseurPortefeuilleApi.convertirEnJsonRetrait(mouvement.montant)
            )
        } catch (e: JSONException) {
            throw ErreurDonnées.Imprévue()
        }
    }

    private companion object {
        /** Utilisateur courant de l'API tant que la connexion n'est pas branchée. */
        const val UTILISATEUR_COURANT = 1
    }
}