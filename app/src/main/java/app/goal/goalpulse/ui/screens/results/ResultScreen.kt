package app.goal.goalpulse.ui.screens.results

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.goal.goalpulse.data.model.liveMatch.LiveMatches
import app.goal.goalpulse.ui.screens.common.ColumnListAndGroupByLeague
import app.goal.goalpulse.ui.screens.common.LiveMatchListItem
import app.goal.goalpulse.ui.theme.dimens
import coil.compose.AsyncImage


@Composable
fun ResultScreen(
    viewModel: ResultViewModel = hiltViewModel(),
    navigateToMatchDetails: (Int) -> Unit
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()


    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        LazyRow(
            contentPadding = PaddingValues(MaterialTheme.dimens.paddingMedium),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(uiState.dateOptions) { index, dateItem ->
                val isSelected = uiState.selectedDateIndex == index
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.onDateSelected(index) },
                    label = {
                        Text(
                            text = dateItem.displayLabel,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {

            if (uiState.matches.isNotEmpty()) {
                ColumnListAndGroupByLeague(
                    isLiveMatch = false,
                    liveMatches = uiState.matches,
                    onClick = navigateToMatchDetails
                )
            }

            else if (!uiState.isLoading && uiState.errorMessage == null) {
                Text(
                    text = "No match results for this date.",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }


            // --- ERROR STATE: Bottom Banner ---
            uiState.errorMessage?.let { error ->
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth(),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.onDateSelected(uiState.selectedDateIndex) }) {
                            Text("Retry", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

    }
}

@Composable
fun LeagueHeader(logoUrl: String, name: String, country: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = logoUrl,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(4.dp))
        Column {
            Text(name.uppercase(), style = MaterialTheme.typography.labelLarge, color = Color.Gray, fontWeight = FontWeight.Bold)
            Text(text = country, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
    }
}

