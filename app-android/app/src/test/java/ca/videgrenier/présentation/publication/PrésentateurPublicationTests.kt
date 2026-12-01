package ca.videgrenier.présentation.publication

import ca.videgrenier.présentation.modèle.ModèlePublication
import ca.videgrenier.présentation.modèle.RésultatSélectionPhoto
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.Mockito
import ca.videgrenier.présentation.modèle.OptionsPublication
import kotlinx.coroutines.test.TestCoroutineScheduler
import ca.videgrenier.domaine.entité.BrouillonPublication
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État

class PrésentateurPublicationTests {

    /** Crée les options de publication avec toutes les valeurs des enums, dans leur ordre. */
    fun créerOptions(): OptionsPublication = OptionsPublication(
        catégories = Catégorie.entries,
        tailles = Taille.entries,
        états = État.entries,
        genres = Genre.entries
    )

    /** Vérifie que le sélecteur est ouvert lorsque l'ajout est autorisé. */
    @Test
    fun `étant donné que le modèle autorise l'ajout de photos lorsque le présentateur reçoit une demande alors la vue ouvre le sélecteur`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        Mockito.`when`(modèle.peutAjouterPhotos()).thenReturn(true)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterDemandeAjoutPhotos()

        Mockito.verify(modèle).peutAjouterPhotos()
        Mockito.verify(vue).ouvrirSélecteurPhotos()

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la limite est affichée lorsque l'ajout est refusé. */
    @Test
    fun `étant donné que la limite de photos est atteinte lorsque le présentateur reçoit une demande alors la vue affiche la limite`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        Mockito.`when`(modèle.peutAjouterPhotos()).thenReturn(false)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterDemandeAjoutPhotos()

        Mockito.verify(modèle).peutAjouterPhotos()
        Mockito.verify(vue).afficherLimitePhotos()
        Mockito.verify(vue, Mockito.never()).ouvrirSélecteurPhotos()

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la vue affiche une photo acceptée par le modèle. */
    @Test
    fun `étant donné une photo valide lorsque le présentateur sélectionne la photo alors la vue affiche la photo`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val photo = "photo1.jpg"

        Mockito.`when`(modèle.sélectionnerPhoto(photo))
            .thenReturn(RésultatSélectionPhoto.ACCEPTÉE)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        Mockito.`when`(modèle.obtenirPhotosSélectionnées()).thenReturn(listOf(photo))
        présentateur.traiterSélectionPhoto(photo)

        Mockito.verify(modèle).sélectionnerPhoto(photo)
        Mockito.verify(vue).afficherPhotosSélectionnées(listOf(photo))

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la vue signale une photo déjà sélectionnée. */
    @Test
    fun `étant donné une photo déjà sélectionnée lorsque le présentateur sélectionne cette photo alors la vue signale le doublon`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val photo = "photo1.jpg"

        Mockito.`when`(modèle.sélectionnerPhoto(photo))
            .thenReturn(RésultatSélectionPhoto.DOUBLON)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterSélectionPhoto(photo)

        Mockito.verify(modèle).sélectionnerPhoto(photo)
        Mockito.verify(vue).afficherPhotoDoublon()
        Mockito.verify(vue, Mockito.never())
            .afficherPhotosSélectionnées(Mockito.anyList())

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la vue signale la limite de photos atteinte. */
    @Test
    fun `étant donné que la limite de photos est atteinte lorsque le présentateur sélectionne une photo alors la vue affiche la limite`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val photo = "photo6.jpg"

        Mockito.`when`(modèle.sélectionnerPhoto(photo))
            .thenReturn(RésultatSélectionPhoto.LIMITE_ATTEINTE)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterSélectionPhoto(photo)

        Mockito.verify(modèle).sélectionnerPhoto(photo)
        Mockito.verify(vue).afficherLimitePhotos()
        Mockito.verify(vue, Mockito.never())
            .afficherPhotosSélectionnées(Mockito.anyList())

        Mockito.verify(vue).supprimerPhotoCapturéeRefusée(photo)
        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la vue signale une photo invalide. */
    @Test
    fun `étant donné une photo invalide lorsque le présentateur sélectionne la photo alors la vue signale une erreur`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val photo = ""

        Mockito.`when`(modèle.sélectionnerPhoto(photo))
            .thenReturn(RésultatSélectionPhoto.INVALIDE)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterSélectionPhoto(photo)

