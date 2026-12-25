package be.kichi.personaui.gallery

import be.kichi.personaui.components.motion.PersonaWipeStyle
import be.kichi.personaui.core.color.PersonaPalettePreset
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class PersonaGalleryAppStateTest {

    @Test
    fun `back navigation unwinds from subscreen to originating tab then to catalog tab`() {
        val state = PersonaGalleryAppState()

        state.selectedTab shouldBe PersonaGalleryTab.Catalog
        state.canNavigateBack shouldBe false
        state.navigateBack() shouldBe false

        state.selectTab(PersonaGalleryTab.P5R)
        state.openSubScreen(PersonaGalleryDestination.P5Hub)
        state.canNavigateBack shouldBe true

        // First back returns from P5Hub -> P5R tab (originating tab)
        state.navigateBack() shouldBe true
        state.currentDestination shouldBe PersonaGalleryDestination.Tab(PersonaGalleryTab.P5R)
        state.selectedTab shouldBe PersonaGalleryTab.P5R
        state.canNavigateBack shouldBe true

        // Second back returns from P5R -> Catalog tab
        state.navigateBack() shouldBe true
        state.currentDestination shouldBe PersonaGalleryDestination.Tab(PersonaGalleryTab.Catalog)
        state.selectedTab shouldBe PersonaGalleryTab.Catalog
        state.canNavigateBack shouldBe false
    }

    @Test
    fun `palette wipe style demo tab and budget state updates persist across navigation`() {
        val state = PersonaGalleryAppState()
        state.palette = PersonaPalettePreset.VelvetBlue
        state.wipeStyle = PersonaWipeStyle.StarBurstWipe
        state.monthlyBudget = 3600
        state.reducedMotion = true

        state.selectTab(PersonaGalleryTab.Demos)
        state.selectDemo(PersonaGalleryDemo.Budget)
        state.openSubScreen(PersonaGalleryDestination.CorePrimitives(initialSection = "p5"))
        state.openSubScreen(PersonaGalleryDestination.DataDisplay)
        state.currentDestination shouldBe PersonaGalleryDestination.DataDisplay
        state.selectTab(PersonaGalleryTab.Theme)

        state.selectedTab shouldBe PersonaGalleryTab.Theme
        state.selectedDemo shouldBe PersonaGalleryDemo.Budget
        state.palette shouldBe PersonaPalettePreset.VelvetBlue
        state.wipeStyle shouldBe PersonaWipeStyle.StarBurstWipe
        state.monthlyBudget shouldBe 3600
        state.reducedMotion shouldBe true
    }

    @Test
    fun `filterCatalogSections matches titles keywords and drops empty sections`() {
        val all = defaultCatalogSections()
        filterCatalogSections(all, "   ").size shouldBe 4

        val tableMatch = filterCatalogSections(all, "calendar table")
        tableMatch.size shouldBe 1
        tableMatch.first().id shouldBe "data_viz"
        tableMatch.first().entries.single().destination shouldBe PersonaGalleryDestination.DataDisplay

        val pinMatch = filterCatalogSections(all, "pin")
        pinMatch.size shouldBe 1
        pinMatch.first().id shouldBe "actions_inputs"
        pinMatch.first().entries.single().destination shouldBe PersonaGalleryDestination.AppPatterns

        filterCatalogSections(all, "nonexistent-xyz").isEmpty() shouldBe true
    }
}
