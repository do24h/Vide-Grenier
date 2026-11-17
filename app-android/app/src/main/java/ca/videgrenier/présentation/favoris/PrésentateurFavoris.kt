package ca.videgrenier.présentation.favoris

import ca.videgrenier.présentation.modèle.ModèleFavoris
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
) : ContratFavoris.Presentateur {

    private var portée  =
        CoroutineScope(SupervisorJob() + répartiteurPrincipal)
        /**
         * Associe la vue et renouvelle la portée de ses tâches.
         */
        public override fun attacherVue(vue: ContratFavoris.Vue) {
            portée .cancel()
            portée  = CoroutineScope(
                SupervisorJob() + répartiteurPrincipal
            )
            this.vue = vue
        }

        /**
         * Charge les favoris en arrière-plan et actualise la vue sur le fil principal
         */
        public override fun chargerFavoris() {
            portée .launch {
                val articlesFavoris = withContext(répartiteurArrièrePlan)
                {
                    modèleFavoris.listerFavoris().map { article ->
                        ArticleFavoriAffichage(
                            identifiant = article.identifiant,
                            titre = article.titre,
                            prix = article.prix,
                            taille = article.taille,
                            quartier = article.quartier,
                            prixPrecedent = article.prixPrecedent,
                            baisseDePrix = modèleFavoris.aBaisseDePrix(article),
                            photoUri = article.photoUri
                        )
                    }
                }

                vue?.afficherFavoris(articlesFavoris)
                vue?.afficherEtatVide(articlesFavoris.isEmpty())
            }
        }

        /**
         * Demande à la vue d'ouvrir le détail de l'article sélectionné.
         */
        public override fun selectionnerArticle(identifiant: Long) {
            portée.launch {
                vue?.ouvrirDetailArticle(identifiant)
            }
        }

        /**
         * Retire l'article des favoris s'il y figure et actualise la vue.
         */
        public override fun retirerFavori(identifiant: Long) {
            portée .launch {
                withContext(répartiteurArrièrePlan) {
                    modèleFavoris.retirerFavori(identifiant)
                }
                chargerFavoris()
            }
        }

        /**
         * Libère la référence à la vue lorsque son affichage est détruit.
         */
        public override fun detacherVue() {
            portée .cancel()
            vue = null
        }
    }