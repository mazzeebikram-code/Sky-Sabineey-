package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    private val viewModel: SkyHoraaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                SkyHoraaApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SkyHoraaApp(viewModel: SkyHoraaViewModel) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val currentPlayingVideo by viewModel.currentPlayingVideo.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("sky_horaa_root"),
        containerColor = DarkBg,
        bottomBar = {
            SkyHoraaBottomNavigation(
                activeTab = activeTab,
                onTabSelected = { viewModel.selectTab(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main views grouped by tab indices
            Crossfade(
                targetState = activeTab,
                animationSpec = spring(),
                modifier = Modifier.fillMaxSize(),
                label = "CoreTabCrossfade"
            ) { tab ->
                when (tab) {
                    AppTab.HOME -> HomeTabScreen(viewModel = viewModel)
                    AppTab.SHORTS -> ShortsTabScreen(viewModel = viewModel)
                    AppTab.ADD -> AddVideoTabScreen(viewModel = viewModel)
                    AppTab.SUBS -> SubscriptionsTabScreen(viewModel = viewModel)
                    AppTab.LIBRARY -> LibraryTabScreen(viewModel = viewModel)
                }
            }

            // High-fidelity Immersive overlay player when watching a video
            AnimatedVisibility(
                visible = currentPlayingVideo != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                currentPlayingVideo?.let { video ->
                    VideoPlayerOverlay(
                        video = video,
                        viewModel = viewModel,
                        onClose = { viewModel.playVideo(null) }
                    )
                }
            }
        }
    }
}

// --- Top Brand Header & Widgets ---
@Composable
fun SkyHoraaHeader(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onResetSearch: () -> Unit
) {
    var searchActive by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64dp)
            .background(DarkBg)
            .padding(horizontal = 16dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (searchActive) {
            TextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .weight(1f)
                    .height(52dp)
                    .testTag("search_bar_input"),
                placeholder = { Text("Search sky horaa...", color = TextSecondary) },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(26dp),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            searchActive = false
                            onResetSearch()
                            focusManager.clearFocus()
                        },
                        modifier = Modifier.testTag("search_cancel")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Search", tint = LavenderAccent)
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                }),
                singleLine = true
            )
        } else {
            // Identity Logo & Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(LavenderAccent, DeepViolet)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SH",
                        color = DarkBg,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "sky horaa",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.5).sp
                )
            }

            // Toolbar widgets
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16dp)
            ) {
                // Search Trigger Icon
                IconButton(
                    onClick = { searchActive = true },
                    modifier = Modifier
                        .size(36dp)
                        .testTag("search_trigger_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search icon",
                        tint = SteelBlue,
                        modifier = Modifier.size(22dp)
                    )
                }

                // Notification Center with high-density badging
                Box(
                    modifier = Modifier.clickable(
                        onClick = {},
                        interactionSource = remember { MutableInteractionSource() },
                        indication = rememberRipple(bounded = false, radius = 20.dp)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications bell",
                        tint = SteelBlue,
                        modifier = Modifier.size(24dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(8dp)
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(CoralRed)
                            .border(1.5dp, DarkBg, CircleShape)
                    )
                }

                // Profile Avatar badge
                Box(
                    modifier = Modifier
                        .size(32dp)
                        .clip(CircleShape)
                        .background(DeepViolet)
                        .border(1.dp, DarkBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "JS",
                        color = LavenderAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// --- Home Tab Component ---
@Composable
fun HomeTabScreen(viewModel: SkyHoraaViewModel) {
    val videosList by viewModel.videos.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val filteredCategoryList = remember(videosList, selectedCategory, searchQuery) {
        videosList.filter { video ->
            val matchesCategory = (selectedCategory == "All" || video.category.equals(selectedCategory, ignoreCase = true))
            val matchesSearch = (searchQuery.isBlank() || video.title.contains(searchQuery, ignoreCase = true) || video.description.contains(searchQuery, ignoreCase = true))
            matchesCategory && matchesSearch
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(DarkBg)) {
        // App header
        SkyHoraaHeader(
            searchQuery = searchQuery,
            onSearchChange = { viewModel.updateSearchQuery(it) },
            onResetSearch = { viewModel.updateSearchQuery("") }
        )

        // Filter chips bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkBg)
                .padding(vertical = 8dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16dp),
                horizontalArrangement = Arrangement.spacedBy(8dp)
            ) {
                val categories = listOf("All", "Tech", "Music", "Gaming", "Space")
                items(categories) { category ->
                    val isActive = category == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isActive) TextPrimary else DarkSurface)
                            .border(1.dp, if (isActive) Color.Transparent else DarkBorder, RoundedCornerShape(12.dp))
                            .clickable { viewModel.selectCategory(category) }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("category_chip_$category"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category,
                            color = if (isActive) DarkBg else SteelBlue,
                            fontSize = 13.sp,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Search Results & Video Feed List
        if (filteredCategoryList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.VideoLibrary,
                        contentDescription = "No Videos icon",
                        tint = SteelBlue,
                        modifier = Modifier.size(64dp)
                    )
                    Spacer(modifier = Modifier.height(16dp))
                    Text(
                        text = "No videos match search tags",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Try clearing queries or checkout other core categories.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80dp)
            ) {
                items(filteredCategoryList) { video ->
                    VideoCardItem(
                        video = video,
                        onClick = { viewModel.playVideo(video) }
                    )
                }
            }
        }
    }
}

// --- Video card Composable ---
@Composable
fun VideoCardItem(video: Video, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(bottom = 16dp)
            .testTag("video_item_${video.id}")
    ) {
        // Thumbnail card with beautiful custom preview elements
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(DarkSurface)
                .border(1.dp, DarkBorder)
        ) {
            // Simulated Visual stream generator canvas representation
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val baseColor = when (video.category.lowercase()) {
                            "gaming" -> Color(0xFFE07A5F)
                            "music" -> Color(0xFF3F37C9)
                            "space" -> Color(0xFF7209B7)
                            "tech" -> Color(0xFF3A86C8)
                            else -> Color(0xFF381E72)
                        }
                        
                        // Render stylish digital geometric background matching deep seeds
                        val bounds = size
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(baseColor.copy(alpha = 0.45f), Color.Transparent),
                                radius = bounds.width * 0.9f
                            )
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Video visual badge representing thumbnails
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(54dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Play Icon Preview",
                            tint = Color.White,
                            modifier = Modifier.size(32dp).padding(start = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = video.category.uppercase(),
                            color = LavenderAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            // Duration tag overlay bottom-right
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.85f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = video.duration,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Video statistics row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16dp),
            verticalAlignment = Alignment.Top
        ) {
            // Channel Avatar representation
            Box(
                modifier = Modifier
                    .size(40dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(LavenderAccent, DeepViolet)
                        )
                    )
                    .border(1.dp, DarkBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = video.channelAvatarInitials,
                    color = DarkBg,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = video.channelName,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = " • ",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${video.views} views",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = " • ",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = video.timeAgo,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// --- Vertically scrollable YouTube Shorts tab screen ---
@Composable
fun ShortsTabScreen(viewModel: SkyHoraaViewModel) {
    val shortsList by viewModel.shorts.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            flingBehavior = ScrollableDefaults.flingBehavior()
        ) {
            items(shortsList) { short ->
                ShortsViewerItem(
                    short = short,
                    onLikeClicked = { viewModel.toggleShortsLike(short.id) },
                    onSubscribeClicked = { viewModel.toggleSubscribe(short.channelName) }
                )
            }
        }

        // Header indicator overlaying the top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.ElectricBolt,
                    contentDescription = "Lightning Icon",
                    tint = CoralRed,
                    modifier = Modifier.size(24dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Shorts",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = "Camera Icon",
                    tint = Color.White,
                    modifier = Modifier.size(20dp)
                )
            }
        }
    }
}

@Composable
fun ShortsViewerItem(
    short: ShortItem,
    onLikeClicked: () -> Unit,
    onSubscribeClicked: () -> Unit
) {
    // Determine screen aspect ratio to mimic live stream feeds
    Box(
        modifier = Modifier
            .fillParentMaxSize()
            .background(Color(0xFF0D0E10))
            .testTag("shorts_item_${short.id}")
    ) {
        // High-fidelity background rendering
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(short.mockColorHex).copy(alpha = 0.2f),
                                Color(short.mockColorHex).copy(alpha = 0.5f),
                                Color.Black
                            )
                        )
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Visual loop details
            val infiniteTransition = rememberInfiniteTransition(label = "CircleWave")
            val radiusScale by infiniteTransition.animateFloat(
                initialValue = 0.4f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2500, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "radiusScale"
            )

            Box(
                modifier = Modifier
                    .size(160dp)
                    .drawBehind {
                        drawCircle(
                            color = Color(short.mockColorHex),
                            radius = size.width * radiusScale,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = LavenderAccent.copy(alpha = 0.35f),
                            radius = size.width * 0.45f
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = "Short Play Icon",
                    tint = Color.White,
                    modifier = Modifier.size(64dp)
                )
            }
        }

        // Overlay actions buttons on the bottom-right side
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 60dp, end = 12dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16dp)
        ) {
            // Likes button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onLikeClicked,
                    modifier = Modifier
                        .size(48dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        .testTag("shorts_like_btn")
                ) {
                    Icon(
                        imageVector = if (short.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like Short",
                        tint = if (short.isLiked) CoralRed else Color.White,
                        modifier = Modifier.size(24dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (short.likesCount >= 1000) "${(short.likesCount / 1000)}K" else "${short.likesCount}",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Comments info
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = {},
                    modifier = Modifier
                        .size(48dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Comment,
                        contentDescription = "Comments",
                        tint = Color.White,
                        modifier = Modifier.size(24dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${short.commentsCount}",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Share / Send
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(48dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share",
                    tint = Color.White,
                    modifier = Modifier.size(22dp)
                )
            }

            // Subscriptions info rotating avatar
            val rotationTransition = rememberInfiniteTransition(label = "AvatarRotate")
            val angle by rotationTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(6000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "angle"
            )

            Box(
                modifier = Modifier
                    .size(40dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.9f))
                    .border(2.dp, LavenderAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(32dp)
                        .clip(CircleShape)
                        .background(Brush.sweepGradient(listOf(LavenderAccent, DeepViolet)))
                )
            }
        }

        // Title and channel info on the bottom-left side
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.75f)
                .padding(start = 16dp, bottom = 48dp),
            verticalArrangement = Arrangement.spacedBy(8dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30dp)
                        .clip(CircleShape)
                        .background(LavenderAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = short.channelName.take(2).uppercase(),
                        color = DarkBg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = short.channelName,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(CoralRed)
                        .clickable(onClick = onSubscribeClicked)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "SUBSCRIBE",
                        color = DarkBg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Text(
                text = short.title,
                color = Color.White,
                fontSize = 15.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp
            )
        }
    }
}

// --- Creator Add Tab Composable ---
@Composable
fun AddVideoTabScreen(viewModel: SkyHoraaViewModel) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tech") }
    var scaffoldState = remember { SnackbarHostState() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(16dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DeepViolet.copy(alpha = 0.5f))
                        .border(1.dp, LavenderAccent, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Icon", tint = LavenderAccent)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Creator Studio",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Publish fresh streams to sky horaa video feed",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Title Input
            Column(verticalArrangement = Arrangement.spacedBy(6dp)) {
                Text("Video Title", color = SteelBlue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth().testTag("add_title_input"),
                    placeholder = { Text("E.g. Exploring Space Nebulae with Compose Animations", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = LavenderAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            // Duration Input
            Column(verticalArrangement = Arrangement.spacedBy(6dp)) {
                Text("Duration (Optional)", color = SteelBlue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    modifier = Modifier.fillMaxWidth().testTag("add_duration_input"),
                    placeholder = { Text("E.g. 12:45", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = LavenderAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            // Category Selection Row
            Column(verticalArrangement = Arrangement.spacedBy(6dp)) {
                Text("Category", color = SteelBlue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val opts = listOf("Tech", "Music", "Gaming", "Space")
                    opts.forEach { opt ->
                        val isSel = opt == category
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) LavenderAccent else DarkSurface)
                                .clickable { category = opt }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = opt,
                                color = if (isSel) DarkBg else SteelBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Description Box
            Column(verticalArrangement = Arrangement.spacedBy(6dp)) {
                Text("Video Description", color = SteelBlue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100dp)
                        .testTag("add_desc_input"),
                    placeholder = { Text("Describe what this video stream covers in full detail...", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = LavenderAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 4
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Row
            Button(
                onClick = {
                    if (title.isBlank()) return@Button
                    viewModel.publishCustomVideo(title, category, duration, description)
                    title = ""
                    description = ""
                    duration = ""
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52dp)
                    .testTag("publish_video_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LavenderAccent,
                    contentColor = DarkBg,
                    disabledContainerColor = DarkSurface,
                    disabledContentColor = TextSecondary
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Publish to sky horaa", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

// --- Subscriptions screen ---
@Composable
fun SubscriptionsTabScreen(viewModel: SkyHoraaViewModel) {
    val videosList by viewModel.videos.collectAsStateWithLifecycle()
    val subChannels by viewModel.subscribedChannels.collectAsStateWithLifecycle()

    val filteredList = remember(videosList, subChannels) {
        videosList.filter { subChannels.contains(it.channelName) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Simple toolbar
        Row(
            modifier = Modifier.fillMaxWidth().height(60dp).padding(horizontal = 16dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Subscriptions", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        // Subscribing creators horizontal carousel list
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16dp, vertical = 8dp),
            horizontalArrangement = Arrangement.spacedBy(16dp)
        ) {
            items(subChannels.toList()) { channel ->
                Column(
                    modifier = Modifier.clickable { },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(54dp)
                            .clip(CircleShape)
                            .background(Brush.sweepGradient(listOf(LavenderAccent, DeepViolet)))
                            .border(1.5dp, DarkBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = channel.take(2).uppercase(),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = channel,
                        color = SteelBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(60dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
            if (subChannels.isEmpty()) {
                item {
                    Text(
                        text = "Connect with top developers, music and space channels!",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 12dp)
                    )
                }
            }
        }

        Divider(color = DarkBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8dp))

        // Subscription Feed Grid
        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.SentimentDissatisfied,
                        contentDescription = "Emptiness Logo",
                        tint = SteelBlue,
                        modifier = Modifier.size(54dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No uploads on current horizon", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Once you subscribe to a channel or creators, their videos will appear instantly in this custom timeline.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80dp)
            ) {
                items(filteredList) { video ->
                    VideoCardItem(
                        video = video,
                        onClick = { viewModel.playVideo(video) }
                    )
                }
            }
        }
    }
}

// --- Library Statistics Screen ---
@Composable
fun LibraryTabScreen(viewModel: SkyHoraaViewModel) {
    val history by viewModel.watchHistory.collectAsStateWithLifecycle()
    val likedVideoIds by viewModel.likedVideoIds.collectAsStateWithLifecycle()
    val subCount by viewModel.subscribedChannels.collectAsStateWithLifecycle()
    val uploadsCount by viewModel.uploadedVideosCount.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(16dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44dp)
                    .clip(CircleShape)
                    .background(DeepViolet),
                contentAlignment = Alignment.Center
            ) {
                Text("JS", color = LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Johnny Skywatcher", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("@johnny_horaa • Himalayan Star Club", color = TextSecondary, fontSize = 12.sp)
            }
        }

        // Stats summary chips row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8dp)
        ) {
            // Liked Core Stats Box
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("${likedVideoIds.size}", color = LavenderAccent, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("Liked", color = TextSecondary, fontSize = 11.sp)
            }
            // Subscribed channels Stats Box
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("${subCount.size}", color = LavenderAccent, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("Channels", color = TextSecondary, fontSize = 11.sp)
            }
            // Uploads stats Box
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("$uploadsCount", color = LavenderAccent, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("My Uploads", color = TextSecondary, fontSize = 11.sp)
            }
        }

        // History Section
        Column(verticalArrangement = Arrangement.spacedBy(8dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.History, contentDescription = "History Icon", tint = LavenderAccent, modifier = Modifier.size(20dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("History", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                if (history.isNotEmpty()) {
                    Text(
                        text = "Clear all",
                        color = CoralRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { viewModel.clearHistory() }
                    )
                }
            }

            if (history.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No videos watched yet", color = TextSecondary, fontSize = 12.sp)
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12dp)
                ) {
                    items(history) { video ->
                        Column(
                            modifier = Modifier
                                .width(140dp)
                                .clickable { viewModel.playVideo(video) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(DarkSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = SteelBlue)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color.Black.copy(alpha = 0.8f))
                                        .padding(horizontal = 4.dp, vertical = 1dp)
                                ) {
                                    Text(video.duration, color = Color.White, fontSize = 9.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = video.title,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = video.channelName,
                                color = TextSecondary,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Action rows (Watch Later, Liked, Settings)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(DarkSurface)
        ) {
            LibraryRowItem(icon = Icons.Filled.Favorite, label = "Liked Videos", count = "${likedVideoIds.size}") {}
            Divider(color = DarkBorder, thickness = 1.dp)
            LibraryRowItem(icon = Icons.Filled.WatchLater, label = "Watch Later", count = "3 items") {}
            Divider(color = DarkBorder, thickness = 1.dp)
            LibraryRowItem(icon = Icons.Filled.LiveTv, label = "Your Streams", count = "$uploadsCount published") {}
            Divider(color = DarkBorder, thickness = 1.dp)
            LibraryRowItem(icon = Icons.Filled.Settings, label = "Advanced Settings", count = "Auto HDR") {}
        }

        Spacer(modifier = Modifier.height(40dp))
    }
}

@Composable
fun LibraryRowItem(icon: ImageVector, label: String, count: String, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16dp, vertical = 14dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = SteelBlue, modifier = Modifier.size(20dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        Text(count, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

// --- Active Video Playback Immersive Overlay Overlay Window ---
@Composable
fun VideoPlayerOverlay(
    video: Video,
    viewModel: SkyHoraaViewModel,
    onClose: () -> Unit
) {
    val commentsByVid by viewModel.comments.collectAsStateWithLifecycle()
    val commentsList = remember(commentsByVid, video.id) { commentsByVid[video.id] ?: emptyList() }
    val geminiChatMessages by viewModel.geminiChatMessages.collectAsStateWithLifecycle()
    val isGeminiLoading by viewModel.isGeminiLoading.collectAsStateWithLifecycle()
    val geminiVideoSummary by viewModel.geminiVideoSummary.collectAsStateWithLifecycle()

    var userCommentText by remember { mutableStateOf("") }
    var geminiQuestionText by remember { mutableStateOf("") }
    var detailTabSelected by remember { mutableStateOf(0) } // 0 = Comment Feed, 1 = Ask Gemini Chatbot

    var showDescSheet by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    // Animated Rendering controls for simulating play/pause
    var isPlaying by remember { mutableStateOf(true) }
    var videoProgress by remember { mutableStateOf(0.42f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                kotlinx.coroutines.delay(1000)
                videoProgress = (videoProgress + 0.005f).coerceAtMost(1f)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .testTag("immersive_video_overlay")
    ) {
        // 1. Title bar for mobile-first back tracking
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56dp)
                .background(Color.Black)
                .padding(horizontal = 8dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("close_player_btn")) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back icon", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                video.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        // 2. Beautiful animated simulator representing actual live streams
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "StarMovement")
            val starAnimFactor by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 6.28f,
                animationSpec = infiniteRepeatable(
                    animation = tween(15000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "starAnimFactor"
            )

            // Drawing high-craft science visual simulator onto canvas
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            ) {
                val cw = size.width
                val ch = size.height

                // Radial deep space background gradient
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF381E72).copy(alpha = 0.5f), Color.Black),
                        radius = cw * 0.8f
                    )
                )

                // Render customized canvas planetary rings using video seed factors
                val ringsCount = (video.videoAssetSeed % 4) + 2
                for (i in 1..ringsCount) {
                    val radius = (cw * 0.12f * i) * (0.8f + 0.1f * sin(starAnimFactor.toDouble() + i).toFloat())
                    drawCircle(
                        color = when (video.category.lowercase()) {
                            "gaming" -> Color(0xFFE07A5F).copy(alpha = 0.15f * i)
                            "music" -> Color(0xFF3F37C9).copy(alpha = 0.15f * i)
                            "space", "tech" -> Color(0xFF7209B7).copy(alpha = 0.15f * i)
                            else -> LavenderAccent.copy(alpha = 0.15f * i)
                        },
                        radius = radius,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Star core tracker
                drawCircle(
                    color = Color.White.copy(alpha = 0.8f),
                    radius = 24.dp.toPx()
                )
                drawCircle(
                    color = LavenderAccent,
                    radius = 12.dp.toPx()
                )
            }

            // Scrub indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
                    .padding(horizontal = 16dp, vertical = 8dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Play/Pause button
                IconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier.size(32dp).testTag("play_pause_video")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Play Toggles",
                        tint = Color.White,
                        modifier = Modifier.size(24dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Real-time continuous stream bar
                LinearProgressIndicator(
                    progress = { videoProgress },
                    modifier = Modifier.weight(1f).height(4dp).clip(RoundedCornerShape(2dp)),
                    color = CoralRed,
                    trackColor = Color.White.copy(alpha = 0.3f),
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = video.duration,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 3. Interactive details scroll pane containing description, comment sections and chatbot interfaces
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(DarkBg),
            contentPadding = PaddingValues(16dp)
        ) {
            // Header stats details
            item {
                Text(
                    text = video.title,
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 24.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showDescSheet = !showDescSheet },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${video.views} views • ${video.timeAgo}",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "more...",
                        color = LavenderAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Expanded Description drawer
            item {
                AnimatedVisibility(visible = showDescSheet) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurface)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = video.description,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Channel detail info & subscriber integrations
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkSurface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38dp)
                            .clip(CircleShape)
                            .background(LavenderAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(video.channelAvatarInitials, color = DarkBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(video.channelName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("3.4M subscribers", color = TextSecondary, fontSize = 11.sp)
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (video.isSubscribed) DarkBg else TextPrimary)
                            .border(1.dp, if (video.isSubscribed) DarkBorder else Color.Transparent, CircleShape)
                            .clickable { viewModel.toggleSubscribe(video.channelName) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("subscribe_details_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (video.isSubscribed) "Subscribed" else "Subscribe",
                            color = if (video.isSubscribed) SteelBlue else DarkBg,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Real-time UI Action row selectors representing Likes, disliker overlays
            item {
                Spacer(modifier = Modifier.height(13.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8dp)
                ) {
                    // Like button
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DarkSurface)
                            .clickable { viewModel.toggleLike(video.id) }
                            .padding(horizontal = 14dp, vertical = 8dp)
                            .testTag("video_like_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (video.isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                            contentDescription = "Like Icon",
                            tint = if (video.isLiked) CoralRed else Color.White,
                            modifier = Modifier.size(16dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${video.initialLikes}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Disliker
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DarkSurface)
                            .clickable { viewModel.toggleDislike(video.id) }
                            .padding(horizontal = 14dp, vertical = 8dp)
                            .testTag("video_dislike_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (video.isDisliked) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
                            contentDescription = "Dislike Icon",
                            tint = if (video.isDisliked) CoralRed else Color.White,
                            modifier = Modifier.size(16dp)
                        )
                    }

                    // Watch Later
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DarkSurface)
                            .clickable { viewModel.toggleWatchLater(video.id) }
                            .padding(horizontal = 14dp, vertical = 8dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.WatchLater, contentDescription = "Watch Later", tint = SteelBlue, modifier = Modifier.size(16dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Later", color = Color.White, fontSize = 11.sp)
                    }
                }
            }

            // 4. Gemini Trivia section matching state caches
            item {
                geminiVideoSummary?.let { summary ->
                    Spacer(modifier = Modifier.height(16dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(DeepViolet.copy(alpha = 0.45f), DarkSurface)))
                            .border(1.dp, LavenderAccent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.ElectricBolt, contentDescription = "AI icon", tint = LavenderAccent, modifier = Modifier.size(16dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("sky horaa AI Insights", color = LavenderAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = summary,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            // Detail layout Tabs (Comments vs Gemini Chat)
            item {
                Spacer(modifier = Modifier.height(20dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurface),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Chat option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (detailTabSelected == 0) DeepViolet else Color.Transparent)
                            .clickable { detailTabSelected = 0 }
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Comments (${video.commentsCount})",
                            color = if (detailTabSelected == 0) LavenderAccent else SteelBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Gemini assistant chatbot tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (detailTabSelected == 1) DeepViolet else Color.Transparent)
                            .clickable { detailTabSelected = 1 }
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = if (detailTabSelected == 1) LavenderAccent else SteelBlue,
                                modifier = Modifier.size(12dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Ask AI Assistant",
                                color = if (detailTabSelected == 1) LavenderAccent else SteelBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Tab 0: Comments display and additions
            if (detailTabSelected == 0) {
                // Inline Add Comment
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = userCommentText,
                            onValueChange = { userCommentText = it },
                            modifier = Modifier
                                .weight(1f)
                                .height(50dp)
                                .testTag("comment_input"),
                            placeholder = { Text("Add comments in sky horaa context...", color = TextSecondary, fontSize = 13.sp) },
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(25.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (userCommentText.isNotBlank()) {
                                    viewModel.addComment(video.id, "Johnny Skywatcher", userCommentText)
                                    userCommentText = ""
                                    focusManager.clearFocus()
                                }
                            },
                            modifier = Modifier
                                .size(46dp)
                                .clip(CircleShape)
                                .background(LavenderAccent)
                                .testTag("post_comment_btn")
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = "Send", tint = DarkBg, modifier = Modifier.size(18dp))
                        }
                    }
                }

                if (commentsList.isEmpty()) {
                    item {
                        Text(
                            text = "No comments on this stream yet. Start conversation loops above!",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16dp),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    items(commentsList) { comment ->
                        CommentRowItem(comment = comment)
                    }
                }
            } else {
                // Tab 1: AI Assistant Chatbot panel
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurface)
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8dp)) {
                            Text(
                                text = "Have custom questions about '${video.title}'? Send queries, and Gemini will discuss relativity, gaming setups or track chords!",
                                color = SteelBlue,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )

                            // AI Chat History List
                            if (geminiChatMessages.isEmpty()) {
                                Text(
                                    text = "Ask questions like:\n• 'What are coordinates of M87 black hole?'\n• 'Suggest similar track styles'",
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(top = 4dp)
                                )
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4dp)
                                ) {
                                    geminiChatMessages.forEach { (msgText, isUser) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isUser) LavenderAccent else DarkBg)
                                                    .padding(10.dp)
                                                    .widthIn(max = 240.dp)
                                            ) {
                                                Text(
                                                    text = msgText,
                                                    color = if (isUser) DarkBg else TextPrimary,
                                                    fontSize = 12.sp,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }
                                    }

                                    // Loading indicator
                                    if (isGeminiLoading) {
                                        Row(
                                            horizontalArrangement = Arrangement.Start,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(top = 4dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = LavenderAccent,
                                                modifier = Modifier.size(16dp),
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Gemini is exploring cosmic dimensions...", color = TextSecondary, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }

                            // Question controller
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextField(
                                    value = geminiQuestionText,
                                    onValueChange = { geminiQuestionText = it },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48dp)
                                        .testTag("gemini_chat_input"),
                                    placeholder = { Text("Ask Gemini about this video...", color = TextSecondary, fontSize = 12.sp) },
                                    colors = TextFieldDefaults.colors(
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                        focusedContainerColor = DarkBg,
                                        unfocusedContainerColor = DarkBg,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    ),
                                    shape = RoundedCornerShape(24.dp),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(
                                    onClick = {
                                        if (geminiQuestionText.isNotBlank()) {
                                            viewModel.askGeminiAboutVideo(video, geminiQuestionText)
                                            geminiQuestionText = ""
                                            focusManager.clearFocus()
                                        }
                                    },
                                    modifier = Modifier
                                        .size(42dp)
                                        .clip(CircleShape)
                                        .background(LavenderAccent)
                                        .testTag("post_gemini_chat_btn")
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = "Submit question", tint = DarkBg, modifier = Modifier.size(16dp))
                                }
                            }
                        }
                    }
                }
            }

            // Margin bottom
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

// --- Comment feed item ---
@Composable
fun CommentRowItem(comment: Comment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Initials avatar badge
        Box(
            modifier = Modifier
                .size(32dp)
                .clip(CircleShape)
                .background(DeepViolet)
                .border(1.dp, DarkBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(comment.authorInitials, color = LavenderAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(comment.author, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(comment.timeAgo, color = TextSecondary, fontSize = 10.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(comment.text, color = TextPrimary, fontSize = 13.sp, lineHeight = 17.sp)
        }
    }
}

// --- Custom Bottom Navigation of Elegant Dark theme ---
@Composable
fun SkyHoraaBottomNavigation(
    activeTab: AppTab,
    onTabSelected: (AppTab) -> Unit
) {
    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(72dp)
            .testTag("sky_horaa_tab_bar"),
        containerColor = Color(0xFF1C1B1F),
        tonalElevation = 8.dp
    ) {
        val navItems = listOf(
            Triple(AppTab.HOME, "Home", Icons.Filled.Home),
            Triple(AppTab.SHORTS, "Shorts", Icons.Filled.ElectricBolt),
            Triple(AppTab.ADD, "Create", Icons.Filled.AddCircleOutline),
            Triple(AppTab.SUBS, "Subs", Icons.Filled.Subscriptions),
            Triple(AppTab.LIBRARY, "Library", Icons.Filled.VideoLibrary)
        )

        navItems.forEach { (tab, label, icon) ->
            val isSelected = tab == activeTab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(24dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = LavenderAccent,
                    unselectedIconColor = SteelBlue,
                    selectedTextColor = LavenderAccent,
                    unselectedTextColor = SteelBlue,
                    indicatorColor = DeepViolet
                ),
                modifier = Modifier.testTag("nav_item_${label.lowercase()}")
            )
        }
    }
}
