package app.goal.goalpulse.ui.screens.highlight


import app.goal.goalpulse.R

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.goal.goalpulse.data.model.highlight.HighlightMatch
import app.goal.goalpulse.formatScoreBatDate
import app.goal.goalpulse.parseScoreBatTitle
import app.goal.goalpulse.ui.theme.AlertRed
import app.goal.goalpulse.ui.theme.ElectricGreen
import coil.compose.AsyncImage


@Composable
fun HighLightScreen(
    viewModel: HighLightViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    Box(modifier = Modifier.fillMaxSize()) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = ElectricGreen
            )
        } else if (uiState.errorMessage != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.align(Alignment.Center)
            ) {
                Text(uiState.errorMessage!!, color = AlertRed)
            }
        } else if (uiState.highLights.isEmpty()) {
            Text(
                "No highlights available.",
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.highLights) { highlight ->
                    ScoreBatHighlightCard(
                        highlight = highlight,
                        onClicked = {
                            if (highlight.matchviewUrl.isNotEmpty()) {
                                uriHandler.openUri(highlight.matchviewUrl)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ScoreBatHighlightCard(highlight: HighlightMatch, onClicked: () -> Unit) {
    val parsedTitle = parseScoreBatTitle(highlight.title)

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClicked() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.width(140.dp).height(90.dp).clip(RoundedCornerShape(8.dp))
            ) {
                AsyncImage(
                    model = highlight.thumbnail,
                    contentDescription = highlight.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.3f)))

                Surface(
                    modifier = Modifier.align(Alignment.Center).size(32.dp),
                    shape = CircleShape,
                    color = Color.Black.copy(0.6f)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.play),
                        contentDescription = stringResource(R.string.play),
                        tint = Color.White,
                        modifier = Modifier.padding(8.dp)
                    )
                }

            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.flag),
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${highlight.competition} • ${formatScoreBatDate(highlight.date)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Home Team Box
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color.Blue), contentAlignment = Alignment.Center) {
                        Text(parsedTitle.homeShort, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(parsedTitle.homeShort, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)

                    // Score
                    Text(parsedTitle.score, fontWeight = FontWeight.Bold, color = ElectricGreen, fontSize = 14.sp)

                    Text(parsedTitle.awayShort, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)

                    // Away Team Box
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(AlertRed), contentAlignment = Alignment.Center) {
                        Text(parsedTitle.awayShort, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(8.dp))

            }
        }
    }
}