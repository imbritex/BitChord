package com.music.bitchord.ui.onboarding

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.data.LocalMediaRepository
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.sharedui.resources.Res
import com.music.bitchord.sharedui.resources.ic_google_g
import com.music.bitchord.ui.components.ExpressiveMorphingArtistBox
import com.music.bitchord.ui.components.ExpressivePolygons
import org.jetbrains.compose.resources.painterResource

/**
 * Pure Material 3 Expressive welcome & first-time setup wizard for Muay.
 * Every step — and the entire setup — can be skipped in one tap.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OnboardingScreen(
    signedIn: Boolean,
    initialName: String,
    onNameChosen: (String) -> Unit,
    onSignIn: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scheme = MaterialTheme.colorScheme

    var page by rememberSaveable { mutableIntStateOf(PAGE_WELCOME) }
    var name by rememberSaveable { mutableStateOf(initialName) }
    val downloadFolderUri by AppSettings.downloadFolderUri.collectAsStateWithLifecycle()

    val totalSteps = if (signedIn) 3 else 4

    val downloadFolderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { folder ->
        if (folder == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                folder,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }
        AppSettings.setDownloadFolderUri(folder.toString())
        AppSettings.setExportDownloads(true)
    }

    BackHandler(enabled = page > PAGE_WELCOME) {
        page = (page - 1).coerceAtLeast(PAGE_WELCOME)
    }

    LaunchedEffect(signedIn, page) {
        if (signedIn && page == PAGE_ACCOUNT) onFinish()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            // Top bar: Back (if page > 0), M3E progress indicators, and "Omitir todo"
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (page > PAGE_WELCOME) {
                    FilledTonalIconButton(onClick = { page -= 1 }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Atrás",
                        )
                    }
                } else {
                    Spacer(Modifier.size(40.dp))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(totalSteps) { idx ->
                        val active = idx == page
                        val pillWidth by animateDpAsState(
                            targetValue = if (active) 28.dp else 8.dp,
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                            label = "setupStepWidth",
                        )
                        val pillColor by animateColorAsState(
                            targetValue = if (idx <= page) scheme.primary else scheme.surfaceContainerHighest,
                            label = "setupStepColor",
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(pillWidth)
                                .clip(CircleShape)
                                .background(pillColor),
                        )
                    }
                }

                TextButton(
                    onClick = {
                        focusManager.clearFocus()
                        onFinish()
                    },
                ) {
                    Text(
                        text = "Omitir todo",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    val forward = targetState > initialState
                    val slide = tween<IntOffset>(360)
                    (slideInHorizontally(slide) { if (forward) it / 3 else -it / 3 } + fadeIn(tween(260, 80)))
                        .togetherWith(
                            slideOutHorizontally(slide) { if (forward) -it / 3 else it / 3 } + fadeOut(tween(180)),
                        )
                },
                label = "muaySetupPage",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { currentPage ->
                Column(modifier = Modifier.fillMaxSize()) {
                    when (currentPage) {
                        PAGE_WELCOME -> WelcomeStep(
                            onStart = { page = PAGE_NAME },
                            onSkipAll = onFinish,
                        )
                        PAGE_NAME -> NameStep(
                            name = name,
                            onNameChange = { name = it.take(NAME_LIMIT) },
                            onNext = {
                                focusManager.clearFocus()
                                val clean = name.trim()
                                if (clean.isNotEmpty()) onNameChosen(clean)
                                page = PAGE_DOWNLOADS
                            },
                            onSkip = {
                                focusManager.clearFocus()
                                page = PAGE_DOWNLOADS
                            },
                        )
                        PAGE_DOWNLOADS -> DownloadsFolderStep(
                            selectedLabel = LocalMediaRepository.selectedFolderLabel(downloadFolderUri),
                            onPickFolder = { downloadFolderPicker.launch(null) },
                            onNext = {
                                if (signedIn) onFinish() else page = PAGE_ACCOUNT
                            },
                            onSkip = {
                                if (signedIn) onFinish() else page = PAGE_ACCOUNT
                            },
                        )
                        else -> AccountStep(
                            onSignIn = onSignIn,
                            onSkip = onFinish,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.WelcomeStep(
    onStart: () -> Unit,
    onSkipAll: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Spacer(Modifier.weight(0.6f))

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        ExpressiveMorphingArtistBox(
            modifier = Modifier
                .size(128.dp)
                .background(scheme.primaryContainer),
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = scheme.onPrimaryContainer,
                modifier = Modifier.size(56.dp),
            )
        }
    }

    Spacer(Modifier.height(28.dp))

    Text(
        text = "Bienvenido a Muay",
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold,
        color = scheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(10.dp))
    Text(
        text = "Tu música con diseño Material 3 Expressive, descargas locales personalizadas, editor de letras y fiestas en vivo.",
        style = MaterialTheme.typography.bodyLarge,
        color = scheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(22.dp))

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf(
            "Material 3 Expressive" to Icons.Rounded.AutoAwesome,
            "Fiestas en vivo" to Icons.Rounded.Groups,
            "Carpetas locales" to Icons.Rounded.Folder,
        ).forEach { (label, icon) ->
            AssistChip(
                onClick = {},
                label = { Text(label) },
                leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                shape = CircleShape,
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = scheme.surfaceContainerHigh,
                    labelColor = scheme.onSurface,
                    leadingIconContentColor = scheme.primary,
                ),
            )
        }
    }

    Spacer(Modifier.weight(1f))

    Button(
        onClick = onStart,
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = scheme.primary,
            contentColor = scheme.onPrimary,
        ),
    ) {
        Text(
            text = "Configurar Muay",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
    Spacer(Modifier.height(10.dp))
    FilledTonalButton(
        onClick = onSkipAll,
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Text(
            text = "Entrar ahora",
            style = MaterialTheme.typography.titleMedium,
        )
    }
    Spacer(Modifier.height(12.dp))
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColumnScope.NameStep(
    name: String,
    onNameChange: (String) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Spacer(Modifier.height(16.dp))
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(ExpressivePolygons.Cookie.toShape())
            .background(scheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = null,
            tint = scheme.onSecondaryContainer,
            modifier = Modifier.size(30.dp),
        )
    }
    Spacer(Modifier.height(20.dp))
    Text(
        text = "¿Cómo te llamas?",
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        color = scheme.onBackground,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Usaremos este nombre cuando crees o te unas a una fiesta de música. Puedes cambiarlo o omitirlo.",
        style = MaterialTheme.typography.bodyLarge,
        color = scheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(24.dp))
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        singleLine = true,
        label = { Text("Tu nombre") },
        placeholder = { Text("Ej. Alex") },
        shape = RoundedCornerShape(20.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = scheme.primary,
            unfocusedBorderColor = scheme.outlineVariant,
            focusedContainerColor = scheme.surfaceContainerLow,
            unfocusedContainerColor = scheme.surfaceContainerLow,
        ),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onNext() }),
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.weight(1f))

    Button(
        onClick = onNext,
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
    ) {
        Text("Continuar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
    Spacer(Modifier.height(10.dp))
    TextButton(
        onClick = onSkip,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Omitir este paso")
    }
    Spacer(Modifier.height(8.dp))
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColumnScope.DownloadsFolderStep(
    selectedLabel: String?,
    onPickFolder: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Spacer(Modifier.height(16.dp))
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(ExpressivePolygons.Clover.toShape())
            .background(scheme.tertiaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Folder,
            contentDescription = null,
            tint = scheme.onTertiaryContainer,
            modifier = Modifier.size(30.dp),
        )
    }
    Spacer(Modifier.height(20.dp))
    Text(
        text = "Carpeta de descargas",
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        color = scheme.onBackground,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Elige en qué carpeta guardar las canciones que descargues en local, o usa la carpeta predeterminada Music/Muay.",
        style = MaterialTheme.typography.bodyLarge,
        color = scheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(24.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(scheme.surfaceContainerHigh)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (selectedLabel != null) Icons.Rounded.CheckCircle else Icons.Rounded.Folder,
            contentDescription = null,
            tint = scheme.primary,
            modifier = Modifier.size(26.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = selectedLabel ?: "Music/Muay (Predeterminada)",
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
            )
            Text(
                text = if (selectedLabel != null) "Carpeta personalizada activa" else "Puedes cambiarla cuando quieras en Configuración",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }

    Spacer(Modifier.height(14.dp))

    FilledTonalButton(
        onClick = onPickFolder,
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
    ) {
        Icon(Icons.Rounded.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Elegir carpeta")
    }

    Spacer(Modifier.weight(1f))

    Button(
        onClick = onNext,
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
    ) {
        Text("Continuar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
    Spacer(Modifier.height(10.dp))
    TextButton(
        onClick = onSkip,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Omitir este paso")
    }
    Spacer(Modifier.height(8.dp))
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColumnScope.AccountStep(
    onSignIn: () -> Unit,
    onSkip: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Spacer(Modifier.height(16.dp))
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(ExpressivePolygons.SoftBurst.toShape())
            .background(scheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = scheme.onPrimaryContainer,
            modifier = Modifier.size(30.dp),
        )
    }
    Spacer(Modifier.height(20.dp))
    Text(
        text = "Conecta tu cuenta",
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        color = scheme.onBackground,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Inicia sesión para sincronizar tus playlists, biblioteca y recomendaciones. También puedes usar Muay sin cuenta.",
        style = MaterialTheme.typography.bodyLarge,
        color = scheme.onSurfaceVariant,
    )

    Spacer(Modifier.weight(1f))

    Button(
        onClick = onSignIn,
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = scheme.primary,
            contentColor = scheme.onPrimary,
        ),
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_google_g),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text("Iniciar sesión", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
    Spacer(Modifier.height(10.dp))
    FilledTonalButton(
        onClick = onSkip,
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Text("Omitir y empezar", style = MaterialTheme.typography.titleMedium)
    }
    Spacer(Modifier.height(12.dp))
}

private const val PAGE_WELCOME = 0
private const val PAGE_NAME = 1
private const val PAGE_DOWNLOADS = 2
private const val PAGE_ACCOUNT = 3
private const val NAME_LIMIT = 24
