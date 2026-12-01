package ca.videgrenier.présentation.favoris

import ca.videgrenier.présentation.modèle.ModèleFavoris
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.présentation.modèle.ModèleDétail

class PrésentateurFavoris(
    private var vue: ContratFavoris.Vue?,
    private val modèleFavoris: ModèleFavoris,
    private val modèleDétail : ModèleDétail,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratFavoris.Présentateur {

    private var portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
    private var favorisAffichés: List<Article> = emptyList()

    /** Associe la vue et renouvelle la portée de ses tâches. */
    override fun attacherVue(vue: ContratFavoris.Vue) {
        portée.cancel()
        portée = CoroutineScope(SupervisorJob() + répartiteurPrincipal)
        this.vue = vue
    }

    /** Traite le démarrage et charge les favoris en arrière-plan, les retient et transmet leurs cartes à la vue. */
    override fun traiterDémarrage() {
        portée.launch {
            try {
                val (favoris, articlesFavoris) = withContext(répartiteurArrièrePlan) {
                    val favoris = modèleFavoris.listerFavoris()
                    val cartes = favoris.map { article ->
                        ArticleFavoriAffichage(
                            titre = article.titre,
                            prix = article.prix,
                            taille = article.taille.name,
                            quartier = article.quartier,
                            prixPrécédent = article.prixPrécédent,
                            baisseDePrix = modèleFavoris.aBaisseDePrix(article),
                            photoUri = article.photoUri
                        )
                    }
                    favoris to cartes
                }
                favorisAffichés = favoris
                vue?.afficherFavoris(articlesFavoris)
                vue?.afficherÉtatVide(articlesFavoris.isEmpty())
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                vue?.afficherErreurFavoris()
            }
        }
    }

    /** Retient l’article affiché à cette position, puis demande à la vue d’ouvrir son détail. */
    override fun traiterSélection(position: Int) {
        val article = favorisAffichés.getOrNull(position) ?: return
        portée.launch {
            modèleDétail.sélectionnerArticle(article)
            vue?.ouvrirDétailArticle()
        }
    }

    /** Traite le retrait en arrière-plan le favori affiché à cette position, puis recharge la liste. */
    override fun traiterRetrait(position: Int) {
        val article = favorisAffichés.getOrNull(position) ?: return
        portée.launch {
            try {
                withContext(répartiteurArrièrePlan) {
                    modèleFavoris.retirerFavori(article)
                }
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                vue?.afficherErreurFavoris()
                return@launch
            }
            traiterDémarrage()
        }
    }

    /** Annule les tâches en cours et libère la référence à la vue. */
    override fun détacherVue() {
        portée.cancel()
        vue = null
    }
}
