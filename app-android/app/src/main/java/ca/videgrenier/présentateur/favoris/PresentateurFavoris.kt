package ca.videgrenier.présentateur.favoris

import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
class PresentateurFavoris(
    private var vue: ContratFavoris.Vue?,
    private val sourceDonnees: SourceDonnées
) : ContratFavoris.Presentateur {

    private var portee =
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        /**
         * Associe la vue au Présentateur.
         */
        public override fun attacherVue(vue: ContratFavoris.Vue) {
            portee.cancel()
            portee = CoroutineScope(
                SupervisorJob() + Dispatchers.Main.immediate
            )
            this.vue = vue
        }

        /**
         * Charge les favoris du modèle partagé et actualise la vue.
         */
        public override fun chargerFavoris() {
            portee.launch {
                val articlesFavoris = sourceDonnees.listerFavoris().map { article ->
                    ArticleFavoriAffichage(
                        identifiant = article.identifiant,
                        titre = article.titre,
                        prix = article.prix,
                        taille = article.taille,
                        quartier = article.quartier,
                        prixPrecedent = article.prixPrecedent,
                        baisseDePrix = article.aBaisseDePrix(),
                        photoUri = article.photoUri
                    )
                }

                vue?.afficherFavoris(articlesFavoris)
                vue?.afficherEtatVide(articlesFavoris.isEmpty())
            }
        }

        /**
         * Demande à la vue d'ouvrir le détail de l'article sélectionné.
         */
        public override fun selectionnerArticle(identifiant: Long) {
            vue?.ouvrirDetailArticle(identifiant)
        }

        /**
         * Retire l'article des favoris s'il y figure et actualise la vue.
         */
        public override fun retirerFavori(identifiant: Long) {
            portee.launch {
                if (sourceDonnees.estFavori(identifiant)) {
                    sourceDonnees.basculerFavori(identifiant)
                }

                chargerFavoris()
            }
        }

        /**
         * Libère la référence à la vue lorsque son affichage est détruit.
         */
        public override fun detacherVue() {
            portee.cancel()
            vue = null
        }
    }