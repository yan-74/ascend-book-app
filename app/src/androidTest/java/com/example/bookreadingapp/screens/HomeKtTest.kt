package com.example.bookreadingapp.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bookreadingapp.ui.BookViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
class HomeKtTest{
 @get:Rule
 val composeTestRule = createComposeRule()

 //setup the viewModel, currentBook, and the screen content beforehand
 @Before
 fun setup(){
  val viewModel = BookViewModel()
  viewModel.currentBook = viewModel.bookList.first()

  composeTestRule.setContent {
   Home(
    viewModel = viewModel,
    navController = rememberNavController(),
   )
  }
 }

 //check if title exists and displays correct text
 @Test
 fun homeScreenIntroTest() {
  // https://developer.android.com/develop/ui/compose/accessibility/semantics
  composeTestRule.onNodeWithTag("intro_tag", useUnmergedTree = true)
   .assertExists().assertIsDisplayed()
   .assertTextEquals("Your reading adventure starts here!")
 }

 @Test
 fun homeScreenAddBookButtonTest() {
  composeTestRule.onNodeWithTag("button_tag", useUnmergedTree = true)
   .performScrollTo()
   .assertExists().assertIsDisplayed()
 }

}