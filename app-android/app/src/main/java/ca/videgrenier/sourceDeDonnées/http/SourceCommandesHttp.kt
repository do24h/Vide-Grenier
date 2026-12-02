package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.sourceDeDonnées.SourceCommandes
import org.json.JSONException

class SourceCommandesHttp(
    private val clientHttp: ClientHttp,
    private val registre: RegistreArticles
) : SourceCommandes {

    /** Charge les commandes du membre 1 et convertit les réponses invalides en erreur du domaine. */
    public override suspend fun listerCommandes(): List<EntitéCommande> {
        val corps = clientHttp.get("/commandes")
        return try {
            ConvertisseurCommandeApi.lireCommandes(corps, registre)
        } catch (exception: JSONException) {
            throw ErreurDonnées.Imprévue()
        } catch (exception: IllegalArgumentException) {
            throw ErreurDonnées.Imprévue()
        } catch (exception: ArithmeticException) {
            throw ErreurDonnées.Imprévue()
        }
    }
}
