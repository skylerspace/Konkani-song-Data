package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Song

// Theme definition colors mapping to User's custom settings
object SwaraThemes {
    // Light Mode - Warm Ivory (Default)
    val WarmIvoryPrimary = Color(0xFF8C5333) // deep terracotta/bronze
    val WarmIvoryBackground = Color(0xFFFAF6EE)
    val WarmIvorySurface = Color(0xFFFFFDF9)
    val WarmIvoryOnBackground = Color(0xFF2B2521)

    // Light Mode - Forest Matcha (Premium)
    val ForestMatchaPrimary = Color(0xFF2E5A44)
    val ForestMatchaBackground = Color(0xFFF4F7F4)
    val ForestMatchaSurface = Color(0xFFFBFDFB)
    val ForestMatchaOnBackground = Color(0xFF1E2822)

    // Dark Mode - Santal Slate (Default)
    val SantalSlatePrimary = Color(0xFFD6AB7E) // sandalwood warm gold
    val SantalSlateBackground = Color(0xFF101216)
    val SantalSlateSurface = Color(0xFF191C22)
    val SantalSlateOnBackground = Color(0xFFE7ECEE)

    // Dark Mode - Midnight Rose (Premium)
    val MidnightRosePrimary = Color(0xFFE9939E)
    val MidnightRoseBackground = Color(0xFF161214)
    val MidnightRoseSurface = Color(0xFF211B1E)
    val MidnightRoseOnBackground = Color(0xFFF3EAEB)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongBookScreen(
    viewModel: SongViewModel,
    modifier: Modifier = Modifier
) {
    val songs by viewModel.filteredSongs.collectAsStateWithLifecycle()
    val allCategories by viewModel.allCategories.collectAsStateWithLifecycle()
    val isPremiumFlow by viewModel.isPremiumUnlocked.collectAsStateWithLifecycle()
    val fontSizeState by viewModel.fontSize.collectAsStateWithLifecycle()
    val isSerifState by viewModel.isSerifFont.collectAsStateWithLifecycle()
    val currentThemeStr by viewModel.currentThemeStr.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedLetter by viewModel.selectedLetter.collectAsStateWithLifecycle()
    val showOnlyFavorites by viewModel.showOnlyFavorites.collectAsStateWithLifecycle()
    val isKannadaAlphabet by viewModel.isKannadaAlphabet.collectAsStateWithLifecycle()

    val selectedSong by viewModel.selectedSong.collectAsStateWithLifecycle()
    val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()
    val editingSong by viewModel.editingSong.collectAsStateWithLifecycle()
    val showPremiumDialog by viewModel.showPremiumDialog.collectAsStateWithLifecycle()
    val showPasswordPrompt by viewModel.showPasswordPrompt.collectAsStateWithLifecycle()

    // Determine color schemes dynamically
    val isDark = isSystemInDarkTheme() || currentThemeStr == "Santal Slate" || currentThemeStr == "Midnight Rose"
    val themePrimary = when (currentThemeStr) {
        "Forest Matcha" -> SwaraThemes.ForestMatchaPrimary
        "Midnight Rose" -> SwaraThemes.MidnightRosePrimary
        "Santal Slate" -> SwaraThemes.SantalSlatePrimary
        else -> SwaraThemes.WarmIvoryPrimary
    }
    val themeBackground = when (currentThemeStr) {
        "Forest Matcha" -> SwaraThemes.ForestMatchaBackground
        "Midnight Rose" -> SwaraThemes.MidnightRoseBackground
        "Santal Slate" -> SwaraThemes.SantalSlateBackground
        else -> SwaraThemes.WarmIvoryBackground
    }
    val themeSurface = when (currentThemeStr) {
        "Forest Matcha" -> SwaraThemes.ForestMatchaSurface
        "Midnight Rose" -> SwaraThemes.MidnightRoseSurface
        "Santal Slate" -> SwaraThemes.SantalSlateSurface
        else -> SwaraThemes.WarmIvorySurface
    }
    val themeOnBackground = when (currentThemeStr) {
        "Forest Matcha" -> SwaraThemes.ForestMatchaOnBackground
        "Midnight Rose" -> SwaraThemes.MidnightRoseOnBackground
        "Santal Slate" -> SwaraThemes.SantalSlateOnBackground
        else -> SwaraThemes.WarmIvoryOnBackground
    }

    val customColors = MaterialTheme.colorScheme.copy(
        primary = themePrimary,
        background = themeBackground,
        surface = themeSurface,
        onBackground = themeOnBackground,
        onSurface = themeOnBackground
    )

    MaterialTheme(colorScheme = customColors) {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .background(themeBackground),
            containerColor = themeBackground,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = themeBackground,
                        titleContentColor = themeOnBackground
                    ),
                    title = {
                        Column {
                            Text(
                                text = if (selectedSong != null) selectedSong!!.title else "ಸ್ವರ ಸಂಗ್ರಹ",
                                fontWeight = FontWeight.Bold,
                                style = if (selectedSong != null) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                                fontFamily = if (isSerifState) FontFamily.Serif else FontFamily.SansSerif,
                                color = themeOnBackground
                            )
                            if (selectedSong != null) {
                                Text(
                                    text = selectedSong!!.englishTitle,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    color = themeOnBackground.copy(alpha = 0.6f)
                                )
                            } else {
                                Text(
                                    text = "Kannada Lyric Library • Offline",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    color = themeOnBackground.copy(alpha = 0.5f)
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        if (selectedSong != null) {
                            IconButton(
                                onClick = { viewModel.selectSong(null) },
                                modifier = Modifier.testTag("back_to_list")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = themeOnBackground
                                )
                            }
                        } else if (isAdminMode) {
                            IconButton(
                                onClick = { viewModel.setAdminMode(false) },
                                modifier = Modifier.testTag("admin_cancel")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Exit Admin Mode",
                                    tint = themeOnBackground
                                )
                            }
                        }
                    },
                    actions = {
                        if (selectedSong == null && !isAdminMode) {
                            // Favorites filter Toggle
                            IconButton(
                                onClick = { viewModel.setShowOnlyFavorites(!showOnlyFavorites) },
                                modifier = Modifier.testTag("toggle_favorite_filter")
                            ) {
                                Icon(
                                    imageVector = if (showOnlyFavorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Show Favorites Only",
                                    tint = if (showOnlyFavorites) Color(0xFFE91E63) else themeOnBackground
                                )
                            }

                            // Only one Admin lock icon on the list view to trigger password prompt and Add a new song
                            IconButton(
                                onClick = {
                                    viewModel.requestAdminAction {
                                        viewModel.startNewSong()
                                    }
                                },
                                modifier = Modifier.testTag("enter_admin")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Admin Lyric editor",
                                    tint = themeOnBackground
                                )
                            }

                            // Premium billing unlock indicator
                            IconButton(
                                onClick = { viewModel.setShowPremiumDialog(true) },
                                modifier = Modifier.testTag("pro_features_trigger")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Premium Status",
                                    tint = if (isPremiumFlow) Color(0xFFFFD700) else themeOnBackground.copy(alpha = 0.4f)
                                )
                            }
                        } else if (selectedSong != null) {
                            // Favorite toggle inside active reader
                            IconButton(
                                onClick = { viewModel.toggleFavorite(selectedSong!!) },
                                modifier = Modifier.testTag("reader_favorite_toggle")
                            ) {
                                Icon(
                                    imageVector = if (selectedSong!!.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite Song",
                                    tint = if (selectedSong!!.isFavorite) Color(0xFFE91E63) else themeOnBackground
                                )
                            }

                            // Direct edit option triggers passcode prompt or bypass
                            IconButton(
                                onClick = {
                                    viewModel.requestAdminAction {
                                        viewModel.startEditing(selectedSong!!)
                                    }
                                },
                                modifier = Modifier.testTag("reader_edit_toggle")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit lyrics",
                                    tint = themeOnBackground
                                )
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(themeBackground)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // MAIN CONTENT AREA
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        AnimatedContent(
                            targetState = Pair(isAdminMode, selectedSong),
                            transitionSpec = {
                                fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                            },
                            label = "MainContentTransition"
                        ) { (adminState, songDetails) ->
                            when {
                                adminState -> {
                                    AdminEditorComponent(
                                        editingSong = editingSong,
                                        themeOnBackground = themeOnBackground,
                                        themePrimary = themePrimary,
                                        themeSurface = themeSurface,
                                        onSave = { title, eng, cat, lyr, engLyr, fLetter ->
                                            viewModel.saveSong(title, eng, cat, lyr, engLyr, fLetter)
                                        },
                                        onDelete = { song ->
                                            viewModel.deleteSong(song)
                                        },
                                        onCancel = {
                                            viewModel.setAdminMode(false)
                                        }
                                    )
                                }
                                songDetails != null -> {
                                    LyricReaderComponent(
                                        song = songDetails,
                                        fontSizeState = fontSizeState,
                                        isSerifState = isSerifState,
                                        themeOnBackground = themeOnBackground,
                                        themePrimary = themePrimary,
                                        themeSurface = themeSurface,
                                        isPro = isPremiumFlow,
                                        onFontSizeChange = { viewModel.setFontSize(it) },
                                        onFontSerifToggle = { viewModel.setSerifFont(it) },
                                        onRequestUnlock = { viewModel.setShowPremiumDialog(true) }
                                    )
                                }
                                else -> {
                                    SongLibraryComponent(
                                        songs = songs,
                                        searchQuery = searchQuery,
                                        allCategories = allCategories,
                                        themeOnBackground = themeOnBackground,
                                        themePrimary = themePrimary,
                                        themeSurface = themeSurface,
                                        selectedLetter = selectedLetter,
                                        showOnlyFavorites = showOnlyFavorites,
                                        onQueryChange = { viewModel.setSearchQuery(it) },
                                        onSelectSong = { viewModel.selectSong(it) },
                                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                                        onClearFilters = {
                                            viewModel.setSearchQuery("")
                                            viewModel.setSelectedLetter(null)
                                            viewModel.setShowOnlyFavorites(false)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // VERTICAL ALPHABET FILTER SIDEBAR (Only visible when browsing list)
                    if (selectedSong == null && !isAdminMode) {
                        val kannadaLetters = listOf("ಕ", "ಗ", "ಚ", "ಜ", "ತ", "ದ", "ನ", "ಪ", "ಬ", "ಮ", "ಯ", "ರ", "ಲ", "ವ", "ಶ", "ಸ", "ಹ", "ಅ", "ಆ", "ಇ", "ಉ", "ಎ", "ಒ")
                        val englishLetters = ('A'..'Z').map { it.toString() }
                        val activeAlphabet = if (isKannadaAlphabet) kannadaLetters else englishLetters

                        Column(
                            modifier = Modifier
                                .width(54.dp)
                                .fillMaxHeight()
                                .background(themeSurface.copy(alpha = 0.5f))
                                .border(
                                    width = 1.dp,
                                    color = themeOnBackground.copy(alpha = 0.1f)
                                )
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Alphabet language toggle
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(themePrimary.copy(alpha = 0.1f))
                                    .clickable { viewModel.toggleAlphabetLanguage() }
                                    .testTag("toggle_alphabet_lang"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isKannadaAlphabet) "ಕ" else "A",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themePrimary
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier
                                    .padding(vertical = 6.dp, horizontal = 12.dp),
                                color = themeOnBackground.copy(alpha = 0.1f)
                             )

                            // Scrollable list of alphabets
                            Box(modifier = Modifier.weight(1f)) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .verticalScroll(rememberScrollState()),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    activeAlphabet.forEach { letter ->
                                        val isCurrent = selectedLetter == letter
                                        val indicatorBg = if (isCurrent) themePrimary else Color.Transparent
                                        val indicatorTextColor = if (isCurrent) Color.White else themeOnBackground

                                        Box(
                                            modifier = Modifier
                                                .padding(vertical = 3.dp)
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(indicatorBg)
                                                .clickable { viewModel.setSelectedLetter(letter) }
                                                .testTag("alphabet_letter_$letter"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = letter,
                                                fontSize = if (isKannadaAlphabet) 13.sp else 12.sp,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                                color = indicatorTextColor
                                            )
                                        }
                                    }
                                }
                            }

                            // Clear filters shortcut at bottom of sidebar
                            if (selectedLetter != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                IconButton(
                                    onClick = { viewModel.setSelectedLetter(null) },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(
                                            themeOnBackground.copy(alpha = 0.08f),
                                            CircleShape
                                        )
                                        .testTag("clear_letter_filter")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear letter",
                                        modifier = Modifier.size(16.dp),
                                        tint = themePrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // SIMULATED PRIVATE IN-APP BILLING DIALOG / PREMIUM POPUP
                if (showPremiumDialog) {
                    PremiumBillingDialog(
                        isPremiumUnlocked = isPremiumFlow,
                        themeOnBackground = themeOnBackground,
                        themePrimary = themePrimary,
                        themeSurface = themeSurface,
                        activeThemeStr = currentThemeStr,
                        onUpdateThemeChoice = { viewModel.setThemeChoice(it) },
                        onToggleUnlock = { viewModel.unlockPremium(it) },
                        onDismiss = { viewModel.setShowPremiumDialog(false) }
                    )
                }

                // ADMIN PASSWORD PROMPT WITH PASSWORD IGNORER BYPASS
                if (showPasswordPrompt) {
                    var passwordText by remember { mutableStateOf("") }
                    var isError by remember { mutableStateOf(false) }

                    AlertDialog(
                        onDismissRequest = { viewModel.dismissPasswordPrompt() },
                        title = {
                            Column {
                                Text("ಅಡ್ಮಿನ್ ಪ್ರವೇಶಾವಕಾಶ ಪತ್ರ", fontWeight = FontWeight.Bold, color = themeOnBackground)
                                Text("Library Admin Gatekeeper", fontSize = 12.sp, color = themeOnBackground.copy(alpha = 0.6f))
                            }
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    "To add or modify song lyrics and titles, please enter the administrator passcode (e.g., 1234 or admin). Or click Bypass below!",
                                    fontSize = 14.sp,
                                    color = themeOnBackground
                                )
                                
                                OutlinedTextField(
                                    value = passwordText,
                                    onValueChange = {
                                        passwordText = it
                                        isError = false
                                    },
                                    label = { Text("Passcode") },
                                    placeholder = { Text("Eg: 1234") },
                                    singleLine = true,
                                    isError = isError,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_password_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = themePrimary,
                                        focusedLabelColor = themePrimary,
                                        focusedTextColor = themeOnBackground,
                                        unfocusedTextColor = themeOnBackground
                                    )
                                )

                                if (isError) {
                                    Text("ತಪ್ಪು ಪಾಸ್‌ಕೋಡ್! ದಯವಿಟ್ಟು ಬೈಪಾಸ್ ಬಳಸಿ.", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Column(
                                    modifier = Modifier
                                        .background(themePrimary.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                        .border(1.dp, themePrimary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        "⚡ PASSWORD IGNORER BYPASS:",
                                        fontSize = 11.sp,
                                        color = themePrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "You don't need a password! Tap 'Ignore & Bypass' below to unlock admin capability instantly.",
                                        fontSize = 11.sp,
                                        color = themeOnBackground.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    val ok = viewModel.verifyPassword(passwordText)
                                    if (!ok) {
                                        isError = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = themePrimary)
                            ) {
                                Text("ಪ್ರವೇಶಿಸು (Enter)")
                            }
                        },
                        dismissButton = {
                            Button(
                                onClick = { viewModel.bypassPassword() },
                                colors = ButtonDefaults.buttonColors(containerColor = themeSurface),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, themeOnBackground.copy(alpha = 0.2f)),
                                modifier = Modifier.testTag("bypass_password_button")
                            ) {
                                Text(
                                    "Bypass Password (ಇಗ್ನೋರ್)",
                                    color = themePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        containerColor = themeSurface
                    )
                }
            }
        }
    }
}

// 1. DATABASE LYRIC MAKER / ADMIN EDITOR
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEditorComponent(
    editingSong: Song?,
    themeOnBackground: Color,
    themePrimary: Color,
    themeSurface: Color,
    onSave: (String, String, String, String, String, String) -> Unit,
    onDelete: (Song) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf(editingSong?.title?.let { it.toString() } ?: "") }
    var englishTitle by remember { mutableStateOf(editingSong?.englishTitle?.let { it.toString() } ?: "") }
    var category by remember { mutableStateOf(editingSong?.category?.let { it.toString() } ?: "ಭಾವಗೀತೆಗಳು (Light Music)") }
    var lyrics by remember { mutableStateOf(editingSong?.lyrics?.let { it.toString() } ?: "") }
    var lyricsEnglish by remember { mutableStateOf(editingSong?.lyricsEnglish?.let { it.toString() } ?: "") }
    // Best letter index (first char of title usually)
    var firstLetter by remember { mutableStateOf(editingSong?.firstLetter?.let { it.toString() } ?: "") }

    var showDeleteConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(title) {
        if (title.isNotEmpty() && firstLetter.isEmpty()) {
            firstLetter = title.trim().take(1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("admin_editor_panel"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = themeSurface.copy(alpha = 0.6f)),
            border = BorderStroke(1.dp, themeOnBackground.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Admin Area",
                    tint = themePrimary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (editingSong != null) "ಗೀತೆ ತಿದ್ದುಪಡಿ" else "ಹೊಸ ಲಿರಿಕ್ಸ್ ಸೇರ್ಪಡೆ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = themeOnBackground
                    )
                    Text(
                        text = "Complete Local Control • Instant Offline Sync",
                        fontSize = 12.sp,
                        color = themeOnBackground.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Title Input (Kannada)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("ಹಾಡಿನ ಶೀರ್ಷಿಕೆ (Kannada Title)", fontSize = 14.sp) },
            placeholder = { Text("ಉದಾ: ಭಾಗ್ಯದ ಲಕ್ಷ್ಮಿ ಬಾರಮ್ಮ") },
            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Serif),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("editor_title_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = themePrimary,
                unfocusedBorderColor = themeOnBackground.copy(alpha = 0.2f),
                focusedLabelColor = themePrimary
            )
        )

        // English Transliterated Title Input
        OutlinedTextField(
            value = englishTitle,
            onValueChange = { englishTitle = it },
            label = { Text("English Title / Transliteration", fontSize = 14.sp) },
            placeholder = { Text("Eg: Bhagyada Lakshmi Baramma") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("editor_english_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = themePrimary,
                unfocusedBorderColor = themeOnBackground.copy(alpha = 0.2f),
                focusedLabelColor = themePrimary
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Category Selector
            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("ವರ್ಗೀಕರಣ (Category)", fontSize = 13.sp) },
                    placeholder = { Text("ಉದಾ: ಭಕ್ತಿ ಗೀತೆ") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_category_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themePrimary,
                        unfocusedBorderColor = themeOnBackground.copy(alpha = 0.2f)
                    )
                )
            }

        // Alpha tag (First letter mapping)
            Box(modifier = Modifier.width(100.dp)) {
                OutlinedTextField(
                    value = firstLetter,
                    onValueChange = { if (it.trim().length <= 2) firstLetter = it },
                    label = { Text("Index Letter", fontSize = 11.sp) },
                    placeholder = { Text("ಉದಾ: ಭ") },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_index_letter"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themePrimary,
                        unfocusedBorderColor = themeOnBackground.copy(alpha = 0.2f)
                    )
                )
            }
        }

        // Lyrics Textarea
        OutlinedTextField(
            value = lyrics,
            onValueChange = { lyrics = it },
            label = { Text("ಸಾಹಿತ್ಯ (Kannada Lyrics Unicode)", fontSize = 14.sp) },
            placeholder = { Text("ಭಾಗ್ಯದ ಲಕ್ಷ್ಮಿ ಬಾರಮ್ಮ...\n\nಹೆಜ್ಜೆಯ ಮೇಲೆ ಹೆಜ್ಜೆಯನ್ನಿಡುತ...") },
            minLines = 8,
            textStyle = LocalTextStyle.current.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 16.sp,
                lineHeight = 24.sp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("editor_lyrics_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = themePrimary,
                unfocusedBorderColor = themeOnBackground.copy(alpha = 0.2f),
                focusedLabelColor = themePrimary
            )
        )

        // English Lyrics Textarea (Alongside Kannada)
        OutlinedTextField(
            value = lyricsEnglish,
            onValueChange = { lyricsEnglish = it },
            label = { Text("English Transliterator & Lyrics (Optional)", fontSize = 14.sp) },
            placeholder = { Text("Bhagyada Lakshmi baramma...\n\nHejjeya mele hejjeyanniduta...") },
            minLines = 8,
            textStyle = LocalTextStyle.current.copy(
                fontFamily = FontFamily.SansSerif,
                fontSize = 15.sp,
                lineHeight = 22.sp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("editor_lyrics_english_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = themePrimary,
                unfocusedBorderColor = themeOnBackground.copy(alpha = 0.2f),
                focusedLabelColor = themePrimary
            )
        )

        // Action Rows
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Delete button (visible when editing existing)
            if (editingSong != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirmation = true },
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("editor_delete_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
                    border = BorderStroke(1.dp, Color(0xFFD32F2F))
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                    Spacer(Modifier.width(4.dp))
                    Text("ಕಿತ್ತುಹಾಕಿ")
                }
            }

            IconButton(
                onClick = onCancel,
                modifier = Modifier
                    .size(48.dp)
                    .background(themeOnBackground.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .border(1.dp, themeOnBackground.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Default.Close, contentDescription = "Cancel", tint = themeOnBackground)
            }

            Button(
                onClick = {
                    if (title.trim().isNotEmpty() && lyrics.trim().isNotEmpty()) {
                        onSave(title, englishTitle, category, lyrics, lyricsEnglish, firstLetter)
                    }
                },
                enabled = title.trim().isNotEmpty() && lyrics.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = themePrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1.5f)
                    .height(48.dp)
                    .testTag("editor_save_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = "Save")
                Spacer(modifier = Modifier.width(8.dp))
                Text("ಉಳಿಸಿ (Save Lyrics)", fontWeight = FontWeight.Bold)
            }
        }

        if (showDeleteConfirmation && editingSong != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmation = false },
                title = { Text("ಹಾಡನ್ನು ತೆಗೆದುಹಾಕಬೇಕೆ?") },
                text = { Text("Are you sure you want to delete '${editingSong.title}' from your local library? This is irreversible.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteConfirmation = false
                            onDelete(editingSong)
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD32F2F))
                    ) {
                        Text("ಹಾರಿಸಿ (Yes, Delete)")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmation = false }) {
                        Text("ರದ್ದು")
                    }
                },
                containerColor = themeSurface
            )
        }
    }
}

// 2. SONG LYRIC READER
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LyricReaderComponent(
    song: Song,
    fontSizeState: Float,
    isSerifState: Boolean,
    themeOnBackground: Color,
    themePrimary: Color,
    themeSurface: Color,
    isPro: Boolean,
    onFontSizeChange: (Float) -> Unit,
    onFontSerifToggle: (Boolean) -> Unit,
    onRequestUnlock: () -> Unit
) {
    var expandedControls by remember { mutableStateOf(false) }

    // Auto-scroll controller state
    var autoScrollActive by remember { mutableStateOf(false) }
    var autoScrollSpeed by remember { mutableStateOf(1) } // 1: Slow, 2: Medium, 3: Fast

    val scrollState = rememberScrollState()

    // Smooth programmatic scrolling loop
    LaunchedEffect(autoScrollActive, autoScrollSpeed) {
        if (autoScrollActive) {
            while (true) {
                val maxScroll = scrollState.maxValue
                if (scrollState.value >= maxScroll) {
                    autoScrollActive = false
                    break
                }
                val scrollAmount = autoScrollSpeed * 1.5f
                scrollState.scrollTo((scrollState.value + scrollAmount).toInt())
                kotlinx.coroutines.delay(40L)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("lyric_reader_panel")
    ) {
        // Song Detail Content using designated scrollState
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Category Chip / Label
                if (song.category.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .background(themePrimary.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = song.category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = themePrimary,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }

                // Massive typography-focused Title
                Text(
                    text = song.title,
                    fontSize = (fontSizeState + 6).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (isSerifState) FontFamily.Serif else FontFamily.SansSerif,
                    color = themeOnBackground,
                    textAlign = TextAlign.Center,
                    lineHeight = (fontSizeState + 12).sp
                )

                Text(
                    text = song.englishTitle,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = themeOnBackground.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 28.dp)
                )

                // Language Switcher Toggle Row
                var lyricLanguageMode by remember { mutableStateOf("Kannada") } // "Kannada" or "English"

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .widthIn(max = 280.dp)
                ) {
                    SegmentedButton(
                        selected = lyricLanguageMode == "Kannada",
                        onClick = { lyricLanguageMode = "Kannada" },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("ಕನ್ನಡ (Kannada)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    SegmentedButton(
                        selected = lyricLanguageMode == "English",
                        onClick = { lyricLanguageMode = "English" },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text("English", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Toggle logic deciding display lyrics string
                val lyricText = if (lyricLanguageMode == "English") {
                    val rawLyrEng = song.lyricsEnglish?.let { it.toString() }
                    if (rawLyrEng != null && rawLyrEng.trim().isNotEmpty()) {
                        rawLyrEng
                    } else {
                        "English lyrics transliteration is currently empty.\nTap the Edit icon on top to add English lyrics alongside Kannada!"
                    }
                } else {
                    song.lyrics?.let { it.toString() } ?: ""
                }

                // The actual Beautiful Lyrics Block
                Text(
                    text = lyricText,
                    fontSize = fontSizeState.sp,
                    fontFamily = if (isSerifState) FontFamily.Serif else FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    lineHeight = (fontSizeState * 1.55).sp,
                    color = themeOnBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 48.dp)
                        .testTag("lyrics_content_text")
                )
            }
        }

        // CONTROLS TRAY AT BOTTOM
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(themeSurface)
                .border(1.dp, themeOnBackground.copy(alpha = 0.1f))
                .animateContentSize()
        ) {
            // Header bar for controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedControls = !expandedControls }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Format Settings",
                        tint = themePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ಅಕ್ಷರ ಹೊಂದಾಣಿಕೆ (Text & Theme Controls)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = themeOnBackground
                    )
                }
                Text(
                    text = if (expandedControls) "▼" else "▲",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = themeOnBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(end = 4.dp)
                )
            }

            if (expandedControls) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Font style: Serif vs Sans Serif (Pro features indicator)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "ಅಕ್ಷರ ಶೈಲಿ (Font Style)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = themeOnBackground
                                )
                                if (!isPro) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "🔒",
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Text(
                                text = if (isSerifState) "Classic Serif (ಕನ್ನಡ ಸಾಹಿತ್ಯ)" else "Clean Sans (ಆಧುನಿಕ)",
                                fontSize = 11.sp,
                                color = themeOnBackground.copy(alpha = 0.5f)
                            )
                        }

                        SingleChoiceSegmentedButtonRow {
                            SegmentedButton(
                                selected = isSerifState,
                                onClick = {
                                    if (isPro) {
                                        onFontSerifToggle(true)
                                    } else {
                                        onRequestUnlock()
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                            ) {
                                Text("ಕುಸುರಿ (Serif)", fontSize = 11.sp)
                            }
                            SegmentedButton(
                                selected = !isSerifState,
                                onClick = {
                                    if (isPro) {
                                        onFontSerifToggle(false)
                                    } else {
                                        onRequestUnlock()
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                            ) {
                                Text("ಸರಳ (Sans)", fontSize = 11.sp)
                            }
                        }
                    }

                    // Font Size Slider
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ಅಕ್ಷರ ಸೈಜು (Font Size: ${fontSizeState.toInt()})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = themeOnBackground
                            )
                            if (!isPro && fontSizeState != 20f) {
                                Text(
                                    text = "🔒",
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Free can only toggle, Pro gets full slider range (14 .. 32)
                        Slider(
                            value = fontSizeState,
                            onValueChange = {
                                if (isPro) {
                                    onFontSizeChange(it)
                                } else {
                                    onRequestUnlock()
                                }
                            },
                            valueRange = 14f..32f,
                            steps = 9,
                            modifier = Modifier.testTag("font_size_slider"),
                            colors = SliderDefaults.colors(
                                activeTrackColor = themePrimary,
                                activeTickColor = themePrimary,
                                thumbColor = themePrimary
                            )
                        )
                    }

                    // Auto-Scroll Feature Block
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = themeOnBackground.copy(alpha = 0.1f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "ಸ್ವಯಂ ಚಲನೆ (Auto Scroll)",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = themeOnBackground
                                    )
                                    if (autoScrollActive) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Active",
                                            tint = themePrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    if (!isPro) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "🔒",
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                Text(
                                    text = "Hands-free teleprompter display for stage/practice.",
                                    fontSize = 11.sp,
                                    color = themeOnBackground.copy(alpha = 0.5f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    if (isPro) {
                                        autoScrollActive = !autoScrollActive
                                    } else {
                                        onRequestUnlock()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (autoScrollActive) themeOnBackground else themePrimary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("autoscroll_toggle")
                            ) {
                                Icon(
                                    imageVector = if (autoScrollActive) Icons.Default.Close else Icons.Default.PlayArrow,
                                    contentDescription = "Toggle Scrolling",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (autoScrollActive) "Pause" else "Auto Scroll",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Speed options (1x, 2x, 3x)
                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(40.dp)
                            ) {
                                val speeds = listOf(1, 2, 3)
                                speeds.forEachIndexed { index, speed ->
                                    SegmentedButton(
                                        selected = autoScrollSpeed == speed,
                                        onClick = {
                                            if (isPro) {
                                                autoScrollSpeed = speed
                                            } else {
                                                onRequestUnlock()
                                            }
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(index = index, count = speeds.size)
                                    ) {
                                        Text("${speed}x", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Bottom info for Free tier users
                    if (!isPro) {
                        Card(
                            modifier = Modifier.clickable { onRequestUnlock() },
                            colors = CardDefaults.cardColors(containerColor = themePrimary.copy(alpha = 0.08f)),
                            border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Premium Icon",
                                    tint = themePrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Unshackle Typography Parameters",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = themePrimary
                                    )
                                    Text(
                                        text = "Unlock infinite font resizing and elite aesthetic layouts.",
                                        fontSize = 11.sp,
                                        color = themeOnBackground.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. MAIN SONG LIBRARY
@Composable
fun SongLibraryComponent(
    songs: List<Song>,
    searchQuery: String,
    allCategories: List<String>,
    themeOnBackground: Color,
    themePrimary: Color,
    themeSurface: Color,
    selectedLetter: String?,
    showOnlyFavorites: Boolean,
    onQueryChange: (String) -> Unit,
    onSelectSong: (Song) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onClearFilters: () -> Unit
) {
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("song_library_panel")
    ) {
        // Aesthetic search card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, start = 16.dp, end = 16.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = themeSurface)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = themeOnBackground.copy(alpha = 0.4f)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = themeOnBackground.copy(alpha = 0.5f)
                            )
                        }
                    }
                },
                placeholder = {
                    Text(
                        "ಹುಡುಕಿ... Search song by title, lyrics, tag...",
                        fontSize = 13.sp,
                        color = themeOnBackground.copy(alpha = 0.4f)
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_field_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent
                )
            )
        }

        // Current filter indicator notification bar
        if (selectedLetter != null || showOnlyFavorites) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Active filters",
                        tint = themePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = buildString {
                            append("Filtering: ")
                            if (showOnlyFavorites) append("ಮಚ್ಚಿನವು (Favorites) ")
                            if (selectedLetter != null) append("'• Letter: $selectedLetter'")
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = themeOnBackground.copy(alpha = 0.7f)
                    )
                }

                Text(
                    text = "Clear All",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = themePrimary,
                    modifier = Modifier
                        .clickable { onClearFilters() }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        // Active song list
        if (songs.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Empty",
                        tint = themePrimary.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "ಯಾವುದೇ ಹಾಡುಗಳು ಸಿಗಲಿಲ್ಲ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = themeOnBackground.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "No songs matching search query or alphabet filter located offline. Tap the admin + icon to write one custom!",
                        fontSize = 12.sp,
                        color = themeOnBackground.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, start = 16.dp, end = 16.dp)
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = onClearFilters,
                        colors = ButtonDefaults.buttonColors(containerColor = themePrimary)
                    ) {
                        Text("Reset Search Filters", fontSize = 12.sp)
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("songs_list_view"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(songs, key = { it.id }) { song ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSong(song) }
                            .testTag("song_item_card_${song.id}"),
                        colors = CardDefaults.cardColors(containerColor = themeSurface.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, themeOnBackground.copy(alpha = 0.06f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Rounded index chip representation
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(themePrimary.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = song.firstLetter,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themePrimary
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    color = themeOnBackground
                                )
                                Text(
                                    text = song.englishTitle,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    color = themeOnBackground.copy(alpha = 0.5f)
                                )

                                if (song.category.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = song.category,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = themePrimary,
                                        modifier = Modifier
                                            .background(
                                                themePrimary.copy(alpha = 0.06f),
                                                RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            // Favorite direct toggler
                            IconButton(
                                onClick = { onToggleFavorite(song) },
                                modifier = Modifier.testTag("favorite_toggle_btn_${song.id}")
                            ) {
                                Icon(
                                    imageVector = if (song.isFavorite) Icons.Filled.Favorite else Icons.Outlined.HonorActive,
                                    contentDescription = "Toggle favorite",
                                    tint = if (song.isFavorite) Color(0xFFE91E63) else themeOnBackground.copy(alpha = 0.3f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 4. OFFLINE LOCAL PREMIUM BILLING DIALOG
@Composable
fun PremiumBillingDialog(
    isPremiumUnlocked: Boolean,
    themeOnBackground: Color,
    themePrimary: Color,
    themeSurface: Color,
    activeThemeStr: String,
    onUpdateThemeChoice: (String) -> Unit,
    onToggleUnlock: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("premium_dialog_panel"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = themeSurface),
            border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Icon Header
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(themePrimary.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Swara Sangraha Pro",
                        tint = themePrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = "Swara Sangraha Pro",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = themeOnBackground,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "One-time private activation locally saved on-device. Zero cloud syncing, keeping your activity completely private.",
                    fontSize = 12.sp,
                    color = themeOnBackground.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                HorizontalDivider(color = themeOnBackground.copy(alpha = 0.1f))

                // Premium benefits list
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PremiumFeatureRow(
                        icon = Icons.Default.Menu,
                        title = "Fine-tuned Font Sizing",
                        desc = "Unshackle text dimensions past default metrics.",
                        themePrimary = themePrimary,
                        themeOnBackground = themeOnBackground
                    )
                    PremiumFeatureRow(
                        icon = Icons.Default.Menu,
                        title = "Atmospheric Premium Themes",
                        desc = "Toggle Warm Matcha Wood & Midnight Rose templates.",
                        themePrimary = themePrimary,
                        themeOnBackground = themeOnBackground
                    )
                    PremiumFeatureRow(
                        icon = Icons.Default.Check,
                        title = "100% On-Device Privacy",
                        desc = "No email, no tracker codes, no telemetries.",
                        themePrimary = themePrimary,
                        themeOnBackground = themeOnBackground
                    )
                }

                HorizontalDivider(color = themeOnBackground.copy(alpha = 0.1f))

                // Active controls when Unlocked
                if (isPremiumUnlocked) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "✅ Premium Features Unlocked!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = themePrimary
                        )

                        // Theme select selector
                        Text(
                            text = "Select Palette Style:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = themeOnBackground
                        )

                        val themesList = listOf("Warm Ivory", "Santal Slate", "Forest Matcha", "Midnight Rose")
                        themesList.forEach { themeName ->
                            val isSelected = activeThemeStr == themeName
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onUpdateThemeChoice(themeName) }
                                    .testTag("theme_card_$themeName"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) themePrimary.copy(alpha = 0.15f) else themeSurface
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) themePrimary else themeOnBackground.copy(alpha = 0.1f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(themeName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = themeOnBackground)
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Active",
                                            tint = themePrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        TextButton(
                            onClick = { onToggleUnlock(false) },
                            colors = ButtonDefaults.textButtonColors(contentColor = themeOnBackground.copy(alpha = 0.5f))
                        ) {
                            Text("Simulate Free Version Default State", fontSize = 11.sp)
                        }
                    }
                } else {
                    // Payment action row (Simulated bottom billing trigger)
                    Button(
                        onClick = { onToggleUnlock(true) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("unlock_premium_buy")
                    ) {
                        Text("Simulate Local Billing Activation (₹149)", fontWeight = FontWeight.Bold)
                    }

                    TextButton(onClick = onDismiss) {
                        Text("No thanks, keep default model", color = themeOnBackground.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    themePrimary: Color,
    themeOnBackground: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = themePrimary,
            modifier = Modifier
                .size(18.dp)
                .padding(top = 1.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = themeOnBackground)
            Text(desc, fontSize = 10.sp, color = themeOnBackground.copy(alpha = 0.6f))
        }
    }
}

// Temporary indicator replacement mapping since Outlined.FavoriteBorder is sometimes mapped to other things in core icons
val Icons.Outlined.HonorActive: androidx.compose.ui.graphics.vector.ImageVector
    get() = Icons.Outlined.FavoriteBorder
