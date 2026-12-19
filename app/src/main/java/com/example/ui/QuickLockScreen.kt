package com.example.ui

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.RemoveModerator
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.launch

@Composable
fun QuickLockScreen(
  uiState: QuickLockUiState,
  snackbarHostState: SnackbarHostState,
  onPrimaryLockClick: () -> Unit,
  onSelectDelay: (Int) -> Unit,
  onToggleHaptic: (Boolean) -> Unit,
  onToggleAutoLock: (Boolean) -> Unit,
  onPinShortcutClick: () -> Unit,
  onPinWidgetClick: () -> Unit,
  onQuickTileGuideClick: () -> Unit,
  onDeactivateAdmin: () -> Unit,
  onCancelAutoLockBanner: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var showDeactivateDialog by remember { mutableStateOf(false) }

  val accentColor by
    animateColorAsState(
      targetValue =
        when {
          uiState.countdownRemaining != null -> MaterialTheme.colorScheme.secondary
          uiState.isAdminActive -> MaterialTheme.colorScheme.primary
          else -> AmberWarning
        },
      animationSpec = tween(300),
      label = "accentColor",
    )

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding(),
      )
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .background(
            Brush.radialGradient(
              colors =
                listOf(
                  accentColor.copy(alpha = 0.14f),
                  MaterialTheme.colorScheme.background,
                ),
              center = Offset(500f, 360f),
              radius = 1200f,
            )
          )
    ) {
      BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
      ) {
        val isWide = maxWidth >= 720.dp

        if (isWide) {
          Row(
            modifier =
              Modifier.fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .navigationBarsPadding(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier.weight(0.95f).fillMaxHeight(),
              contentAlignment = Alignment.Center,
            ) {
              HeroLockStage(
                uiState = uiState,
                accentColor = accentColor,
                onPrimaryLockClick = onPrimaryLockClick,
              )
            }
            Column(
              modifier =
                Modifier.weight(1.05f)
                  .fillMaxHeight()
                  .verticalScroll(rememberScrollState()),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              Spacer(Modifier.height(16.dp))
              ControlPanelsColumn(
                uiState = uiState,
                onSelectDelay = onSelectDelay,
                onToggleHaptic = onToggleHaptic,
                onToggleAutoLock = onToggleAutoLock,
                onPinShortcutClick = onPinShortcutClick,
                onPinWidgetClick = onPinWidgetClick,
                onQuickTileGuideClick = onQuickTileGuideClick,
                onRequestDeactivate = { showDeactivateDialog = true },
                onUninstallClick = {
                  if (uiState.isAdminActive) {
                    showDeactivateDialog = true
                    scope.launch {
                      snackbarHostState.showSnackbar(
                        context.getString(R.string.manage_deactivate_desc)
                      )
                    }
                  } else {
                    context.startActivity(
                      Intent(Intent.ACTION_DELETE).apply {
                        data = android.net.Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                      }
                    )
                  }
                },
              )
              Spacer(Modifier.height(16.dp))
            }
          }
        } else {
          Column(
            modifier =
              Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Column(
              modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
              Spacer(Modifier.height(44.dp))

              HeroLockStage(
                uiState = uiState,
                accentColor = accentColor,
                onPrimaryLockClick = onPrimaryLockClick,
              )

              ControlPanelsColumn(
                uiState = uiState,
                onSelectDelay = onSelectDelay,
                onToggleHaptic = onToggleHaptic,
                onToggleAutoLock = onToggleAutoLock,
                onPinShortcutClick = onPinShortcutClick,
                onPinWidgetClick = onPinWidgetClick,
                onQuickTileGuideClick = onQuickTileGuideClick,
                onRequestDeactivate = { showDeactivateDialog = true },
                onUninstallClick = {
                  if (uiState.isAdminActive) {
                    showDeactivateDialog = true
                    scope.launch {
                      snackbarHostState.showSnackbar(
                        context.getString(R.string.manage_deactivate_desc)
                      )
                    }
                  } else {
                    context.startActivity(
                      Intent(Intent.ACTION_DELETE).apply {
                        data = android.net.Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                      }
                    )
                  }
                },
              )

              Spacer(Modifier.height(24.dp))
            }
          }
        }
      }

      AnimatedVisibility(
        visible = uiState.autoLockBannerSeconds != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 44.dp, start = 20.dp, end = 20.dp),
      ) {
        Surface(
          onClick = onCancelAutoLockBanner,
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.errorContainer,
          contentColor = MaterialTheme.colorScheme.onErrorContainer,
          shadowElevation = 8.dp,
          modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth().testTag("auto_lock_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Rounded.Bolt, contentDescription = null)
              Text(
                text = stringResource(R.string.auto_lock_overlay_text),
                style = MaterialTheme.typography.titleMedium,
              )
            }
            Icon(
              Icons.Rounded.Close,
              contentDescription = stringResource(R.string.dialog_cancel),
            )
          }
        }
      }
    }
  }

  if (showDeactivateDialog) {
    AlertDialog(
      onDismissRequest = { showDeactivateDialog = false },
      icon = {
        Icon(
          Icons.Outlined.RemoveModerator,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
      },
      title = { Text(stringResource(R.string.dialog_deactivate_title)) },
      text = { Text(stringResource(R.string.dialog_deactivate_msg)) },
      confirmButton = {
        FilledTonalButton(
          onClick = {
            showDeactivateDialog = false
            onDeactivateAdmin()
            scope.launch {
              snackbarHostState.showSnackbar(
                context.getString(R.string.toast_admin_deactivated)
              )
            }
          },
          colors =
            ButtonDefaults.filledTonalButtonColors(
              containerColor = MaterialTheme.colorScheme.errorContainer,
              contentColor = MaterialTheme.colorScheme.onErrorContainer,
            ),
          modifier = Modifier.testTag("confirm_deactivate_button"),
        ) {
          Text(stringResource(R.string.dialog_confirm))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeactivateDialog = false }) {
          Text(stringResource(R.string.dialog_cancel))
        }
      },
    )
  }
}

