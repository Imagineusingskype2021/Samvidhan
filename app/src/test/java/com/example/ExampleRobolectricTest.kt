package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.Question
import com.example.data.model.QuestionOption
import com.example.data.model.QuestionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Samvidhan", appName)
    }

    @Test
    fun `test MCQ question evaluation`() {
        val q = Question(
            id = "q1",
            text = "Which article guarantees right to equality?",
            type = QuestionType.MCQ,
            options = listOf(
                QuestionOption("a", "Article 14"),
                QuestionOption("b", "Article 21")
            ),
            correctAnswers = listOf("a"),
            explanation = "Article 14 ensures equality before law.",
            articleRef = "Article 14",
            category = "Fundamental Rights"
        )
        assertTrue(q.evaluate(listOf("a")))
        assertFalse(q.evaluate(listOf("b")))
        assertFalse(q.evaluate(listOf("a", "b")))
    }

    @Test
    fun `test SATA question evaluation requires all correct answers`() {
        val q = Question(
            id = "q2",
            text = "Select all fundamental rights under Part III:",
            type = QuestionType.SATA,
            options = listOf(
                QuestionOption("a", "Right to Equality"),
                QuestionOption("b", "Right to Freedom"),
                QuestionOption("c", "Right to Property")
            ),
            correctAnswers = listOf("a", "b"),
            explanation = "Right to Property is now a legal right under 300A.",
            articleRef = "Part III",
            category = "Fundamental Rights"
        )
        assertTrue(q.evaluate(listOf("a", "b")))
        assertTrue(q.evaluate(listOf("b", "a"))) // order independent
        assertFalse(q.evaluate(listOf("a"))) // incomplete
        assertFalse(q.evaluate(listOf("a", "b", "c"))) // incorrect option included
    }

    @Test
    fun `test Fill in the Blank evaluation with normalization`() {
        val q = Question(
            id = "q3",
            text = "Who is the Father of the Constitution?",
            type = QuestionType.FILL_BLANK,
            correctAnswers = listOf("Dr. B.R. Ambedkar", "B.R. Ambedkar", "Ambedkar"),
            explanation = "Dr. Ambedkar was Drafting Committee Chairman.",
            articleRef = "Drafting Committee",
            category = "Preamble & Amendments"
        )
        assertTrue(q.evaluate(listOf("Dr. B.R. Ambedkar")))
        assertTrue(q.evaluate(listOf("dr br ambedkar"))) // case & dot insensitive
        assertTrue(q.evaluate(listOf("Ambedkar")))
        assertFalse(q.evaluate(listOf("Nehru")))
    }
}
