package com.example.bookreadingapp.screens

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bookreadingapp.HiltComponentActivity
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.SearchViewModel
import com.example.bookreadingapp.ui.screens.Home
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
//import dagger.hilt.android.testing.HiltComponentActivity
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class HomeKtTest{
 //https://developer.android.com/training/dependency-injection/hilt-testing#multiple-testrules
 @get:Rule(order = 0)
 val hiltRule = HiltAndroidRule(this)

 @get:Rule(order = 1)
 val composeTestRule = createAndroidComposeRule<HiltComponentActivity>()

 private lateinit var viewModel: BookViewModel
 private lateinit var searchViewModel: SearchViewModel
 private lateinit var navController: NavController

 //setup the viewModel, currentBook, and the screen content beforehand
 @Before
 fun setup(){
  //initialize Hilt dependencies
  hiltRule.inject()

  composeTestRule.setContent {
   viewModel = hiltViewModel()
   searchViewModel = hiltViewModel()
   navController = rememberNavController()

      Home(
          navController = navController,
          viewModel = viewModel,
          searchViewModel = searchViewModel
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

// @Test
// fun homeScreenDisplaysBooksTest(){
//  val numBooks = 2
//  composeTestRule.onAllNodesWithTag("book_tag", useUnmergedTree = true)
//   //assert that two books are displayed on app launch
//   .assertCountEquals(numBooks)
// }
}