@Composable
private fun HeroLockStage(
  uiState: QuickLockUiState,
  accentColor: Color,
  onPrimaryLockClick: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Status Pill
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
      border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f)),
      modifier = Modifier.testTag("admin_status_badge"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier =
            Modifier.size(8.dp)
              .clip(CircleShape)
              .background(if (uiState.isAdminActive) EmeraldActive else AmberWarning)
        )
        Text(
          text =
            stringResource(
              if (uiState.isAdminActive) R.string.status_active_badge
              else R.string.status_inactive_badge
            ),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    // Headline + Subtitle
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text =
          stringResource(
            if (uiState.isAdminActive) R.string.hero_title_ready
            else R.string.hero_title_setup
          ),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
      )
      Text(
        text =
          stringResource(
            if (uiState.isAdminActive) R.string.hero_subtitle_ready
            else R.string.hero_subtitle_setup
          ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 12.dp),
      )
    }

    Spacer(Modifier.height(4.dp))

    // Tactile Power-Lock Button
    TactilePowerLockButton(
      isAdminActive = uiState.isAdminActive,
      countdownRemaining = uiState.countdownRemaining,
      delaySeconds = uiState.delaySeconds,
      accentColor = accentColor,
      onClick = onPrimaryLockClick,
    )

    // Telemetry Counter Strip
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      TelemetryCard(
        label = stringResource(R.string.stats_today_locks),
        value = uiState.todayLocks,
        unit = stringResource(R.string.stats_times_unit),
        accent = MaterialTheme.colorScheme.primary,
        modifier = Modifier.weight(1f).testTag("stat_today_locks"),
      )
      TelemetryCard(
        label = stringResource(R.string.stats_total_locks),
        value = uiState.totalLocks,
        unit = stringResource(R.string.stats_times_unit),
        accent = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.weight(1f).testTag("stat_total_locks"),
      )
    }
  }
}

