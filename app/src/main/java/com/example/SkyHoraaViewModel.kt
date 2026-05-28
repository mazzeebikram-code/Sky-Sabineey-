package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.theme.LavenderAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Streaming

// --- Models ---
data class Video(
    val id: String,
    val title: String,
    val description: String,
    val channelName: String,
    val channelAvatarInitials: String,
    val views: String,
    val timeAgo: String,
    val duration: String,
    val category: String,
    val initialLikes: Int,
    val commentsCount: Int,
    val isLiked: Boolean = false,
    val isDisliked: Boolean = false,
    val isSubscribed: Boolean = false,
    val videoAssetSeed: Int = 1 // Controls the mock canvas rendering pattern
)

data class Comment(
    val id: String,
    val videoId: String,
    val author: String,
    val authorInitials: String,
    val text: String,
    val timeAgo: String,
    val likes: Int
)

data class ShortItem(
    val id: String,
    val title: String,
    val channelName: String,
    val mockColorHex: Long, // Hex representation e.g. 0xFFD0BCFF
    val likesCount: Int,
    val commentsCount: Int,
    val isLiked: Boolean = false,
    val isSubscribed: Boolean = false
)

enum class AppTab {
    HOME, SHORTS, ADD, SUBS, LIBRARY
}

// --- Gemini REST API Data Classes (as specified in gemini-api SKILL.md) ---
@Serializable
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val tools: List<JsonObject>? = null,
    val systemInstruction: Content? = null
)

@Serializable
data class Content(
    val parts: List<Part>
)

@Serializable
data class Part(
    val text: String? = null
)

@Serializable
data class GenerationConfig(
    val temperature: Float? = null,
    val maxOutputTokens: Int? = null
)

@Serializable
data class GenerateContentResponse(
    val candidates: List<Candidate>
)

