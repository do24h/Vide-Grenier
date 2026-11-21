package ca.videgrenier.présentation.favoris

import ca.videgrenier.présentation.modèle.ModèleFavoris
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PrésentateurFavoris(
    private var vue: ContratFavoris.Vue?,
    private val modèleFavoris: ModèleFavoris,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratFavoris.Présentateur {

    private var portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    /** Associe la vue et renouvelle la portée de ses tâches. */
    override fun attacherVue(vue: ContratFavoris.Vue) {
        portée.cancel()
        portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
        this.vue = vue
    }

    /** Charge les favoris en arrière-plan et transmet le résultat à la vue. */
    override fun chargerFavoris() {
        portée.launch {
            try {
                val articlesFavoris = withContext(répartiteurArrièrePlan) {
                    modèleFavoris.listerFavoris().map { article ->
                        ArticleFavoriAffichage(
                            identifiant = article.identifiant,
                            titre = article.titre,
                            prix = article.prix,
                            taille = article.taille,
                            quartier = article.quartier,
                            prixPrécédent = article.prixPrécédent,
                            baisseDePrix = modèleFavoris.aBaisseDePrix(article),
                            photoUri = article.photoUri
                        )
                    }
                }
                vue?.afficherFavoris(articlesFavoris)
                vue?.afficherÉtatVide(articlesFavoris.isEmpty())
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                vue?.afficherErreurFavoris()
            }
        }
    }

    /** Demande à la vue d’ouvrir le détail de l’article sélectionné. */
    override fun selectionnerArticle(identifiant: Long) {
        portée.launch {
            vue?.ouvrirDétailArticle(identifiant)
        }
    }

    /** Retire le favori en arrière-plan, puis recharge la liste. */
    override fun retirerFavori(identifiant: Long) {
        portée.launch {
            try {
                withContext(répartiteurArrièrePlan) {
                    modèleFavoris.retirerFavori(identifiant)
                }
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                vue?.afficherErreurFavoris()
                return@launch
            }
            chargerFavoris()
        }
    }

    /** Annule les tâches en cours et libère la référence à la vue. */
    override fun détacherVue() {
        portée.cancel()
        vue = null
    }
}