@Composable
private fun TactilePowerLockButton(
  isAdminActive: Boolean,
  countdownRemaining: Int?,
  delaySeconds: Int,
  accentColor: Color,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.93f else 1f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
      label = "pressScale",
    )

  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.20f,
      targetValue = 0.48f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulseAlpha",
    )
  val pulseScale by
    infiniteTransition.animateFloat(
      initialValue = 0.96f,
      targetValue = 1.05f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulseScale",
    )

  val buttonLabel =
    when {
      countdownRemaining != null ->
        stringResource(R.string.action_cancel_countdown, countdownRemaining)
      isAdminActive -> stringResource(R.string.action_lock_now)
      else -> stringResource(R.string.action_activate_admin)
    }

  Box(
    modifier = Modifier.size(216.dp),
    contentAlignment = Alignment.Center,
  ) {
    // Breathing Halo Canvas
    Canvas(modifier = Modifier.fillMaxSize().scale(pulseScale)) {
      val radius = size.minDimension / 2f
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                accentColor.copy(alpha = pulseAlpha),
                accentColor.copy(alpha = 0f),
              ),
            center = center,
            radius = radius,
          ),
        radius = radius,
      )
      if (countdownRemaining != null && delaySeconds > 0) {
        val progress = countdownRemaining.toFloat() / delaySeconds.toFloat()
        drawArc(
          color = accentColor,
          startAngle = -90f,
          sweepAngle = 360f * progress,
          useCenter = false,
          style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
        )
      }
    }

    // Core Tactile Button
    Surface(
      onClick = onClick,
      interactionSource = interactionSource,
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(2.dp, accentColor.copy(alpha = 0.75f)),
      shadowElevation = 14.dp,
      modifier =
        Modifier.size(168.dp)
          .scale(pressScale)
          .testTag("primary_lock_button")
          .semantics { contentDescription = buttonLabel },
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    accentColor.copy(alpha = 0.22f),
                    MaterialTheme.colorScheme.surface,
                  )
              )
            ),
        contentAlignment = Alignment.Center,
      ) {
        AnimatedContent(
          targetState = countdownRemaining,
          label = "lockCenterContent",
        ) { countdown ->
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp),
          ) {
            if (countdown != null) {
              Text(
                text = countdown.toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp,
                color = accentColor,
              )
              Text(
                text = stringResource(R.string.dialog_cancel),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            } else {
              Icon(
                imageVector =
                  if (isAdminActive) Icons.Rounded.PowerSettingsNew
                  else Icons.Rounded.AdminPanelSettings,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(48.dp),
              )
              Text(
                text = buttonLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TelemetryCard(
  label: String,
  value: Int,
  unit: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
      ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = label,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = value.toString(),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = unit,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 2.dp),
          )
        }
      }
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun ControlPanelsColumn(
  uiState: QuickLockUiState,
  onSelectDelay: (Int) -> Unit,
  onToggleHaptic: (Boolean) -> Unit,
  onToggleAutoLock: (Boolean) -> Unit,
  onPinShortcutClick: () -> Unit,
  onPinWidgetClick: () -> Unit,
  onQuickTileGuideClick: () -> Unit,
  onRequestDeactivate: () -> Unit,
  onUninstallClick: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    // Section 1: Quick Entries
    SectionHeader(
      icon = Icons.Rounded.Bolt,
      title = stringResource(R.string.section_quick_entries),
    )
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column {
        QuickActionRow(
          icon = Icons.Rounded.AddToHomeScreen,
          title = stringResource(R.string.entry_pin_shortcut_title),
          subtitle = stringResource(R.string.entry_pin_shortcut_desc),
          onClick = onPinShortcutClick,
          testTag = "pin_shortcut_card",
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        QuickActionRow(
          icon = Icons.Rounded.Widgets,
          title = stringResource(R.string.entry_widget_title),
          subtitle = stringResource(R.string.entry_widget_desc),
          onClick = onPinWidgetClick,
          testTag = "pin_widget_card",
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        QuickActionRow(
          icon = Icons.Rounded.ViewQuilt,
          title = stringResource(R.string.entry_tile_title),
          subtitle = stringResource(R.string.entry_tile_desc),
          onClick = onQuickTileGuideClick,
          testTag = "qs_tile_card",
        )
      }
    }

    // Section 2: Preferences
    SectionHeader(
      icon = Icons.Rounded.Tune,
      title = stringResource(R.string.section_preferences),
    )
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Delay Selector
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Timer,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = stringResource(R.string.pref_delay_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            val options =
              listOf(
                0 to stringResource(R.string.pref_delay_instant),
                3 to stringResource(R.string.pref_delay_3s),
                5 to stringResource(R.string.pref_delay_5s),
              )
            options.forEach { (seconds, label) ->
              val selected = uiState.delaySeconds == seconds
              Surface(
                onClick = { onSelectDelay(seconds) },
                shape = RoundedCornerShape(12.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant,
                border =
                  if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                  else null,
                modifier =
                  Modifier.weight(1f)
                    .height(48.dp)
                    .testTag("delay_${seconds}"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Haptic toggle
        PreferenceSwitchRow(
          icon = Icons.Rounded.Vibration,
          title = stringResource(R.string.pref_haptic_title),
          subtitle = stringResource(R.string.pref_haptic_desc),
          checked = uiState.hapticEnabled,
          onCheckedChange = onToggleHaptic,
          testTag = "haptic_switch",
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Auto-lock on launch toggle
        PreferenceSwitchRow(
          icon = Icons.Rounded.Bolt,
          title = stringResource(R.string.pref_auto_lock_title),
          subtitle = stringResource(R.string.pref_auto_lock_desc),
          checked = uiState.autoLockOnLaunch,
          onCheckedChange = onToggleAutoLock,
          testTag = "auto_lock_switch",
        )
      }
    }

    // Section 3: Device Admin Management & Uninstall
    SectionHeader(
      icon = Icons.Rounded.AdminPanelSettings,
      title = stringResource(R.string.section_device_manage),
    )
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text =
            stringResource(
              if (uiState.isAdminActive) R.string.manage_active_hint
              else R.string.manage_inactive_hint
            ),
          style = MaterialTheme.typography.titleMedium,
          color =
            if (uiState.isAdminActive) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = stringResource(R.string.manage_deactivate_desc),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onRequestDeactivate,
            enabled = uiState.isAdminActive,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .testTag("deactivate_admin_button"),
          ) {
            Icon(
              Icons.Outlined.RemoveModerator,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.manage_deactivate_btn))
          }
          FilledTonalButton(
            onClick = onUninstallClick,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            colors =
              ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
              ),
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .testTag("uninstall_app_button"),
          ) {
            Icon(
              Icons.Outlined.DeleteOutline,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.manage_uninstall_btn))
          }
        }
      }
    }
  }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.padding(horizontal = 4.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
    )
  }
}

@Composable
private fun QuickActionRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Box(
      modifier =
        Modifier.size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
    }
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun PreferenceSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable { onCheckedChange(!checked) }
        .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(20.dp),
    )
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