        Mockito.verify(modèle).sélectionnerPhoto(photo)
        Mockito.verify(vue).afficherPhotoInvalide()
        Mockito.verify(vue, Mockito.never())
            .afficherPhotosSélectionnées(Mockito.anyList())

        Mockito.verify(vue).supprimerPhotoCapturéeRefusée(photo)
        présentateur.traiterDestructionVue()
    }

    /** Vérifie la transmission de plusieurs photos valides au modèle. */
    @Test
    fun `étant donné plusieurs photos valides lorsque le présentateur les sélectionne alors le modèle reçoit les photos`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val photos = listOf("photo1.jpg", "photo2.jpg")

        Mockito.`when`(modèle.sélectionnerPhotos(photos))
            .thenReturn(
                listOf(
                    RésultatSélectionPhoto.ACCEPTÉE,
                    RésultatSélectionPhoto.ACCEPTÉE
                )
            )

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        Mockito.`when`(modèle.obtenirPhotosSélectionnées()).thenReturn(photos)
        présentateur.traiterSélectionPhotos(photos)

        Mockito.verify(modèle).sélectionnerPhotos(photos)
        Mockito.verify(vue).afficherPhotosSélectionnées(photos)

        présentateur.traiterDestructionVue()
    }

    /** Vérifie qu'une sélection vide ne provoque aucun affichage. */
    @Test
    fun `étant donné une liste de photos vide lorsque le présentateur reçoit la sélection alors la vue ne reçoit aucun appel`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val photos = emptyList<String>()

        Mockito.`when`(modèle.sélectionnerPhotos(photos))
            .thenReturn(emptyList())

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterSélectionPhotos(photos)

        Mockito.verify(modèle).sélectionnerPhotos(photos)
        Mockito.verifyNoInteractions(vue)

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la limite de photos est prioritaire sur les autres erreurs. */
    @Test
    fun `étant donné plusieurs erreurs de sélection lorsque la limite est atteinte alors la vue affiche uniquement la limite`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val photos = listOf("photo1.jpg", "photo6.jpg", "")

        Mockito.`when`(modèle.sélectionnerPhotos(photos))
            .thenReturn(
                listOf(
                    RésultatSélectionPhoto.DOUBLON,
                    RésultatSélectionPhoto.LIMITE_ATTEINTE,
                    RésultatSélectionPhoto.INVALIDE
                )
            )

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterSélectionPhotos(photos)

        Mockito.verify(modèle).sélectionnerPhotos(photos)
        Mockito.verify(vue).afficherLimitePhotos()
        Mockito.verifyNoMoreInteractions(vue)

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la vue signale les doublons lors d'une sélection multiple. */
    @Test
    fun `étant donné une sélection multiple contenant un doublon lorsque le présentateur reçoit les photos alors la vue signale le doublon`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val photos = listOf("photo1.jpg", "photo1.jpg")

        Mockito.`when`(modèle.sélectionnerPhotos(photos))
            .thenReturn(
                listOf(
                    RésultatSélectionPhoto.ACCEPTÉE,
                    RésultatSélectionPhoto.DOUBLON
                )
            )

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        Mockito.`when`(modèle.obtenirPhotosSélectionnées()).thenReturn(listOf("photo1.jpg"))
        présentateur.traiterSélectionPhotos(photos)

        Mockito.verify(modèle).sélectionnerPhotos(photos)
        Mockito.verify(vue).afficherPhotoDoublon()
        Mockito.verify(vue).afficherPhotosSélectionnées(listOf("photo1.jpg"))
        Mockito.verifyNoMoreInteractions(vue)

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la vue signale les photos invalides lors d'une sélection multiple. */
    @Test
    fun `étant donné une sélection multiple contenant une photo invalide lorsque le présentateur reçoit les photos alors la vue signale une erreur`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val photos = listOf("photo1.jpg", "")

        Mockito.`when`(modèle.sélectionnerPhotos(photos))
            .thenReturn(
                listOf(
                    RésultatSélectionPhoto.ACCEPTÉE,
                    RésultatSélectionPhoto.INVALIDE
                )
            )

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        Mockito.`when`(modèle.obtenirPhotosSélectionnées()).thenReturn(listOf("photo1.jpg"))
        présentateur.traiterSélectionPhotos(photos)

        Mockito.verify(modèle).sélectionnerPhotos(photos)
        Mockito.verify(vue).afficherPhotoInvalide()
        Mockito.verify(vue).afficherPhotosSélectionnées(listOf("photo1.jpg"))
        Mockito.verifyNoMoreInteractions(vue)

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la demande de suppression est transmise au modèle. */
    @Test
    fun `étant donné une photo sélectionnée lorsque le présentateur demande sa suppression alors le modèle reçoit la demande`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val photo = "photo1.jpg"

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        Mockito.`when`(modèle.obtenirPhotosSélectionnées()).thenReturn(emptyList())
        présentateur.traiterRetraitPhoto(photo)

        Mockito.verify(modèle).supprimerPhoto(photo)
        Mockito.verify(vue).afficherPhotosSélectionnées(emptyList())

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que le présentateur transmet à la vue les photos fournies par le modèle. */
    @Test
    fun `étant donné des photos sélectionnées lorsque le présentateur démarre alors la vue reçoit la liste du modèle`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val photos = listOf("photo1.jpg", "photo2.jpg")

        Mockito.`when`(modèle.obtenirPhotosSélectionnées())
            .thenReturn(photos)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        Mockito.`when`(modèle.obtenirOptionsPublication()).thenReturn(créerOptions())
        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()

        Mockito.verify(vue).afficherPhotosSélectionnées(photos)
        Mockito.verify(modèle).obtenirPhotosSélectionnées()

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que le présentateur transmet à la vue une liste vide lorsqu'aucune photo n'est sélectionnée. */
    @Test
    fun `étant donné aucune photo sélectionnée lorsque le présentateur démarre alors la vue reçoit une liste vide`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        Mockito.`when`(modèle.obtenirPhotosSélectionnées())
            .thenReturn(emptyList())

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        Mockito.`when`(modèle.obtenirOptionsPublication()).thenReturn(créerOptions())
        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()

        Mockito.verify(vue).afficherPhotosSélectionnées(emptyList())
        Mockito.verify(modèle).obtenirPhotosSélectionnées()

        présentateur.traiterDestructionVue()
    }

    /** Vérifie qu'un formulaire valide est enregistré avec les valeurs choisies, puis que la vue retourne au catalogue. */
    @Test
    fun `étant donné un formulaire valide lorsque le présentateur publie alors le modèle enregistre et la vue retourne au catalogue`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val titre = "Chandail"
        val description = "Chandail en bon état"
        val prix = "15"
        val marque = "Nike"

        Mockito.`when`(modèle.obtenirOptionsPublication())
            .thenReturn(créerOptions())

        Mockito.`when`(
            modèle.validerPublication(titre, description, prix, marque)
        ).thenReturn(emptyMap())

        Mockito.`when`(
            modèle.validerSélections(
                Catégorie.HAUTS,
                Taille.M,
                État.BON,
                Genre.FEMME
            )
        ).thenReturn(emptyMap())

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()

        présentateur.traiterPublication(titre, description, prix, 0, 2, 2, marque, 0)

        testScheduler.advanceUntilIdle()

        Mockito.verify(vue).effacerErreurs()

        Mockito.verify(modèle)
            .validerPublication(titre, description, prix, marque)

        Mockito.verify(modèle).validerSélections(
            Catégorie.HAUTS,
            Taille.M,
            État.BON,
            Genre.FEMME
        )

        Mockito.verify(modèle).publierArticle(
            titre,
            description,
            prix,
            Catégorie.HAUTS,
            Taille.M,
            État.BON,
            marque,
            Genre.FEMME
        )

        Mockito.verify(vue).retournerAuCatalogue()

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que les erreurs des champs et des listes sont affichées sans enregistrer la publication. */
    @Test
    fun `étant donné un formulaire invalide lorsque le présentateur publie alors la vue affiche les erreurs`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val erreursChamps = mapOf(
            "titre" to "publication_erreur_titre",
            "description" to "publication_erreur_description",
            "prix" to "publication_erreur_prix",
            "photos" to "publication_erreur_photos",
            "marque" to "publication_erreur_marque"
        )

        val erreursSélections = mapOf(
            "catégorie" to "publication_erreur_selection",
            "taille" to "publication_erreur_selection",
            "état" to "publication_erreur_selection",
            "genre" to "publication_erreur_selection"
        )

        Mockito.`when`(
            modèle.validerPublication("", "", "0", "")
        ).thenReturn(erreursChamps)

        Mockito.`when`(
            modèle.validerSélections(null, null, null, null)
        ).thenReturn(erreursSélections)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterPublication("", "", "0", -1, -1, -1, "", -1)

        testScheduler.advanceUntilIdle()

        Mockito.verify(vue).effacerErreurs()
        Mockito.verify(modèle).validerPublication("", "", "0", "")
        Mockito.verify(modèle).validerSélections(null, null, null, null)

        (erreursChamps + erreursSélections).forEach { (champ, message) ->
            Mockito.verify(vue).afficherErreur(champ, message)
        }

        Mockito.verifyNoMoreInteractions(modèle)
        Mockito.verify(vue, Mockito.never()).retournerAuCatalogue()

        présentateur.traiterDestructionVue()
    }

    /** Vérifie qu'une marque manquante empêche la publication et provoque l'affichage d'une erreur. */
    @Test
    fun `étant donné une marque manquante lorsque le présentateur publie alors la vue affiche une erreur de marque`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val titre = "Chandail"
        val description = "Chandail en bon état"
        val prix = "15"
        val marque = ""

        val options = créerOptions()

        Mockito.`when`(modèle.obtenirOptionsPublication())
            .thenReturn(options)

        Mockito.`when`(
            modèle.validerPublication(titre, description, prix, marque)
        ).thenReturn(
            mapOf("marque" to "publication_erreur_marque")
        )

        Mockito.`when`(
            modèle.validerSélections(
                Catégorie.HAUTS,
                Taille.M,
                État.BON,
                Genre.FEMME
            )
        ).thenReturn(emptyMap())

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()

        présentateur.traiterPublication(titre, description, prix, 0, 2, 2, marque, 0)

        testScheduler.advanceUntilIdle()

        Mockito.verify(modèle).obtenirOptionsPublication()
        Mockito.verify(modèle).obtenirBrouillon()
        Mockito.verify(modèle).obtenirPhotosSélectionnées()

        Mockito.verify(modèle)
            .validerPublication(titre, description, prix, marque)

        Mockito.verify(modèle).validerSélections(
            Catégorie.HAUTS,
            Taille.M,
            État.BON,
            Genre.FEMME
        )

        Mockito.verify(vue).effacerErreurs()

        Mockito.verify(vue).afficherErreur(
            "marque",
            "publication_erreur_marque"
        )

        Mockito.verifyNoMoreInteractions(modèle)

        Mockito.verify(vue, Mockito.never()).retournerAuCatalogue()

        présentateur.traiterDestructionVue()
    }

    /** Vérifie qu'une deuxième demande de publication est ignorée pendant un enregistrement. */
    @Test
    fun `étant donné une publication en cours lorsque le présentateur reçoit une deuxième demande alors une seule publication est enregistrée`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val titre = "Chandail"
        val description = "Chandail en bon état"
        val prix = "15"
        val marque = "Nike"

        Mockito.`when`(modèle.obtenirOptionsPublication())
            .thenReturn(créerOptions())

        Mockito.`when`(
            modèle.validerPublication(titre, description, prix, marque)
        ).thenReturn(emptyMap())

        Mockito.`when`(
            modèle.validerSélections(
                Catégorie.HAUTS,
                Taille.M,
                État.BON,
                Genre.FEMME
            )
        ).thenReturn(emptyMap())

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()

        repeat(2) {
            présentateur.traiterPublication(titre, description, prix, 0, 2, 2, marque, 0)
        }

        testScheduler.advanceUntilIdle()

        Mockito.verify(modèle, Mockito.times(1)).publierArticle(
            titre,
            description,
            prix,
            Catégorie.HAUTS,
            Taille.M,
            État.BON,
            marque,
            Genre.FEMME
        )

        Mockito.verify(modèle, Mockito.times(1))
            .validerPublication(titre, description, prix, marque)

        Mockito.verify(vue, Mockito.times(1)).effacerErreurs()
        Mockito.verify(vue, Mockito.times(1)).retournerAuCatalogue()

        présentateur.traiterDestructionVue()
    }

    /** Vérifie qu'une publication est ignorée lorsque la vue est détachée. */
    @Test
    fun `étant donné une vue détachée lorsque le présentateur reçoit une demande de publication alors aucune publication ne démarre`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterDestructionVue()

        présentateur.traiterPublication(
            "Chandail",
            "Chandail en bon état",
            "15",
            0,
            2,
            2,
            "Nike",
            0
        )

        testScheduler.advanceUntilIdle()

        Mockito.verifyNoInteractions(modèle)
        Mockito.verifyNoInteractions(vue)
    }

    /** Vérifie que les options fournies par le modèle sont affichées par la vue. */
    @Test
    fun `étant donné des options disponibles lorsque le présentateur démarre alors la vue affiche les options`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val options = OptionsPublication(
            catégories = listOf(Catégorie.HAUTS, Catégorie.PANTALONS),
            tailles = listOf(Taille.S, Taille.M, Taille.L),
            états = listOf(État.NEUF, État.BON),
            genres = listOf(Genre.FEMME, Genre.HOMME)
        )

        Mockito.`when`(modèle.obtenirOptionsPublication())
            .thenReturn(options)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterDémarrage()

        testScheduler.advanceUntilIdle()

        Mockito.verify(modèle).obtenirOptionsPublication()
        Mockito.verify(vue).afficherOptions(options)

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la vue reçoit les options même lorsque les listes sont vides. */
    @Test
    fun `étant donné des options vides lorsque le présentateur démarre alors la vue affiche les options vides`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)

        val options = OptionsPublication(
            catégories = emptyList(),
            tailles = emptyList(),
            états = emptyList(),
            genres = emptyList()
        )

        Mockito.`when`(modèle.obtenirOptionsPublication())
            .thenReturn(options)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterDémarrage()

        testScheduler.advanceUntilIdle()

        Mockito.verify(modèle).obtenirOptionsPublication()
        Mockito.verify(vue).afficherOptions(options)

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que le chargement utilise le répartiteur arrière-plan et que l'affichage utilise le répartiteur principal. */
    @Test
    fun `étant donné deux répartiteurs lorsque le présentateur démarre alors le modèle et la vue utilisent les bons répartiteurs`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val planificateurPrincipal = TestCoroutineScheduler()
        val planificateurArrièrePlan = TestCoroutineScheduler()

        val répartiteurPrincipal = StandardTestDispatcher(planificateurPrincipal)
        val répartiteurArrièrePlan = StandardTestDispatcher(planificateurArrièrePlan)

        val options = OptionsPublication(
            catégories = listOf(Catégorie.HAUTS),
            tailles = listOf(Taille.M),
            états = listOf(État.BON),
            genres = listOf(Genre.FEMME)
        )

        Mockito.`when`(modèle.obtenirOptionsPublication())
            .thenReturn(options)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterDémarrage()

        Mockito.verifyNoInteractions(modèle)
        Mockito.verifyNoInteractions(vue)

        planificateurPrincipal.runCurrent()

        Mockito.verifyNoInteractions(modèle)
        Mockito.verifyNoInteractions(vue)

        planificateurArrièrePlan.runCurrent()

        Mockito.verify(modèle).obtenirOptionsPublication()
        Mockito.verifyNoInteractions(vue)

        planificateurPrincipal.runCurrent()

        Mockito.verify(vue).afficherOptions(options)

        présentateur.traiterDestructionVue()
    }

    /** Vérifie que le détachement annule le chargement des options avant leur récupération. */
    @Test
    fun `étant donné un chargement en cours lorsque la vue est détachée alors le chargement est annulé`() = runTest {

        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)

        val planificateurPrincipal = TestCoroutineScheduler()
        val planificateurArrièrePlan = TestCoroutineScheduler()

        val répartiteurPrincipal = StandardTestDispatcher(planificateurPrincipal)
        val répartiteurArrièrePlan = StandardTestDispatcher(planificateurArrièrePlan)

        val présentateur = PrésentateurPublication(
            vue,
            modèle,
            répartiteurPrincipal,
            répartiteurArrièrePlan
        )

        présentateur.traiterDémarrage()

        planificateurPrincipal.runCurrent()

        présentateur.traiterDestructionVue()

        planificateurArrièrePlan.runCurrent()
        planificateurPrincipal.runCurrent()

        Mockito.verifyNoInteractions(modèle)
        Mockito.verifyNoInteractions(vue)
    }

    /** Vérifie la restauration du brouillon après les options. */
    @Test
    fun `étant donné un brouillon disponible lorsque le présentateur démarre alors les options puis le brouillon sont affichés`() = runTest {
        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)
        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)
        val options = créerOptions()
        Mockito.`when`(modèle.obtenirOptionsPublication()).thenReturn(options)
        val présentateur = PrésentateurPublication(
            vue, modèle, répartiteurPrincipal, répartiteurArrièrePlan
        )
        val brouillon = BrouillonPublication(
            "Chandail", "Bon état", "20", "Nike", Catégorie.HAUTS,
            Taille.M, État.BON, Genre.FEMME, listOf("1.jpg", "2.jpg"), 1000L
        )
        Mockito.`when`(modèle.obtenirBrouillon()).thenReturn(brouillon)
        Mockito.`when`(modèle.obtenirPhotosSélectionnées()).thenReturn(brouillon.photos)
        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()
        val ordre = Mockito.inOrder(modèle, vue)
        ordre.verify(modèle).obtenirOptionsPublication()
        ordre.verify(vue).afficherOptions(options)
        ordre.verify(modèle).obtenirBrouillon()
        ordre.verify(vue).afficherBrouillon(brouillon)
        ordre.verify(vue).afficherPhotosSélectionnées(brouillon.photos)
        présentateur.traiterDestructionVue()
    }

    /** Vérifie qu'aucun brouillon absent ou expiré n'est affiché. */
    @Test
    fun `étant donné aucun brouillon disponible lorsque le présentateur démarre alors les options et les photos vides sont affichées`() = runTest {
        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)
        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)
        val options = créerOptions()
        Mockito.`when`(modèle.obtenirOptionsPublication()).thenReturn(options)
        val présentateur = PrésentateurPublication(
            vue, modèle, répartiteurPrincipal, répartiteurArrièrePlan
        )
        Mockito.`when`(modèle.obtenirBrouillon()).thenReturn(null)
        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()
        Mockito.verify(modèle).obtenirBrouillon()
        Mockito.verify(vue).afficherOptions(options)
        Mockito.verify(vue).afficherPhotosSélectionnées(emptyList())
        Mockito.verifyNoMoreInteractions(vue)
        présentateur.traiterDestructionVue()
    }

    /** Vérifie la transmission des informations du formulaire. */
    @Test
    fun `étant donné un formulaire rempli lorsque le présentateur sauvegarde alors le modèle reçoit les informations`() = runTest {
        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)
        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)
        val options = créerOptions()
        Mockito.`when`(modèle.obtenirOptionsPublication()).thenReturn(options)
        val présentateur = PrésentateurPublication(
            vue, modèle, répartiteurPrincipal, répartiteurArrièrePlan
        )
        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()
        présentateur.traiterSauvegardeBrouillon(
            "Chandail", "Bon état", "20", 0, 2, 2, "Nike", 0
        )
        Mockito.verify(modèle).sauvegarderBrouillon(
            "Chandail", "Bon état", "20", "Nike",
            Catégorie.HAUTS, Taille.M, État.BON, Genre.FEMME
        )
        présentateur.traiterDestructionVue()
    }

    /** Vérifie la sauvegarde d'un formulaire incomplet. */
    @Test
    fun `étant donné un formulaire incomplet lorsque le présentateur sauvegarde alors les informations disponibles sont transmises`() = runTest {
        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)
        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)
        val options = créerOptions()
        Mockito.`when`(modèle.obtenirOptionsPublication()).thenReturn(options)
        val présentateur = PrésentateurPublication(
            vue, modèle, répartiteurPrincipal, répartiteurArrièrePlan
        )
        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()
        présentateur.traiterSauvegardeBrouillon(
            "Chandail", "", "", -1, -1, -1, "", -1
        )
        Mockito.verify(modèle).sauvegarderBrouillon(
            "Chandail", "", "", "", null, null, null, null
        )
        Mockito.verify(modèle).obtenirOptionsPublication()
        Mockito.verify(modèle).obtenirBrouillon()
        Mockito.verify(modèle).obtenirPhotosSélectionnées()
        Mockito.verifyNoMoreInteractions(modèle)
        présentateur.traiterDestructionVue()
    }

    /** Vérifie la conversion des positions hors limites. */
    @Test
    fun `étant donné des positions invalides lorsque le présentateur sauvegarde alors les sélections sont absentes`() = runTest {
        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)
        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)
        val options = créerOptions()
        Mockito.`when`(modèle.obtenirOptionsPublication()).thenReturn(options)
        val présentateur = PrésentateurPublication(
            vue, modèle, répartiteurPrincipal, répartiteurArrièrePlan
        )
        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()
        présentateur.traiterSauvegardeBrouillon(
            "Chandail", "", "", 999, 999, 999, "", 999
        )
        Mockito.verify(modèle).sauvegarderBrouillon(
            "Chandail", "", "", "", null, null, null, null
        )
        Mockito.verify(modèle).obtenirOptionsPublication()
        Mockito.verify(modèle).obtenirBrouillon()
        Mockito.verify(modèle).obtenirPhotosSélectionnées()
        Mockito.verifyNoMoreInteractions(modèle)
        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la sauvegarde est ignorée avant le chargement des options. */
    @Test
    fun `étant donné des options non chargées lorsque le présentateur sauvegarde alors aucune sauvegarde ne démarre`() = runTest {
        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)
        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)
        val options = créerOptions()
        Mockito.`when`(modèle.obtenirOptionsPublication()).thenReturn(options)
        val présentateur = PrésentateurPublication(
            vue, modèle, répartiteurPrincipal, répartiteurArrièrePlan
        )
        présentateur.traiterSauvegardeBrouillon(
            "Chandail", "Bon état", "20", 0, 2, 2, "Nike", 0
        )
        Mockito.verifyNoInteractions(modèle)
        présentateur.traiterDestructionVue()
    }

    /** Vérifie que la sauvegarde est ignorée après le détachement. */
    @Test
    fun `étant donné une vue détachée lorsque le présentateur sauvegarde alors aucune sauvegarde ne démarre`() = runTest {
        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)
        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)
        val options = créerOptions()
        Mockito.`when`(modèle.obtenirOptionsPublication()).thenReturn(options)
        val présentateur = PrésentateurPublication(
            vue, modèle, répartiteurPrincipal, répartiteurArrièrePlan
        )
        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()
        présentateur.traiterDestructionVue()
        présentateur.traiterSauvegardeBrouillon(
            "Chandail", "Bon état", "20", 0, 2, 2, "Nike", 0
        )
        Mockito.verify(modèle).obtenirOptionsPublication()
        Mockito.verify(modèle).obtenirBrouillon()
        Mockito.verify(modèle).obtenirPhotosSélectionnées()
        Mockito.verifyNoMoreInteractions(modèle)
    }

    /** Vérifie que le brouillon ne peut pas être recréé après une publication réussie. */
    @Test
    fun `étant donné une publication réussie lorsque le présentateur sauvegarde alors le brouillon ne peut pas être recréé`() = runTest {
        val vue = Mockito.mock(ContratPublication.Vue::class.java)
        val modèle = Mockito.mock(ModèlePublication::class.java)
        val répartiteurPrincipal = StandardTestDispatcher(testScheduler)
        val répartiteurArrièrePlan = StandardTestDispatcher(testScheduler)
        val options = créerOptions()
        Mockito.`when`(modèle.obtenirOptionsPublication()).thenReturn(options)
        val présentateur = PrésentateurPublication(
            vue, modèle, répartiteurPrincipal, répartiteurArrièrePlan
        )
        Mockito.`when`(modèle.validerPublication("Chandail", "Bon état", "20", "Nike"))
            .thenReturn(emptyMap())
        Mockito.`when`(modèle.validerSélections(Catégorie.HAUTS, Taille.M, État.BON, Genre.FEMME))
            .thenReturn(emptyMap())
        présentateur.traiterDémarrage()
        testScheduler.advanceUntilIdle()
        présentateur.traiterPublication("Chandail", "Bon état", "20", 0, 2, 2, "Nike", 0)
        testScheduler.advanceUntilIdle()
        Mockito.verify(vue).retournerAuCatalogue()
        Mockito.verify(modèle).publierArticle(
            "Chandail", "Bon état", "20", Catégorie.HAUTS,
            Taille.M, État.BON, "Nike", Genre.FEMME
        )
        Mockito.clearInvocations(modèle)
        présentateur.traiterSauvegardeBrouillon(
            "Chandail", "Bon état", "20", 0, 2, 2, "Nike", 0
        )
        Mockito.verifyNoInteractions(modèle)
        présentateur.traiterDestructionVue()
    }
}
