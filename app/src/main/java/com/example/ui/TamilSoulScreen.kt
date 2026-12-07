package com.example.ui

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.EmergencyMessage
import com.example.ui.theme.CrimsonMuted
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.MeshBlue
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.SignalGreenBright
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SosOrange
import com.example.ui.theme.SubtleStroke
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TacticalSurfaceElevated
import com.example.ui.theme.TacticalSurfaceInput
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TamilSoulRoute(
    viewModel: TamilSoulViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onMicPermissionResult(granted)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    LaunchedEffect(state.snackbarEvent) {
        val message = state.snackbarEvent
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    Scaffold(
        containerColor = PitchBlack,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (state.isShieldOn) Color(0xFF140509) else Color(0xFF0A0A0D),
                            PitchBlack
                        )
                    )
                )
                .padding(innerPadding)
                .imePadding()
        ) {
            val isWideLayout = maxWidth >= 720.dp
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = if (isWideLayout) 960.dp else 600.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeroHeaderCard(isShieldOn = state.isShieldOn)

                    if (isWideLayout) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                WalkieTalkieCard(
                                    state = state,
                                    onSelectChannel = viewModel::selectChannel,
                                    onQuickTalk = {
                                        if (viewModel.hasMicPermission()) {
                                            viewModel.triggerQuickTalk()
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    onHoldStart = {
                                        if (viewModel.hasMicPermission()) {
                                            viewModel.startHoldToTalk()
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    onHoldEnd = viewModel::releaseHoldToTalk
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                OfflineGpsCard(
                                    gpsState = state.gpsState,
                                    onFetchLocation = {
                                        if (viewModel.hasLocationPermission()) {
                                            viewModel.fetchOfflineLocation()
                                        } else {
                                            locationPermissionLauncher.launch(
                                                arrayOf(
                                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                                )
                                            )
                                        }
                                    }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                MeshChainCard(
                                    meshState = state.meshState,
                                    onCheckMesh = viewModel::checkMesh
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                RobotShieldCard(
                                    isShieldOn = state.isShieldOn,
                                    onShieldOn = { viewModel.setShieldEnabled(true) },
                                    onShieldOff = { viewModel.setShieldEnabled(false) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                SosEmergencyCard(
                                    state = state,
                                    onTriggerSos = { viewModel.triggerSos() },
                                    onClearSos = viewModel::clearSos,
                                    onShareSos = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, viewModel.buildSosSharePayload())
                                        }
                                        context.startActivity(
                                            Intent.createChooser(shareIntent, context.getString(R.string.sos_share_button))
                                        )
                                    }
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                EmergencyMessageCard(
                                    draft = state.messageDraft,
                                    messages = state.savedMessages,
                                    onDraftChange = viewModel::updateMessageDraft,
                                    onSave = viewModel::saveEmergencyMessage,
                                    onDelete = viewModel::deleteEmergencyMessage,
                                    onUseInSos = { msg -> viewModel.triggerSos(msg.text) }
                                )
                            }
                        }
                    } else {
                        WalkieTalkieCard(
                            state = state,
                            onSelectChannel = viewModel::selectChannel,
                            onQuickTalk = {
                                if (viewModel.hasMicPermission()) {
                                    viewModel.triggerQuickTalk()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            onHoldStart = {
                                if (viewModel.hasMicPermission()) {
                                    viewModel.startHoldToTalk()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            onHoldEnd = viewModel::releaseHoldToTalk
                        )
                        OfflineGpsCard(
                            gpsState = state.gpsState,
                            onFetchLocation = {
                                if (viewModel.hasLocationPermission()) {
                                    viewModel.fetchOfflineLocation()
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            }
                        )
                        MeshChainCard(
                            meshState = state.meshState,
                            onCheckMesh = viewModel::checkMesh
                        )
                        RobotShieldCard(
                            isShieldOn = state.isShieldOn,
                            onShieldOn = { viewModel.setShieldEnabled(true) },
                            onShieldOff = { viewModel.setShieldEnabled(false) }
                        )
                        SosEmergencyCard(
                            state = state,
                            onTriggerSos = { viewModel.triggerSos() },
                            onClearSos = viewModel::clearSos,
                            onShareSos = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, viewModel.buildSosSharePayload())
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, context.getString(R.string.sos_share_button))
                                )
                            }
                        )
                        EmergencyMessageCard(
                            draft = state.messageDraft,
                            messages = state.savedMessages,
                            onDraftChange = viewModel::updateMessageDraft,
                            onSave = viewModel::saveEmergencyMessage,
                            onDelete = viewModel::deleteEmergencyMessage,
                            onUseInSos = { msg -> viewModel.triggerSos(msg.text) }
                        )
                    }

                    Text(
                        text = stringResource(R.string.hero_tagline),
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSlate,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroHeaderCard(isShieldOn: Boolean) {
    val statusBg by animateColorAsState(
        targetValue = if (isShieldOn) CrimsonMuted else SignalGreen.copy(alpha = 0.14f),
        animationSpec = spring(),
        label = "status_bg"
    )
    val statusBorder by animateColorAsState(
        targetValue = if (isShieldOn) CrimsonPrimary else SignalGreen,
        animationSpec = spring(),
        label = "status_border"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_header_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = TacticalSurface),
        border = BorderStroke(2.dp, CrimsonPrimary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.launcher_shield_emblem_1796631850637),
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, CrimsonPrimary.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                )
                Column {
                    Text(
                        text = stringResource(R.string.hero_title),
                        style = MaterialTheme.typography.displaySmall,
                        color = CrimsonPrimary
                    )
                    Text(
                        text = stringResource(R.string.hero_subtitle),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("status_banner"),
                shape = RoundedCornerShape(12.dp),
                color = statusBg,
                border = BorderStroke(1.dp, statusBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isShieldOn) Icons.Filled.SmartToy else Icons.Filled.Person,
                        contentDescription = null,
                        tint = if (isShieldOn) CrimsonPrimary else SignalGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (isShieldOn) R.string.status_robot_mode_on else R.string.status_manithan_safe
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun TacticalSectionCard(
    title: String,
    borderColor: Color = CrimsonPrimary,
    testTag: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = TacticalSurface),
        border = BorderStroke(2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = PureWhite,
                textAlign = TextAlign.Center
            )
            content()
        }
    }
}

@Composable
private fun WalkieTalkieCard(
    state: TamilSoulUiState,
    onSelectChannel: (Int) -> Unit,
    onQuickTalk: () -> Unit,
    onHoldStart: () -> Unit,
    onHoldEnd: () -> Unit
) {
    val isTalking = state.walkieState is WalkieUiState.Talking
    val channels = remember { (1..16).toList() }

    TacticalSectionCard(
        title = stringResource(R.string.walkie_section_title),
        testTag = "walkie_talkie_card"
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(channels) { ch ->
                val selected = ch == state.selectedChannel
                FilterChip(
                    selected = selected,
                    onClick = { onSelectChannel(ch) },
                    label = {
                        Text(
                            text = "CH $ch",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SignalGreen,
                        selectedLabelColor = PitchBlack,
                        containerColor = TacticalSurfaceElevated,
                        labelColor = SoftWhite
                    ),
                    modifier = Modifier.testTag("walkie_channel_$ch")
                )
            }
        }

        val freqDecimals = remember(state.selectedChannel) {
            val khz = 625 + (state.selectedChannel - 1) * 125
            String.format(Locale.US, "%04d", khz / 10)
        }
        Text(
            text = stringResource(R.string.walkie_channel_label, state.selectedChannel, freqDecimals),
            style = MaterialTheme.typography.labelMedium,
            color = SignalGreen
        )

        val pttColor by animateColorAsState(
            targetValue = if (isTalking) CrimsonPrimary else SignalGreen,
            animationSpec = spring(),
            label = "ptt_bg"
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(14.dp))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            val pressStart = System.currentTimeMillis()
                            onHoldStart()
                            val released = tryAwaitRelease()
                            val elapsed = System.currentTimeMillis() - pressStart
                            if (released && elapsed < 350L) {
                                onQuickTalk()
                            } else {
                                onHoldEnd()
                            }
                        }
                    )
                }
                .testTag("walkie_ptt_button"),
            shape = RoundedCornerShape(14.dp),
            color = pttColor
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = stringResource(R.string.walkie_press_to_talk),
                    tint = if (isTalking) PureWhite else PitchBlack
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (isTalking) R.string.walkie_release_to_send else R.string.walkie_press_to_talk
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isTalking) PureWhite else PitchBlack
                )
            }
        }

        AnimatedVisibility(visible = isTalking) {
            LinearProgressIndicator(
                progress = { state.micLevel.coerceIn(0.1f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = SignalGreenBright,
                trackColor = TacticalSurfaceElevated
            )
        }

        val statusText = when (val ws = state.walkieState) {
            WalkieUiState.Ready -> stringResource(R.string.walkie_status_ready)
            is WalkieUiState.Talking -> stringResource(R.string.walkie_status_talking, ws.channel)
            is WalkieUiState.Sent -> stringResource(R.string.walkie_status_sent, ws.channel)
            WalkieUiState.MicPermissionRequired -> stringResource(R.string.walkie_status_mic_denied)
        }
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodyLarge,
            color = when (state.walkieState) {
                is WalkieUiState.Talking -> SignalGreenBright
                is WalkieUiState.Sent -> SignalGreen
                WalkieUiState.MicPermissionRequired -> SosOrange
                WalkieUiState.Ready -> SoftWhite
            },
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("walkie_status_text")
        )
    }
}

