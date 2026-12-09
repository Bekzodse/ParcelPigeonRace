package com.parcelpigeon.race.ui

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.parcelpigeon.race.R
import com.parcelpigeon.race.ui.theme.BackgroundGray
import com.parcelpigeon.race.ui.theme.CardSurface
import com.parcelpigeon.race.ui.theme.DisabledButtonBackground
import com.parcelpigeon.race.ui.theme.DisabledButtonContent
import com.parcelpigeon.race.ui.theme.ErrorSurface
import com.parcelpigeon.race.ui.theme.ErrorText
import com.parcelpigeon.race.ui.theme.ParcelPigeonRaceTheme
import com.parcelpigeon.race.ui.theme.PlaceholderSurface
import com.parcelpigeon.race.ui.theme.PrimaryGreen
import com.parcelpigeon.race.ui.theme.TextPrimary
import com.parcelpigeon.race.ui.theme.TextSecondary

@Composable
fun ParcelPigeonScreen(
    uiState: RaceUiState,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = BackgroundGray
    ) {
        if (!uiState.hasStarted) {
            EmptyStateContent(
                onRunLoadingClick = onStartClick,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )
        } else {
            RaceListContent(
                uiState = uiState,
                onRunAgainClick = onStartClick,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )
        }
    }
}

@Composable
private fun EmptyStateContent(
    onRunLoadingClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = CardSurface,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.empty_prompt),
                    fontSize = 15.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                RaceActionButton(
                    text = stringResource(R.string.run_loading),
                    enabled = true,
                    onClick = onRunLoadingClick
                )
            }
        }
    }
}

@Composable
private fun RaceListContent(
    uiState: RaceUiState,
    onRunAgainClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        Text(
            text = stringResource(R.string.app_name),
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            uiState.items.forEach { slot ->
                key(slot.index) {
                    ImageSlotCard(slot = slot)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        TotalTimeRow(
            isRunning = uiState.isRunning,
            totalTimeSeconds = uiState.totalTimeSeconds
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            RaceActionButton(
                text = stringResource(R.string.run_again),
                enabled = !uiState.isRunning,
                onClick = onRunAgainClick
            )
        }
    }
}

@Composable
private fun ImageSlotCard(
    slot: ImageSlotUiState,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SlotThumbnail(status = slot.status, contentDescription = slot.label)

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = slot.label,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (val status = slot.status) {
                        ImageRowStatus.Fetching -> {
                            Text(
                                text = stringResource(R.string.fetching),
                                fontSize = 14.sp,
                                color = TextSecondary
                            )
                        }

                        is ImageRowStatus.Completed -> {
                            Text(
                                text = formatFileSizeMb(status.sizeBytes),
                                fontSize = 14.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = formatDurationSeconds(status.durationSeconds),
                                fontSize = 14.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }

                        is ImageRowStatus.Failed -> {
                            Text(
                                text = status.message,
                                fontSize = 13.sp,
                                color = ErrorText,
                                maxLines = 1,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(
                                text = formatDurationSeconds(status.durationSeconds),
                                fontSize = 14.sp,
                                color = ErrorText,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotThumbnail(
    status: ImageRowStatus,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val boxModifier = modifier
        .size(52.dp)
        .clip(RoundedCornerShape(8.dp))

    when (status) {
        ImageRowStatus.Fetching -> {
            Box(
                modifier = boxModifier.background(PlaceholderSurface),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = PrimaryGreen
                )
            }
        }

        is ImageRowStatus.Completed -> {
            val context = LocalContext.current
            val request = remember(status.payload) {
                ImageRequest.Builder(context)
                    .data(status.payload.bytes)
                    .memoryCacheKey(status.payload.cacheKey)
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = boxModifier.background(PlaceholderSurface)
            )
        }

        is ImageRowStatus.Failed -> {
            Box(
                modifier = boxModifier.background(ErrorSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ErrorText
                )
            }
        }
    }
}

@Composable
private fun TotalTimeRow(
    isRunning: Boolean,
    totalTimeSeconds: Double?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.total_time_label),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        Text(
            text = if (isRunning || totalTimeSeconds == null) {
                stringResource(R.string.total_time_pending)
            } else {
                formatDurationSeconds(totalTimeSeconds)
            },
            fontSize = 15.sp,
            color = TextSecondary
        )
    }
}

@Composable
private fun RaceActionButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryGreen,
            contentColor = Color.White,
            disabledContainerColor = DisabledButtonBackground,
            disabledContentColor = DisabledButtonContent
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 3.dp,
            disabledElevation = 0.dp
        ),
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 13.dp)
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStatePreview() {
    ParcelPigeonRaceTheme {
        ParcelPigeonScreen(
            uiState = RaceUiState(),
            onStartClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FetchingStatePreview() {
    ParcelPigeonRaceTheme {
        ParcelPigeonScreen(
            uiState = RaceUiState(
                hasStarted = true,
                isRunning = true,
                items = (0 until 6).map { index ->
                    ImageSlotUiState(index = index, label = "Image#${index + 1}")
                }
            ),
            onStartClick = {}
        )
    }
}
