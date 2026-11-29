package ca.videgrenier.présentation.modèle

interface ModèleRecherche {

    /**
     * Retourne les articles dont le titre ou la marque correspond
     * au mot-clé et qui respectent le filtre sélectionné.
     */
    suspend fun rechercherArticles(
        motClé: String,
        filtre: FiltreCatalogue? = null
    ): List<ArticleCatalogue>
}