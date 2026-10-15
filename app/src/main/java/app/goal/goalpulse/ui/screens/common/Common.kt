package app.goal.goalpulse.ui.screens.common

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.goal.goalpulse.ui.theme.dimens
import app.goal.goalpulse.R
import app.goal.goalpulse.data.model.Competition
import app.goal.goalpulse.data.model.HighLight
import app.goal.goalpulse.data.model.Match
import app.goal.goalpulse.data.model.MatchStatus
import app.goal.goalpulse.data.model.Team
import app.goal.goalpulse.data.model.liveMatch.LiveMatches
import app.goal.goalpulse.ui.screens.live.LeagueFilter
import app.goal.goalpulse.ui.screens.results.LeagueHeader
import app.goal.goalpulse.ui.theme.AlertRed
import app.goal.goalpulse.ui.theme.DMMono
import app.goal.goalpulse.ui.theme.ElectricGreen
import coil.compose.AsyncImage
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.groupBy


@Composable
fun ColumnListAndGroupByLeague(
    liveMatches: List<LiveMatches> = emptyList(),
    isLiveMatch: Boolean,
    leagueFilters: MutableList<LeagueFilter> = mutableListOf(),
    filteredMatches: List<LiveMatches> = emptyList(),
    selectedLeagueId: Int? = null,
    onSelectedLeagueId: (Int?) -> Unit = {},
    onClick: (Int) -> Unit
) {
    val selectedMatch = if (isLiveMatch) filteredMatches else liveMatches
    val groupMatched = remember(selectedMatch) {
        selectedMatch.groupBy { it.league.id }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = MaterialTheme.dimens.paddingMedium, vertical = 12.dp)
    ) {
        if (isLiveMatch) {
            item {
                Text(
                    text = "SELECT LEAGUE",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Gray.copy(0.6f),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    items(leagueFilters) { filter ->
                        LeagueFilterCard(
                            filter = filter,
                            isSelected = selectedLeagueId == filter.id,
                            onClick = {
                                onSelectedLeagueId(filter.id)
                            }
                        )
                    }
                }
            }

            if (filteredMatches.isEmpty()) {
                item {
                    Box(Modifier.fillParentMaxHeight(0.7f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No matches found", color = Color.Gray)
                    }
                }
            } else {
                groupMatched.forEach { (leagueId, matchesInLeague) ->
                    val firstMatch = matchesInLeague.first()

                    item(key = "header_$leagueId") {
                        LeagueHeader(
                            name = firstMatch.league.name,
                            country = firstMatch.league.country,
                            logoUrl = firstMatch.league.logo
                        )
                    }

                    items(matchesInLeague, key = {it.fixture.id }) { match ->
                        LiveMatchListItem(match = match, onClick = { onClick(match.fixture.id) })
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        } else {
            groupMatched.forEach { (leagueId, matchesInLeague) ->
                val firstMatch = matchesInLeague.first()

                item(key = "header_$leagueId") {
                    LeagueHeader(
                        name = firstMatch.league.name,
                        country = firstMatch.league.country,
                        logoUrl = firstMatch.league.logo
                    )
                }

                items(matchesInLeague, key = {it.fixture.id }) { match ->
                    LiveMatchListItem(match = match, onClick = { onClick(match.fixture.id) })
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }


    }
}

@Composable
fun LeagueFilterCard(
    filter: LeagueFilter,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) ElectricGreen.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface,
        border = if (isSelected) BorderStroke(1.dp, ElectricGreen) else BorderStroke(1.dp, Color.Gray.copy(alpha = 0.1f)),
        modifier = Modifier.width(140.dp).height(70.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon / Logo
            if (filter.icon is Int) {
                Icon(
                    painter = painterResource(filter.icon),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = Color.Unspecified // Keep original earth colors
                )
            } else {
                AsyncImage(
                    model = filter.icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(verticalArrangement = Arrangement.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = filter.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isSelected) ElectricGreen else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    // The Live Dot Indicator
                    if (filter.hasLiveMatch) {
                        Spacer(Modifier.width(4.dp))
                        Box(Modifier.size(4.dp).clip(CircleShape).background(AlertRed))
                    }
                }
                Text(
                    text = "${filter.matchCount} matches",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = DMMono),
                    color = Color.Gray
                )
            }
        }
    }
}

//LiveFilterChip Component
@Composable
fun LiveFilterChip(label: String, count: Int, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) ElectricGreen.copy(0.1f) else MaterialTheme.colorScheme.surface,
        border = if (isSelected) BorderStroke(1.dp, ElectricGreen) else null
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(label, color = if (isSelected) ElectricGreen else Color.Gray)
            Spacer(Modifier.width(6.dp))
            Surface(color = if (isSelected) ElectricGreen else Color.DarkGray, shape = RoundedCornerShape(4.dp)) {
                Text(stringResource(R.string.count), modifier = Modifier.padding(horizontal = 6.dp), color = if (isSelected) Color.Black else Color.White)
            }
        }
    }
}

