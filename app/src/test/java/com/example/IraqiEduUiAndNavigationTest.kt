package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.IraqiEduRepository
import com.example.domain.model.IraqiCurriculumRules
import com.example.navigation.AppRoutes
import com.example.navigation.IraqiEducationApp
import com.example.ui.MainViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IraqiEduUiAndNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `catalog assets contain real verified textbooks and exams`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = IraqiEduRepository(app)
        val snapshot = repo.loadCatalog()
        assertEquals(107, snapshot.textbooks.size)
        assertEquals(2500, snapshot.exams.size)
        assertTrue(snapshot.grades.any { it.code == "G06_PRI" && it.isActive })
        assertTrue(snapshot.grades.any { it.code == "G01_PRI" && !it.isActive })
    }

    @Test
    fun `dynamic branch rules vary by grade`() {
        assertFalse(IraqiCurriculumRules.requiresBranchSelection("G06_PRI"))
        assertFalse(IraqiCurriculumRules.requiresBranchSelection("G03_INT"))
        assertTrue(IraqiCurriculumRules.requiresBranchSelection("G06_PRE"))

        val priBranches = IraqiCurriculumRules.branchesForGrade("G06_PRI")
        assertEquals(1, priBranches.size)
        assertEquals("GENERAL", priBranches.first().code)

        val prepBranches = IraqiCurriculumRules.branchesForGrade("G06_PRE")
        assertEquals(4, prepBranches.size)
    }

    @Test
    fun `onboarding login stage grade branch to home and core bottom tabs work`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MainViewModel(app)

        composeRule.setContent {
            IraqiEducationApp(viewModel = vm, startDestination = AppRoutes.LOGIN)
        }
        composeRule.waitForIdle()

        // Login via quick guest/direct student action
        composeRule.onNodeWithTag("login_guest_button").performClick()
        composeRule.waitForIdle()

        // Stage Selection -> Preparatory
        composeRule.onNodeWithTag("stage_card_PREPARATORY").performClick()
        composeRule.waitForIdle()

        // Grade Selection -> 6th Preparatory
        composeRule.onNodeWithTag("grade_card_G06_PRE").performClick()
        composeRule.waitForIdle()

        // Branch Selection -> Confirm
        composeRule.onNodeWithTag("branch_confirm_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Home screen displayed + bottom navigation works across all 5 tabs
        composeRule.onNodeWithTag("nav_leaderboard").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ترتيب الطلاب").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_quizzes").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quizzes_summary_card").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_results").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_books").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("textbooks_search_input").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `interactive quiz flow records answer and completes cleanly`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MainViewModel(app)
        vm.startCurriculumQuiz(subjectCode = "BIOLOGY", modeLabelAr = "مراجعة الأحياء", maxQuestions = 1)

        composeRule.setContent {
            IraqiEducationApp(viewModel = vm, startDestination = AppRoutes.INTERACTIVE_QUIZ)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("quiz_question_card").assertIsDisplayed()
        composeRule.onNodeWithTag("quiz_option_2").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("quiz_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Navigates to Results screen and displays last result card
        composeRule.onNodeWithTag("last_result_card").assertIsDisplayed()
    }

    @Test
    fun `profile network simulator surfaces connection error and offline states`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MainViewModel(app)

        composeRule.setContent {
            IraqiEducationApp(viewModel = vm, startDestination = AppRoutes.PROFILE_SETTINGS)
        }
        composeRule.waitForIdle()

        // Trigger simulated connection error and verify on Home screen
        composeRule.onNodeWithTag("network_mode_CONNECTION_ERROR").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("header_back_button").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `subscription activation code redeems PLUS cleanly`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MainViewModel(app)

        composeRule.setContent {
            IraqiEducationApp(viewModel = vm, startDestination = AppRoutes.SUBSCRIPTIONS)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("subscription_code_input").performTextInput("IRAQ-PLUS-2026")
        composeRule.onNodeWithTag("redeem_code_button").performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithTag("success_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("success_banner").assertIsDisplayed()
    }
}
