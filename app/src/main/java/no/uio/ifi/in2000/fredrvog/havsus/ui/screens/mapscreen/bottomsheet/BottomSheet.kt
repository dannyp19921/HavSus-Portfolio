package no.uio.ifi.in2000.team32.prosjekt.ui.screens.mapscreen.bottomsheet

import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team32.prosjekt.model.Resource
import no.uio.ifi.in2000.team32.prosjekt.model.metalerts.Alert
import no.uio.ifi.in2000.team32.prosjekt.ui.screens.alertscreen.ErrorContent
import no.uio.ifi.in2000.team32.prosjekt.ui.screens.alertscreen.ExpandableCard
import no.uio.ifi.in2000.team32.prosjekt.ui.screens.mapscreen.MapViewModel
import no.uio.ifi.in2000.team32.prosjekt.ui.theme.DarkBlue

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BottomSheet(
    mapViewModel: MapViewModel,
    navController: NavController,
    showBottomSheet: MutableState<Boolean>
) {
    val textColor = if (isSystemInDarkTheme()) Color.Unspecified else DarkBlue
    val alertsResource = mapViewModel.alerts.collectAsState()
    val alertList = (alertsResource.value as? Resource.Success)?.data?.listOfAlerts ?: emptyList()
    val hasAlerts = alertList.isNotEmpty()
    val numberOfPages = if (hasAlerts) 3 else 2
    val pagerState = rememberPagerState(initialPage = if (hasAlerts) 1 else 0) { numberOfPages }
    val coroutineScope = rememberCoroutineScope()

    // Funksjonalitet for å klikke på AlertCard og navigere til bottomsheet-page 0
    val navigateToPageZero = {
        if (hasAlerts) {
            coroutineScope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    // PagerState én gang og launche til riktig side når hasAlerts endrer seg
    LaunchedEffect(hasAlerts) {
        pagerState.scrollToPage(if (hasAlerts) 1 else 0)
    }

    if (showBottomSheet.value) {
        ModalBottomSheet(
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
            onDismissRequest = { showBottomSheet.value = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                if (hasAlerts) {
                    val alertData = (alertsResource.value as Resource.Success).data
                    Box(modifier = Modifier.clickable { navigateToPageZero() }) {
                        AlertCard(alertList = alertData)
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(600.dp)
                ) { page ->
                    when {
                        hasAlerts && page == 0 -> AlertPage(mapViewModel, textColor)
                        page == (if (hasAlerts) 1 else 0) -> TableSheet(mapViewModel, navController, textColor)
                        else -> GraphSheet(mapViewModel, navController, textColor)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(top = 8.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(numberOfPages) { page ->
                        val isActive = pagerState.currentPage == page
                        val color = if (isActive)
                            if (isSystemInDarkTheme()) Color.LightGray else Color.DarkGray
                        else
                            if (isSystemInDarkTheme()) Color.DarkGray else Color.LightGray

                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .clip(CircleShape)
                                .background(color)
                                .size(12.dp)
                                .clickable {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(page)
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun AlertPage(mapViewModel: MapViewModel,  textColor: Color) {
    val alertsResource = mapViewModel.alerts.collectAsState()

    Scaffold { innerPadding ->
        when (val alerts = alertsResource.value) {
            is Resource.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .wrapContentSize(Alignment.Center)
                )
            }

            is Resource.Success -> {
                Column {
                    val alertList: List<Alert> = alerts.data.listOfAlerts
                    LazyColumn(
                        modifier = Modifier.padding(innerPadding)  // Apply the padding here
                    ) {
                        items(alertList) { alert ->
                            ExpandableCard(
                                alert
                            ) // Padding for each card
                        }
                    }
                }
            }

            is Resource.Error -> {
                ErrorContent(innerPadding)
            }
        }
    }
}
