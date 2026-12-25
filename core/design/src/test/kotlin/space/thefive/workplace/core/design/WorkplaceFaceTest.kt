package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher.Companion.keyIsDefined
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onChildAt
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WorkplaceFaceTest {
    @get:Rule
    val compose = createComposeRule()

    private val look = FaceLook(FaceShape.Cookie9, SoftColour.Lilac)

    @Test
    fun `says the presence in words after the name`() {
        compose.setContent {
            WorkplaceTheme { WorkplaceFace(Face("Design lead", look), presence = Presence.Focusing) }
        }

        compose.onNodeWithContentDescription("Design lead, Focusing").assertExists()
    }

    @Test
    fun `a stack names three faces and says how many more`() {
        val faces = listOf("One", "Two", "Three", "Four", "Five").map { Face(it, look) }
        compose.setContent { WorkplaceTheme { Column { WorkplaceFaceStack(faces) } } }

        compose.onRoot().onChildAt(0).assertContentDescriptionEquals("One, Two, Three, 2 more")
    }

    @Test
    fun `an id keeps its look and ids differ`() {
        assertThat(faceLookFor("member-1")).isEqualTo(faceLookFor("member-1"))
        val looks = (1..200).map { faceLookFor("member-$it") }
        assertThat(looks.map { it.shape }.toSet()).containsExactlyElementsIn(FaceShape.entries)
        assertThat(looks.map { it.colour }.toSet())
            .containsExactlyElementsIn(SoftColour.entries - SoftColour.Urgent)
    }

    @Test
    fun `a person without a photo is named to TalkBack and shows no letters`() {
        compose.setContent { WorkplaceTheme { WorkplaceFace(Face("Design lead", look), presence = Presence.Free) } }

        compose.onNodeWithContentDescription("Design lead, Free").assertExists()
        compose.onAllNodes(keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).assertCountEquals(0)
    }
}
