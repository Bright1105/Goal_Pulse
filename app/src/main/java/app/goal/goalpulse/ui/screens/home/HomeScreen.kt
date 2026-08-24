package app.goal.goalpulse.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.goal.goalpulse.R
import app.goal.goalpulse.Utils
import app.goal.goalpulse.data.model.sampleCompetitions
import app.goal.goalpulse.data.model.sampleHighlights
import app.goal.goalpulse.data.model.sampleMatches
import app.goal.goalpulse.data.model.sampleTeams
import app.goal.goalpulse.ui.screens.common.CompactMatchCard
import app.goal.goalpulse.ui.screens.common.CompetitionCard
import app.goal.goalpulse.ui.screens.common.HeroMatchCard
import app.goal.goalpulse.ui.screens.common.HighlightCard
import app.goal.goalpulse.ui.screens.common.TeamCard
import app.goal.goalpulse.ui.theme.ElectricGreen
import app.goal.goalpulse.ui.theme.dimens


@Composable
fun HomeScreen() {

    val greetings = Utils.getGreeting()
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = MaterialTheme.dimens.paddingLarge)
    ) {
        item {
            Spacer(Modifier.height(MaterialTheme.dimens.paddingSmall))
            Text(
                text = greetings,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Follow the football you love.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(0.4f),
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )
            HeroMatchCard()
            Spacer(Modifier.height(24.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = stringResource(R.string.todayFootball), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(text = stringResource(R.string.seeAll), color = ElectricGreen, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(16.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(sampleMatches) {
                    CompactMatchCard(it)
                }
            }
            Spacer(Modifier.height(32.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.latestHighlists), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.seeAll), color = ElectricGreen)
            }
            Spacer(Modifier.height(16.dp))
        }

        items(sampleHighlights) {
            HighlightCard(it)
        }

        item {
            Spacer(Modifier.height(32.dp))
            SectionHeader(stringResource(R.string.popularTeams))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(sampleTeams) {
                    TeamCard(it)
                }
            }

            Spacer(Modifier.height(32.dp))

            SectionHeader(stringResource(R.string.competition))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(sampleCompetitions) {
                    CompetitionCard(it)
                }
            }

            Spacer(Modifier.height(32.dp))

        }
    }
}


@Composable
fun SectionHeader(title: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.seeAll), color = ElectricGreen, fontWeight = FontWeight.SemiBold)
    }
}