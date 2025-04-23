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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team32.prosjekt.model.Resource
import no.uio.ifi.in2000.team32.prosjekt.model.locationforecast.getWeatherIconFileName
import no.uio.ifi.in2000.team32.prosjekt.model.metalerts.Alert
import no.uio.ifi.in2000.team32.prosjekt.model.weatherforecast.WeatherForecast
import no.uio.ifi.in2000.team32.prosjekt.ui.screens.alertscreen.ErrorContent
import no.uio.ifi.in2000.team32.prosjekt.ui.screens.alertscreen.ExpandableCard
import no.uio.ifi.in2000.team32.prosjekt.ui.screens.mapscreen.MapViewModel
import no.uio.ifi.in2000.team32.prosjekt.ui.theme.DarkBlue


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BottomSheet(
    mapViewModel: MapViewModel, navController: NavController, showBottomSheet: MutableState<Boolean>
) {

    val alertsResource = mapViewModel.alerts.collectAsState()

    val numberOfPages = 3
    val pagerState = rememberPagerState(initialPage = 1) { numberOfPages }
    val coroutineScope = rememberCoroutineScope()
    val navigateToPageZero = { coroutineScope.launch {
            pagerState.animateScrollToPage(0)
        }
    }

    val textColor = if (isSystemInDarkTheme()) Color.Unspecified else DarkBlue


    ModalBottomSheet(
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),  //Gjør slik at page-indicator-dots alltid ligger over doc eller hjemikon
        onDismissRequest = { showBottomSheet.value = false }, content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navigateToPageZero() }

            ) {
                // ALERT CARD
                when (val alerts = alertsResource.value) {
                    is Resource.Success -> {
                        if (alerts.data.listOfAlerts.isNotEmpty()) {
                            //AlertCard(alertList = alerts.data, navController = navController)
                            AlertCard(alertList = alerts.data)
                        }
                    }

                    else -> Log.w("BottomSheet", "alertsResource does not contain data")
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(700.dp)  // Justert høyde for å passe begge innholdstyper

            ) { page ->

                when (page) {
                    0 -> AlertPage(mapViewModel, textColor)
                    1 -> TableSheet(mapViewModel, navController, textColor)
                    2 -> GraphSheet(mapViewModel, navController, textColor)
                }
            }


            // Pager indicator dots
            Row(
                modifier = Modifier
                    //.navigationBarsPadding()
                    .wrapContentHeight()
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
                    //.padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(numberOfPages) { page ->
                    val currentPageDotColor = if (isSystemInDarkTheme()) Color.LightGray else Color.DarkGray
                    val otherPageDotColor = if (isSystemInDarkTheme()) Color.DarkGray else Color.LightGray

                    val color =
                        if (pagerState.currentPage == page) currentPageDotColor else otherPageDotColor
                    Box(modifier = Modifier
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
        })


}






@Composable
fun AlertPage(mapViewModel: MapViewModel,  textColor: Color) {
    val alertsResource = mapViewModel.alerts.collectAsState()

    Scaffold {innerPadding ->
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

                    /*
                    if (alerts.data.listOfAlerts.isNotEmpty()) {
                        AlertCard(alertList = alerts.data)
                    }

                     */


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