// LiveMatchListItem Component
@Composable
fun LiveMatchListItem(match: LiveMatches, modifier: Modifier = Modifier, onClick: () -> Unit) {

    val status = match.fixture.status.short
    val isLive = status in listOf("1H", "2H", "HT", "ET", "P", "BT")
    val isEnded = status in listOf("FT", "AET", "PEN")
    val isUpcoming = status == "NS"

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(14.dp),
        border = if (isLive) BorderStroke(1.dp, AlertRed.copy(9.3f)) else null,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isLive) {
                        Surface(
                            color = AlertRed.copy(0.1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                BlinkingDot()
                                Spacer(Modifier.width(6.dp))
                                Text("${match.fixture.status.elapsed}", color = AlertRed, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        val statusLabel = if (isEnded) "FT" else "UPCOMING"
                        Text(statusLabel, style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.width(12.dp))

                    AsyncImage(
                        model = match.league.logo,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(match.league.name, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }

                if (isLive) {
                    Text("Official",  color = ElectricGreen, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamInfo(
                    name = match.teams.home.name,
                    logoUrl = match.teams.home.logo,
                    modifier = Modifier.weight(1f),
                    alignment = Alignment.Start
                )

                if (isUpcoming) {
                    Column {
                        Text("VS", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
                    }
                } else {
                    Text(
                        text = "${match.goals.home ?: 0} - ${match.goals.away ?: 0}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = DMMono),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                TeamInfo(
                    name = match.teams.away.name,
                    logoUrl = match.teams.away.logo,
                    modifier = Modifier.weight(1f),
                    alignment = Alignment.End
                )
            }
        }
    }
}

@Composable
private fun TeamInfo(
    name: String,
    logoUrl: String,
    modifier: Modifier,
    alignment: Alignment.Horizontal
) {
    Column(horizontalAlignment = alignment, modifier = modifier) {
        AsyncImage(
            model = logoUrl,
            contentDescription = name,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun TeamCard(team: Team) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(100.dp)) {
        Card(
            modifier = Modifier.size(100.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.hearth), null,
                    tint = if (team.isFavorite) AlertRed else Color.Gray.copy(0.3f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(16.dp)
                )

                Box(modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)).background(team.color),
                    contentAlignment = Alignment.Center) {
                    Text(team.code, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(team.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CompetitionCard(comp: Competition) {
    Card(
        modifier = Modifier.width(160.dp).height(80.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.flag), null, modifier = Modifier.size(32.dp), tint = Color.Gray)
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(comp.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(comp.country, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }

            Icon(
                painter = painterResource(R.drawable.hearth), null,
                tint = Color.Gray.copy(0.3f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}


@Composable
fun HighlightCard(highlight: HighLight) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
            Image(
                painter = painterResource(R.drawable.stadium),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Surface(
                modifier = Modifier.align(Alignment.Center).size(48.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.background.copy(0.6f)
            ) {
                Icon(painterResource(R.drawable.play), null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(12.dp))
            }

            Surface(
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                shape = RoundedCornerShape(4.dp),
                color = MaterialTheme.colorScheme.background.copy(0.8f)
            ) {
                Text(highlight.duration, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text("${highlight.league} - ${highlight.time}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(35.dp).clip(CircleShape).background(AlertRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = highlight.awayTeamCode, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.width(8.dp))
                Text("${highlight.homeTeamCode} ${highlight.score} ${highlight.awayTeamCode}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.size(35.dp).clip(CircleShape).background(Color.Blue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = highlight.awayTeamCode, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = ElectricGreen.copy(0.1f), shape = RoundedCornerShape(4.dp)) {
                    Text("Official", color = ElectricGreen, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                Text(highlight.source, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}

@Composable
fun CompactMatchCard(match: Match) {
    Card(
        modifier = Modifier.width(180.dp).height(180.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.flag),
                    contentDescription = null,
                    modifier = Modifier.size(MaterialTheme.dimens.iconSizeSmall),
                    tint = Color.Gray
                )
                Spacer(Modifier.width(MaterialTheme.dimens.paddingExtraSmall))
                Text(
                    text = match.league,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(35.dp).clip(CircleShape).background(AlertRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = match.homeTeamCode, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.width(8.dp))
                Text(text = match.homeTeam, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (match.status != MatchStatus.UPCOMING) {
                    Text(text = "${match.homeScore}", fontFamily = DMMono, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(35.dp).clip(CircleShape).background(Color.Blue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = match.awayTeamCode, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.width(8.dp))
                Text(text = match.awayTeam, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (match.status != MatchStatus.UPCOMING) {
                    Text(text = "${match.homeScore}", fontFamily = DMMono, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (match.status == MatchStatus.LIVE) {
                    Surface(
                        color = AlertRed.copy(0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BlinkingDot()
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = match.time, color = AlertRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Text(text = match.time, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.weight(1f))
                    Text(text = "UPCOMING", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun BlinkingDot(
    modifier: Modifier = Modifier,
    color: Color = AlertRed
) {
    val infiniteTransition = rememberInfiniteTransition(label = "blinking")

    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = Modifier.size(6.dp)
            .graphicsLayer(alpha = alpha)
            .clip(CircleShape)
            .background(color)
    )
}


@Composable
fun GoalLoading() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        CircularProgressIndicator(
            color = ElectricGreen,
            modifier = Modifier.size(12.dp)
        )
    }
}
@Composable
fun HeroMatchCard(
    modifier: Modifier = Modifier,
    homeTeam: String = "ARS",
    awayTeam: String = "CHE",
    homeScore: String = "2",
    awayScore: String = "1",
    matchTime: String = "67",
    league: String = "PL",
    liveMatch: LiveMatches
) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(R.drawable.stadium),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier.fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent,
                                MaterialTheme.colorScheme.onBackground.copy(0.8f))
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = MaterialTheme.dimens.paddingMedium),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(top = MaterialTheme.dimens.paddingMedium, bottom = MaterialTheme.dimens.paddingSmall)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.onBackground.copy(0.4f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.flag),
                                contentDescription = null,
                                modifier = Modifier.size(MaterialTheme.dimens.iconSizeSmall)
                            )
                            Spacer(Modifier.width(MaterialTheme.dimens.paddingExtraSmall))
                            Text(
                                text = liveMatch.league.name,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        color = AlertRed.copy(0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BlinkingDot()
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = liveMatch.fixture.status.elapsed.toString(), color = AlertRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamSection(name = liveMatch.teams.home.name, logoColor = AlertRed, label = "AFC")
                    Text(
                        text = "${liveMatch.goals.home} - ${liveMatch.goals.away}",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = app.goal.goalpulse.ui.theme.DMMono,
                            fontSize = 42.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    TeamSection(name = liveMatch.teams.away.name, logoColor = Color(0xFF003399), label = "CFC")
                }
                Spacer(Modifier.height(MaterialTheme.dimens.paddingSmall))
                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(painter = painterResource(R.drawable.play), contentDescription = null, tint = Color.White, modifier = Modifier.size(
                            MaterialTheme.dimens.iconSizeSmall))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = stringResource(R.string.watchLive), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(MaterialTheme.dimens.paddingMedium))
            }
        }


    }
}

@Composable
private fun TeamSection(name: String, logoColor: Color, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(60.dp).clip(CircleShape).background(logoColor),
            contentAlignment = Alignment.Center
        ) {
            Text(text = label, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = name,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

