package com.example.bookreadingapp.screens

import com.example.bookreadingapp.R
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

//@Preview(showBackground = true)
@Composable
fun ReadingScreen(navController: NavController,
                  onToggleImmersive: () -> Unit ) { // https://developer.android.com/develop/ui/views/layout/immersive#kotlin (from main)
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = dimensionResource(R.dimen.padding_large))
            .verticalScroll(rememberScrollState())
            // https://developer.android.com/develop/ui/compose/touch-input/pointer-input/tap-and-press
            .clickable { onToggleImmersive() } ){

        Text(text = "Chapter Name", // to change when parsing is done!
            color = MaterialTheme.colorScheme.scrim,
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.screen_top),
                                        bottom = dimensionResource(R.dimen.padding_medium))
        )

        Text(text = "Chapter content placeholder", // also to be changed
            style = MaterialTheme.typography.bodyLarge,
            // https://developer.android.com/reference/kotlin/androidx/compose/ui/text/style/TextAlign
            textAlign = TextAlign.Justify,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