@Composable
private fun OfflineGpsCard(
    gpsState: GpsUiState,
    onFetchLocation: () -> Unit
) {
    TacticalSectionCard(
        title = stringResource(R.string.gps_section_title),
        testTag = "gps_card"
    ) {
        Button(
            onClick = onFetchLocation,
            colors = ButtonDefaults.buttonColors(
                containerColor = MeshBlue,
                contentColor = PureWhite
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("get_location_button")
        ) {
            Icon(
                imageVector = Icons.Filled.GpsFixed,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.gps_get_location),
                style = MaterialTheme.typography.labelLarge
            )
        }

        when (gpsState) {
            GpsUiState.NotYet -> {
                Text(
                    text = stringResource(R.string.gps_status_not_yet),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedSlate,
                    modifier = Modifier.testTag("gps_status_text")
                )
            }
            GpsUiState.Loading -> {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MeshBlue,
                    trackColor = TacticalSurfaceElevated
                )
                Text(
                    text = stringResource(R.string.gps_locating),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftWhite,
                    modifier = Modifier.testTag("gps_status_text")
                )
            }
            is GpsUiState.Fixed -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.gps_status_coords, gpsState.latitude, gpsState.longitude),
                        style = MaterialTheme.typography.labelLarge,
                        color = SignalGreen,
                        modifier = Modifier.testTag("gps_status_text")
                    )
                    Text(
                        text = stringResource(R.string.gps_status_provider, gpsState.provider.uppercase(Locale.US)),
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSlate
                    )
                }
            }
            GpsUiState.PermissionDenied -> {
                Text(
                    text = stringResource(R.string.gps_status_denied),
                    style = MaterialTheme.typography.bodyLarge,
                    color = SosOrange,
                    modifier = Modifier.testTag("gps_status_text")
                )
            }
            GpsUiState.LocationDisabled -> {
                Text(
                    text = stringResource(R.string.gps_status_disabled),
                    style = MaterialTheme.typography.bodyLarge,
                    color = SosOrange,
                    modifier = Modifier.testTag("gps_status_text")
                )
            }
            GpsUiState.Unavailable -> {
                Text(
                    text = stringResource(R.string.gps_status_not_yet),
                    style = MaterialTheme.typography.bodyLarge,
                    color = SosOrange,
                    modifier = Modifier.testTag("gps_status_text")
                )
            }
        }
    }
}

