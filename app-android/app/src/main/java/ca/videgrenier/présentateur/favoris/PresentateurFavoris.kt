package ca.videgrenier.présentateur.favoris

import ca.videgrenier.modèle.DepotArticles

class PresentateurFavoris(
    private var vue: ContratFavoris.Vue?,
    private val modele: DepotArticles = DepotArticles
) : ContratFavoris.Presentateur {

        /**
         * Associe la vue au Présentateur.
         */
        public override fun attacherVue(vue: ContratFavoris.Vue) {
            this.vue = vue
        }

        /**
         * Charge les favoris du modèle partagé et actualise la vue.
         */
        public override fun chargerFavoris() {
            val articlesFavoris = modele.listerFavoris().map { article ->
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
            if (modele.estFavori(identifiant)) {
                modele.basculerFavori(identifiant)
            }

            chargerFavoris()
        }

        /**
         * Libère la référence à la vue lorsque son affichage est détruit.
         */
        public override fun detacherVue() {
            vue = null
        }
    }