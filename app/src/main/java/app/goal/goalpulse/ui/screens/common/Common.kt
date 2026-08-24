package app.goal.goalpulse.ui.screens.common

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.goal.goalpulse.ui.theme.dimens
import app.goal.goalpulse.R
import app.goal.goalpulse.data.model.Competition
import app.goal.goalpulse.data.model.HighLight
import app.goal.goalpulse.data.model.Match
import app.goal.goalpulse.data.model.MatchStatus
import app.goal.goalpulse.data.model.Team
import app.goal.goalpulse.ui.theme.AlertRed
import app.goal.goalpulse.ui.theme.DMMono
import app.goal.goalpulse.ui.theme.ElectricGreen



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
fun HeroMatchCard(
    modifier: Modifier = Modifier,
    homeTeam: String = "ARS",
    awayTeam: String = "CHE",
    homeScore: String = "2",
    awayScore: String = "1",
    matchTime: String = "67",
    league: String = "PL"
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
                                text = league,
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
                            Text(text = matchTime, color = AlertRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamSection(name = homeTeam, logoColor = AlertRed, label = "AFC")
                    Text(
                        text = "$homeScore - $awayScore",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = app.goal.goalpulse.ui.theme.DMMono,
                            fontSize = 42.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    TeamSection(name = awayTeam, logoColor = Color(0xFF003399), label = "CFC")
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

