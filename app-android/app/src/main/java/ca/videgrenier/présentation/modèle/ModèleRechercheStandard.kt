package ca.videgrenier.présentation.modèle

class ModèleRechercheStandard(
    private val modèleCatalogue: ModèleCatalogue
) : ModèleRecherche {

    /**
     * Retourne les articles correspondant au mot-clé
     * et au filtre sélectionné. Le catalogue exclut déjà les articles du vendeur en vacances.
     */
    public override suspend fun rechercherArticles(
        motClé: String,
        filtre: FiltreCatalogue?
    ): List<ArticleCatalogue> {
        val motCléNormalisé = motClé.trim()
        val filtres = listOfNotNull(filtre)

        return modèleCatalogue.listerArticles(filtres = filtres)
            .filter { articleCatalogue ->
                articleCatalogue.article.titre.contains(
                    motCléNormalisé,
                    ignoreCase = true
                ) || articleCatalogue.article.marque.contains(
                    motCléNormalisé,
                    ignoreCase = true
                )
            }
    }
}