@Composable
private fun MeshChainCard(
    meshState: MeshUiState,
    onCheckMesh: () -> Unit
) {
    TacticalSectionCard(
        title = stringResource(R.string.mesh_section_title),
        testTag = "mesh_chain_card"
    ) {
        Button(
            onClick = onCheckMesh,
            colors = ButtonDefaults.buttonColors(
                containerColor = MeshBlue,
                contentColor = PureWhite
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("check_mesh_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Hub,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.mesh_check_button),
                style = MaterialTheme.typography.labelLarge
            )
        }

        when (meshState) {
            MeshUiState.Checking -> {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MeshBlue,
                    trackColor = TacticalSurfaceElevated
                )
                Text(
                    text = stringResource(R.string.mesh_status_checking),
                    style = MaterialTheme.typography.bodyLarge,
                    color = SoftWhite,
                    modifier = Modifier.testTag("mesh_status_text")
                )
            }
            is MeshUiState.Active -> {
                val res = meshState.result
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CellTower,
                            contentDescription = null,
                            tint = SignalGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.mesh_status_ready, res.nearbyPeersDetected),
                            style = MaterialTheme.typography.bodyLarge,
                            color = SignalGreen,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("mesh_status_text")
                        )
                    }
                    Text(
                        text = stringResource(
                            R.string.mesh_status_radio_details,
                            if (res.wifiEnabled) "ON" else "OFF",
                            if (res.internetConnected) "ONLINE" else "OFFLINE"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSlate
                    )
                }
            }
        }
    }
}