@Serializable
data class Candidate(
    val content: Content
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val json = Json { ignoreUnknownKeys = true }
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

// --- ViewModel ---
class SkyHoraaViewModel : ViewModel() {

    // Preloaded videos
    private val initialVideos = listOf(
        Video(
            id = "vid_1",
            title = "Exploring the Deep Sky: Beyond the Event Horizon of M87",
            description = "M87's supermassive black hole is one of the most mysterious gravity wells ever imaged by mankind. Today, we step beyond the light boundaries to explore what theories of relativity say about the event horizon itself.",
            channelName = "AstroNow",
            channelAvatarInitials = "AN",
            views = "1.2M",
            timeAgo = "4 hours ago",
            duration = "14:28",
            category = "Tech",
            initialLikes = 8400,
            commentsCount = 120,
            videoAssetSeed = 101
        ),
        Video(
            id = "vid_2",
            title = "The Future of AI Rendering in 2026",
            description = "Neural fields, real-time light diffusion models, and real-time generation. In this video, we review how generative models are scaling into three-dimensional gaming assets and changing simulation forever.",
            channelName = "TechVision",
            channelAvatarInitials = "TV",
            views = "440K",
            timeAgo = "2 days ago",
            duration = "08:42",
            category = "Tech",
            initialLikes = 3200,
            commentsCount = 88,
            videoAssetSeed = 102
        ),
        Video(
            id = "vid_3",
            title = "Sky Horaa Creator Summit: What's Next?",
            description = "Welcome sky horaa community! Meet our creators and explore our absolute newest roadmap. We share insights on the future of interactive visual streaming.",
            channelName = "Horaa Official",
            channelAvatarInitials = "HO",
            views = "89K",
            timeAgo = "1 week ago",
            duration = "21:05",
            category = "All",
            initialLikes = 1500,
            commentsCount = 42,
            videoAssetSeed = 103
        ),
        Video(
            id = "vid_4",
            title = "Neon Cyberpunk Synthwave Beat Mix [2 Hours]",
            description = "Immersive aesthetic cyber retro music loop. Great for coding, designing, reading, or chilling out. Made entirely of electronic retro synthesizers.",
            channelName = "MusicWave",
            channelAvatarInitials = "MW",
            views = "2.1M",
            timeAgo = "3 days ago",
            duration = "2:00:00",
            category = "Music",
            initialLikes = 125000,
            commentsCount = 450,
            videoAssetSeed = 104
        ),
        Video(
            id = "vid_5",
            title = "Elden Ring: Shadow of the Erdtree Boss Run (No Hit)",
            description = "The ultimate boss guide mapping every move, dodge patterns, weak spots, and phase transitions. This complete walkthrough covers all high-tier gear setups.",
            channelName = "EpicGamer",
            channelAvatarInitials = "EG",
            views = "750K",
            timeAgo = "10 hours ago",
            duration = "18:15",
            category = "Gaming",
            initialLikes = 45000,
            commentsCount = 330,
            videoAssetSeed = 105
        ),
        Video(
            id = "vid_6",
            title = "Deep Space Nebulae & Star Clusters Time-lapse",
            description = "A peaceful sequence of long exposure photographs capturing ionized interstellar gas and distant galaxies swirling in cosmic dust clouds.",
            channelName = "CosmicLapse",
            channelAvatarInitials = "CL",
            views = "310K",
            timeAgo = "1 day ago",
            duration = "11:52",
            category = "Tech",
            initialLikes = 9200,
            commentsCount = 65,
            videoAssetSeed = 106
        ),
        Video(
            id = "vid_7",
            title = "How to Code Jetpack Compose Custom Canvas Art",
            description = "Make your app look high-grade! In this tutorial, we will code customized radial gradients, overlay shadows, and smooth mathematical sine wave visualizations in Compose.",
            channelName = "CodeCraft",
            channelAvatarInitials = "CC",
            views = "50K",
            timeAgo = "5 hours ago",
            duration = "09:37",
            category = "Tech",
            initialLikes = 2100,
            commentsCount = 29,
            videoAssetSeed = 107
        )
    )

    // Preloaded shorts
    private val initialShorts = listOf(
        ShortItem("sh_1", "Inside a Black Hole Simulator 🕳️", "@SpaceShorts", 0xFF9E77F3, 150000, 3100),
        ShortItem("sh_2", "Speedrunning Minecraft in 30 Seconds ⏱️", "@CraftRunner", 0xFF81C784, 84000, 1500),
        ShortItem("sh_3", "Lo-Fi Beats for Midnight Coffee 🎧", "@LofiStudy", 0xFFFFB74D, 95000, 890),
        ShortItem("sh_4", "Cool Jetpack Compose Shader Hack! ⚡", "@ComposeDev", 0xFF4FC3F7, 34000, 410),
        ShortItem("sh_5", "sky horaa live from Summit! 🎤", "@HoraaOfficial", 0xFFF06292, 11000, 150)
    )

    // Comments database cache
    private val initialComments = mutableMapOf(
        "vid_1" to mutableListOf(
            Comment("c_1", "vid_1", "Jane Doe", "JD", "This event horizon simulation layout explanation is absolutely magnificent!", "2 hours ago", 321),
            Comment("c_2", "vid_1", "Alice Smith", "AS", "Imagine if black holes are just gates to other universes.", "3 hours ago", 120),
            Comment("c_3", "vid_1", "Prof. HawkingFan", "HF", "The physics math checks out perfectly. Great video!", "1 hour ago", 45)
        ),
        "vid_2" to mutableListOf(
            Comment("c_4", "vid_2", "CyberDev", "CD", "AI rendering is moving so fast I literally cannot catch up anymore.", "1 day ago", 412),
            Comment("c_5", "vid_2", "GraphicsGod", "GG", "Nothing beats raytracing physically yet, but the hybrid models are insane.", "12 hours ago", 54)
        ),
        "vid_3" to mutableListOf(
            Comment("c_6", "vid_3", "CommunityLover", "CL", "Super proud of what sky horaa has achieved! Love from Nepal!", "5 days ago", 87),
            Comment("c_7", "vid_3", "AppTester", "AT", "The Elegant Dark UI design of Sky Horaa is stunning.", "3 days ago", 13)
        )
    )

    // State flows
    private val _videos = MutableStateFlow(initialVideos)
    val videos = _videos.asStateFlow()

    private val _shorts = MutableStateFlow(initialShorts)
    val shorts = _shorts.asStateFlow()

    private val _comments = MutableStateFlow<Map<String, List<Comment>>>(initialComments)
    val comments = _comments.asStateFlow()

    private val _currentPlayingVideo = MutableStateFlow<Video?>(null)
    val currentPlayingVideo: StateFlow<Video?> = _currentPlayingVideo.asStateFlow()

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Subscribed list of channels in memory
    private val _subscribedChannels = MutableStateFlow(setOf("Horaa Official", "AstroNow"))
    val subscribedChannels: StateFlow<Set<String>> = _subscribedChannels.asStateFlow()

    // Library histories
    private val _watchHistory = MutableStateFlow<List<Video>>(emptyList())
    val watchHistory: StateFlow<List<Video>> = _watchHistory.asStateFlow()

    private val _likedVideoIds = MutableStateFlow<Set<String>>(emptySet())
    val likedVideoIds: StateFlow<Set<String>> = _likedVideoIds.asStateFlow()

    private val _watchLaterIds = MutableStateFlow<Set<String>>(emptySet())
    val watchLaterIds: StateFlow<Set<String>> = _watchLaterIds.asStateFlow()

    // Creator studios publishes state
    private val _uploadedVideosCount = MutableStateFlow(0)
    val uploadedVideosCount: StateFlow<Int> = _uploadedVideosCount.asStateFlow()

    // Gemini API states
    private val _geminiChatMessages = MutableStateFlow<List<Pair<String, Boolean>>>(emptyList()) // Pair of (Text, isUser)
    val geminiChatMessages = _geminiChatMessages.asStateFlow()

    private val _isGeminiLoading = MutableStateFlow(false)
    val isGeminiLoading = _isGeminiLoading.asStateFlow()

    private val _geminiVideoSummary = MutableStateFlow<String?>(null)
    val geminiVideoSummary = _geminiVideoSummary.asStateFlow()

    // Actions
    fun selectTab(tab: AppTab) {
        _activeTab.update { tab }
    }

    fun selectCategory(category: String) {
        _selectedCategory.update { category }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.update { query }
    }

    fun playVideo(video: Video?) {
        _currentPlayingVideo.update { video }
        if (video != null) {
            // Append to history
            _watchHistory.update { history ->
                val list = history.filter { it.id != video.id }.toMutableList()
                list.add(0, video)
                list
            }
            // Clear prior Gemini chat so we focus on the new video
            _geminiChatMessages.update { emptyList() }
            _geminiVideoSummary.update { null }
            // Auto generate trivia/summary via Gemini!
            generateGeminiVideoTrivia(video)
        }
    }

    fun toggleLike(videoId: String) {
        val liked = _likedVideoIds.value.contains(videoId)
        _likedVideoIds.update { set ->
            if (liked) set - videoId else set + videoId
        }
        // Update likes in feed
        _videos.update { list ->
            list.map { v ->
                if (v.id == videoId) {
                    v.copy(
                        isLiked = !liked,
                        isDisliked = false,
                        initialLikes = if (liked) v.initialLikes - 1 else v.initialLikes + 1
                    )
                } else v
            }
        }
        // Sync current playing video state
        val currentPlay = _currentPlayingVideo.value
        if (currentPlay != null && currentPlay.id == videoId) {
            _currentPlayingVideo.update {
                it?.copy(
                    isLiked = !liked,
                    isDisliked = false,
                    initialLikes = if (liked) it.initialLikes - 1 else it.initialLikes + 1
                )
            }
        }
    }

    fun toggleDislike(videoId: String) {
        _videos.update { list ->
            list.map { v ->
                if (v.id == videoId) {
                    val wasDisliked = v.isDisliked
                    v.copy(
                        isDisliked = !wasDisliked,
                        isLiked = false,
                        initialLikes = if (v.isLiked) v.initialLikes - 1 else v.initialLikes
                    )
                } else v
            }
        }
        _likedVideoIds.update { set -> set - videoId }
        
        val currentPlay = _currentPlayingVideo.value
        if (currentPlay != null && currentPlay.id == videoId) {
            _currentPlayingVideo.update {
                it?.copy(
                    isDisliked = !it.isDisliked,
                    isLiked = false,
                    initialLikes = if (it.isLiked) it.initialLikes - 1 else it.initialLikes
                )
            }
        }
    }

    fun toggleSubscribe(channelName: String) {
        val isSub = _subscribedChannels.value.contains(channelName)
        _subscribedChannels.update { set ->
            if (isSub) set - channelName else set + channelName
        }
        // Update matching videos
        _videos.update { list ->
            list.map { if (it.channelName == channelName) it.copy(isSubscribed = !isSub) else it }
        }
        val currentPlay = _currentPlayingVideo.value
        if (currentPlay != null && currentPlay.channelName == channelName) {
            _currentPlayingVideo.update { it?.copy(isSubscribed = !isSub) }
        }
    }

    fun toggleWatchLater(videoId: String) {
        _watchLaterIds.update { set ->
            if (set.contains(videoId)) set - videoId else set + videoId
        }
    }

    fun addComment(videoId: String, author: String, text: String) {
        if (text.isBlank()) return
        val newComment = Comment(
            id = "c_${System.currentTimeMillis()}",
            videoId = videoId,
            author = author,
            authorInitials = author.take(2).uppercase(),
            text = text,
            timeAgo = "Just now",
            likes = 0
        )
        // Update comments local database Map
        val currentMap = _comments.value.toMutableMap()
        val commentList = currentMap[videoId]?.toMutableList() ?: mutableListOf()
        commentList.add(0, newComment)
        currentMap[videoId] = commentList
        _comments.update { currentMap }

        // Increment counts on matching video
        _videos.update { list ->
            list.map { if (it.id == videoId) it.copy(commentsCount = it.commentsCount + 1) else it }
        }
        val currentPlay = _currentPlayingVideo.value
        if (currentPlay != null && currentPlay.id == videoId) {
            _currentPlayingVideo.update { it?.copy(commentsCount = it.commentsCount + 1) }
        }
    }

    fun publishCustomVideo(title: String, category: String, duration: String, description: String) {
        val generatedId = "vid_${System.currentTimeMillis()}"
        val newVideo = Video(
            id = generatedId,
            title = title,
            description = description,
            channelName = "My Channel",
            channelAvatarInitials = "MC",
            views = "1 view",
            timeAgo = "Just now",
            duration = if (duration.isBlank()) "04:30" else duration,
            category = if (category == "All") "Tech" else category,
            initialLikes = 1,
            commentsCount = 0,
            videoAssetSeed = (100..400).random(),
            isSubscribed = false
        )
        _videos.update { history ->
            val mutable = history.toMutableList()
            mutable.add(0, newVideo)
            mutable
        }
        _uploadedVideosCount.update { count -> count + 1 }
        // Auto navigate to home
        _activeTab.update { AppTab.HOME }
    }

    fun toggleShortsLike(shortId: String) {
        _shorts.update { list ->
            list.map { s ->
                if (s.id == shortId) {
                    val wasLiked = s.isLiked
                    s.copy(
                        isLiked = !wasLiked,
                        likesCount = if (wasLiked) s.likesCount - 1 else s.likesCount + 1
                    )
                } else s
            }
        }
    }

    fun clearHistory() {
        _watchHistory.update { emptyList() }
    }

    // --- Gemini AI Features ---

    private fun generateGeminiVideoTrivia(video: Video) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            _geminiVideoSummary.update { "Gemini API key is not configured in Secrets panel, but here's some trivia: This magnificent video is a highlight in our ${video.category} category, crafted beautifully for sky horaa watchers!" }
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val prompt = """
                Generate a paragraph of fascinating, creative science or entertainment trivia and key takeaways for a video titled:
                "${video.title}" (creator is ${video.channelName}).
                The video details are: ${video.description}.
                Keep the facts fascinating and highly educational, and write it in a friendly, conversational tone fitting for Sky Horaa. Limit to 3 lines.
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(temperature = 0.7f, maxOutputTokens = 150)
            )

            try {
                val response = RetrofitClient.service.generateContent(apiKey, request)
                val text = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
                withContext(Dispatchers.Main) {
                    if (!text.isNullOrBlank()) {
                        _geminiVideoSummary.update { text }
                    } else {
                        _geminiVideoSummary.update { "Fascinating facts are swirling in the universe! Watch now to gain full cosmic details of M87 and render loops." }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _geminiVideoSummary.update { "Unable to call Gemini, but remember that Space, Tech, and Music form the beautiful horizons of our sky horaa app!" }
                }
            }
        }
    }

    fun askGeminiAboutVideo(video: Video, userQuestion: String) {
        if (userQuestion.isBlank()) return
        
        // Append user question
        _geminiChatMessages.update { list -> list + (userQuestion to true) }
        _isGeminiLoading.update { true }

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Emulated answer
            viewModelScope.launch {
                kotlinx.coroutines.delay(1200)
                val dummyResponse = "Hey there! Since my virtual Gemini core is running of local systems, let me give you a creative answer! Concerning '${video.title}', it delves profoundly into structural elements. This matches sky horaa's cosmic aesthetic perfectly!"
                _geminiChatMessages.update { list -> list + (dummyResponse to false) }
                _isGeminiLoading.update { false }
            }
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val introPrompt = """
                You are Gemini AI, assistant for the sky horaa video app. Specifically answer questions regarding this video:
                Title: "${video.title}"
                Created by: "${video.channelName}"
                Category: "${video.category}"
                Description: "${video.description}"

                Answer user questions beautifully, with concise and cosmic flair.
            """.trimIndent()

            // Build conversation history nicely
            val chatHistoryText = _geminiChatMessages.value.joinToString("\n") { (text, isUser) ->
                if (isUser) "User: $text" else "Assistant: $text"
            }

            val finalPrompt = "$introPrompt\n\nDiscussion history so far:\n$chatHistoryText\n\nLatest user question: $userQuestion\n\nConcise assistant answer:"

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = finalPrompt)))),
                generationConfig = GenerationConfig(temperature = 0.8f, maxOutputTokens = 300)
            )

            try {
                val response = RetrofitClient.service.generateContent(apiKey, request)
                val responseText = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
                withContext(Dispatchers.Main) {
                    val actualText = responseText ?: "Cosmic wavelengths timed out. Please try asking again!"
                    _geminiChatMessages.update { list -> list + (actualText to false) }
                    _isGeminiLoading.update { false }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _geminiChatMessages.update { list -> list + ("An issue occurred while querying Gemini deep coordinates: ${e.message}" to false) }
                    _isGeminiLoading.update { false }
                }
            }
        }
    }
}
