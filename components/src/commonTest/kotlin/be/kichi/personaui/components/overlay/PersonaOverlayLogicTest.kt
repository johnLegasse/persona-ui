package be.kichi.personaui.components.overlay

import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import kotlin.test.Test

internal class PersonaOverlayLogicTest {

    @Test
    fun `bottom sheet dismisses past height threshold or brisk downward flick`() {
        shouldDismissBottomSheet(dragOffsetPx = 0f, sheetHeightPx = 400f, lastDragDeltaPx = 0f) shouldBe false
        shouldDismissBottomSheet(dragOffsetPx = 60f, sheetHeightPx = 400f, lastDragDeltaPx = 4f) shouldBe false
        // >= 28% of 400px = 112px triggers dismiss
        shouldDismissBottomSheet(dragOffsetPx = 120f, sheetHeightPx = 400f, lastDragDeltaPx = 2f) shouldBe true
        // Fast downward flick past 32px offset triggers dismiss
        shouldDismissBottomSheet(dragOffsetPx = 40f, sheetHeightPx = 400f, lastDragDeltaPx = 24f) shouldBe true
    }

    @Test
    fun `snackbar host state queues sequentially and resolves action vs dismiss cleanly`() = runBlocking {
        val hostState = PersonaSnackbarHostState()
        hostState.currentSnackbarData.shouldBeNull()

        val firstStarted = CompletableDeferred<Unit>()
        val firstJob = async {
            val res = hostState.showSnackbar(
                message = "Saved",
                actionLabel = "Undo",
                tone = PersonaSnackbarTone.Positive,
            )
            res
        }
        val secondJob = async {
            firstStarted.await()
            hostState.showSnackbar(
                message = "Error",
                tone = PersonaSnackbarTone.Danger,
            )
        }

        // Let firstJob acquire mutex and publish currentSnackbarData
        while (hostState.currentSnackbarData == null) {
            yield()
        }
        firstStarted.complete(Unit)

        val firstData = hostState.currentSnackbarData.shouldNotBeNull()
        firstData.message shouldBe "Saved"
        firstData.actionLabel shouldBe "Undo"
        firstData.performAction()

        firstJob.await() shouldBe PersonaSnackbarResult.ActionPerformed

        while (hostState.currentSnackbarData?.message != "Error") {
            yield()
        }
        val secondData = hostState.currentSnackbarData.shouldNotBeNull()
        secondData.tone shouldBe PersonaSnackbarTone.Danger
        secondData.dismiss()

        secondJob.await() shouldBe PersonaSnackbarResult.Dismissed
        hostState.currentSnackbarData.shouldBeNull()
    }
}