@Composable
private fun RobotShieldCard(
    isShieldOn: Boolean,
    onShieldOn: () -> Unit,
    onShieldOff: () -> Unit
) {
    TacticalSectionCard(
        title = stringResource(R.string.shield_section_title),
        borderColor = if (isShieldOn) SignalGreen else CrimsonPrimary,
        testTag = "robot_shield_card"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onShieldOn,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonPrimary,
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("shield_on_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.shield_on_button),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            OutlinedButton(
                onClick = onShieldOff,
                border = BorderStroke(1.5.dp, if (!isShieldOn) SoftWhite else SubtleStroke),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = TacticalSurfaceElevated,
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("shield_off_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.shield_off_button),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Text(
            text = stringResource(
                if (isShieldOn) R.string.shield_status_on else R.string.shield_status_off
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = if (isShieldOn) SignalGreen else MutedSlate,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("shield_status_text")
        )
    }
}

@Composable
private fun SosEmergencyCard(
    state: TamilSoulUiState,
    onTriggerSos: () -> Unit,
    onClearSos: () -> Unit,
    onShareSos: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "sos_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sos_alpha"
    )

    TacticalSectionCard(
        title = stringResource(R.string.sos_section_title),
        borderColor = if (state.sosActive) SosOrange.copy(alpha = pulseAlpha) else CrimsonPrimary,
        testTag = "sos_card"
    ) {
        Button(
            onClick = onTriggerSos,
            colors = ButtonDefaults.buttonColors(
                containerColor = SosOrange,
                contentColor = PitchBlack
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .testTag("sos_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.sos_send_button),
                style = MaterialTheme.typography.labelLarge
            )
        }

        if (state.sosActive) {
            val statusMessage = when (val gps = state.gpsState) {
                is GpsUiState.Fixed -> stringResource(
                    R.string.sos_status_sent_with_coords,
                    gps.latitude,
                    gps.longitude
                )
                else -> stringResource(R.string.sos_status_sent)
            }
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.bodyLarge,
                color = SosOrange,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("sos_status_text")
            )
            if (!state.sosMessageText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = TacticalSurfaceElevated,
                    border = BorderStroke(1.dp, SosOrange.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.sosMessageText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onShareSos,
                    border = BorderStroke(1.dp, SosOrange),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SosOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sos_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.sos_share_button),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                OutlinedButton(
                    onClick = onClearSos,
                    border = BorderStroke(1.dp, SubtleStroke),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sos_clear_button")
                ) {
                    Text(
                        text = stringResource(R.string.sos_reset_button),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        } else {
            Text(
                text = stringResource(R.string.sos_status_idle),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSlate,
                modifier = Modifier.testTag("sos_status_text")
            )
        }
    }
}

@Composable
private fun EmergencyMessageCard(
    draft: String,
    messages: List<EmergencyMessage>,
    onDraftChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: (String) -> Unit,
    onUseInSos: (EmergencyMessage) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    TacticalSectionCard(
        title = stringResource(R.string.msg_section_title),
        testTag = "emergency_message_card"
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.msg_input_placeholder),
                    color = MutedSlate
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    onSave()
                }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TacticalSurfaceInput,
                unfocusedContainerColor = TacticalSurfaceInput,
                focusedTextColor = PureWhite,
                unfocusedTextColor = PureWhite,
                focusedBorderColor = SignalGreenBright,
                unfocusedBorderColor = SubtleStroke,
                cursorColor = SignalGreenBright
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("emergency_message_input")
        )

        Button(
            onClick = {
                keyboardController?.hide()
                onSave()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = SignalGreenBright,
                contentColor = PitchBlack
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_message_button")
        ) {
            Icon(
                imageVector = Icons.Filled.BookmarkAdd,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.msg_save_button),
                style = MaterialTheme.typography.labelLarge
            )
        }

        if (messages.isEmpty()) {
            Text(
                text = stringResource(R.string.msg_empty_list),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSlate,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                messages.forEach { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TacticalSurfaceElevated,
                        border = BorderStroke(1.dp, SubtleStroke),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("saved_message_item_${msg.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SignalGreen)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = PureWhite,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = timeFormatter.format(Date(msg.timestampMillis)),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedSlate
                                )
                            }
                            IconButton(
                                onClick = { onUseInSos(msg) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("send_msg_sos_${msg.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = stringResource(R.string.msg_use_in_sos_cd),
                                    tint = SosOrange
                                )
                            }
                            IconButton(
                                onClick = { onDelete(msg.id) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("delete_msg_${msg.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(R.string.msg_delete_cd),
                                    tint = MutedSlate
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
