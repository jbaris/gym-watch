package com.gymwatch.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.CurvedLayout
import androidx.wear.compose.foundation.pager.VerticalPager
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.AnimatedPage
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.VerticalPagerScaffold
import androidx.wear.compose.material3.curvedText
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController

private val HeaderHeight = 40.dp
private val FooterHeight = 30.dp
private val RowHeight = 38.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { GymApp() } }
    }
}

@Composable
fun GymApp() {
    val navController = rememberSwipeDismissableNavController()
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gym", Context.MODE_PRIVATE) }
    var lastDay by remember { mutableIntStateOf(prefs.getInt("last_day", 0)) }
    // No clock: the exercises need the space.
    AppScaffold(timeText = {}) {
        SwipeDismissableNavHost(navController, startDestination = "days") {
            composable("days") {
                DaysScreen(
                    highlighted = lastDay,
                    onDayClick = {
                        lastDay = it
                        prefs.edit().putInt("last_day", it).apply()
                        navController.navigate("day/$it")
                    },
                )
            }
            composable("day/{index}") { entry ->
                val index = entry.arguments?.getString("index")?.toIntOrNull() ?: 0
                BlocksScreen(day = index + 1, blocks = routine[index])
            }
        }
    }
}

@Composable
fun DaysScreen(highlighted: Int, onDayClick: (Int) -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Canvas(Modifier.fillMaxSize()) {
            crescent(angle = 230f, halfSpan = 22f, thickness = 4.dp)
            crescent(angle = 90f, halfSpan = 45f, thickness = 5.dp)
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 25.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
        ) {
            routine.indices.forEach { index ->
                DayPill(day = index + 1, highlighted = index == highlighted, onClick = { onDayClick(index) })
            }
        }
    }
}

@Composable
fun DayPill(day: Int, highlighted: Boolean, onClick: () -> Unit) {
    val fill = if (highlighted) listOf(Color(0xFF0B3A78), Color(0xFF0A1424)) else listOf(Color(0xFF1C2130), Color(0xFF12151E))
    val stripe = if (highlighted) Blue.copy(alpha = 0.45f) else Color(0xFF2A3147)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(fill))
            .drawBehind { stripes(stripe) }
            .border(
                width = if (highlighted) 2.5.dp else 1.dp,
                color = if (highlighted) Blue else Color(0xFF2A3147),
                shape = CircleShape,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(R.drawable.ic_calendar), contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(14.dp))
        Text(stringResource(R.string.day, day), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BlocksScreen(day: Int, blocks: List<List<Exercise>>) {
    val pagerState = rememberPagerState { blocks.size }
    VerticalPagerScaffold(pagerState = pagerState) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            // Swipe or bezel changes the block.
            VerticalPager(state = pagerState) { page ->
                AnimatedPage(pageIndex = page, pagerState = pagerState) {
                    BlockPage(exercises = blocks[page])
                }
            }
            // Outside the pager so they stay still while scrolling.
            Canvas(Modifier.fillMaxSize()) { caps(top = HeaderHeight, bottom = FooterHeight) }
            BlockTitle(day = day, block = pagerState.currentPage + 1)
        }
    }
}

/** Curved title at the top of the bezel. */
@Composable
fun BlockTitle(day: Int, block: Int) {
    val dayText = stringResource(R.string.day_short, day)
    val blockText = stringResource(R.string.block_short, block)
    CurvedLayout(Modifier.fillMaxSize().padding(8.dp)) {
        curvedText(dayText, color = Blue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        curvedText(" | ", color = Blue, fontSize = 18.sp)
        curvedText(blockText, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BlockPage(exercises: List<Exercise>) {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = HeaderHeight, bottom = FooterHeight),
        verticalArrangement = Arrangement.Center,
    ) {
        exercises.forEach { ExerciseRow(it) }
    }
}

@Composable
fun ExerciseRow(exercise: Exercise) {
    val line = Color(0xFF33405A)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(RowHeight)
            .padding(start = 25.dp, end = 27.dp)
            .background(Brush.horizontalGradient(listOf(Color(0xFF10151F), Color.Black)))
            .drawBehind {
                drawRect(
                    Brush.horizontalGradient(listOf(line, line, Color.Transparent)),
                    topLeft = Offset(0f, size.height - 1.dp.toPx()),
                    size = size.copy(height = 1.dp.toPx()),
                )
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(3.dp).height(24.dp).background(Blue, CircleShape))
        Spacer(Modifier.width(5.dp))
        Image(painterResource(exercise.icon), contentDescription = null, modifier = Modifier.size(35.dp))
        Spacer(Modifier.width(7.dp))
        // Long names shrink to fit two lines.
        BasicText(
            text = exercise.name,
            style = MaterialTheme.typography.titleMedium.copy(color = Color.White, lineHeight = 1.1.em),
            maxLines = 2,
            autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 17.sp, stepSize = 0.5.sp),
        )
    }
}
