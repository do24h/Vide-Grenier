package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.sourceDeDonnées.SourcePortefeuille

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

    /** Retourne le solde et le montant en attente (GET /utilisateurs/{id}/portefeuille). */
    public override suspend fun obtenirPortefeuille(): Portefeuille = convertir {
        ConvertisseurPortefeuilleApi.lirePortefeuille(client.get(cheminPortefeuille))
    }

    /**
     * Retourne les mouvements (GET /utilisateurs/{id}/portefeuille/mouvements),
     * titrés avec le nom de l'article de leur commande (GET /commandes).
     */
    public override suspend fun listerMouvements(): List<Mouvement> = convertir {
        val titresCommandes = ConvertisseurPortefeuilleApi.lireTitresCommandes(client.get("/commandes"))
        ConvertisseurPortefeuilleApi.lireMouvements(
            client.get("$cheminPortefeuille/mouvements"),
            titresCommandes
        )
    }

    /**
     * Demande le transfert du montant vers la banque (POST /utilisateurs/{id}/portefeuille/mouvements, type retrait).
     * L'API retire le montant du solde et crée le mouvement ; un montant supérieur au solde donne ErreurDonnées.Conflit.
     */
    public override suspend fun enregistrerTransfert(mouvement: Mouvement) {
        convertir {
            client.post(
                "$cheminPortefeuille/mouvements",
                ConvertisseurPortefeuilleApi.convertirEnJsonRetrait(mouvement.montant)
            )
        }
    }

    /**
     * Exécute une conversion de la réponse de l'API. Le ClientHttp convertit déjà les erreurs
     * HTTP et réseau ; une réponse au JSON inattendu devient ici ErreurDonnées.Imprévue.
     */
    private fun <T> convertir(opération: () -> T): T =
        try {
            opération()
        } catch (erreur: ErreurDonnées) {
            throw erreur
        } catch (exception: Exception) {
            throw ErreurDonnées.Imprévue()
        }

    private companion object {
        /** Utilisateur courant de l'API tant que la connexion n'est pas branchée. */
        const val UTILISATEUR_COURANT = 1
    }
}