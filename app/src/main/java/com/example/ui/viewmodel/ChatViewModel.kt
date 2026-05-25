package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiApiClient
import com.example.data.api.GeminiRequest
import com.example.data.api.GeminiContent
import com.example.data.api.GeminiPart
import com.example.data.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val userDao = db.userDao()
    private val chatDao = db.chatDao()
    private val messageDao = db.messageDao()
    private val statusDao = db.statusDao()
    private val callDao = db.callDao()
    private val blockedUserDao = db.blockedUserDao()
    private val reportDao = db.reportDao()

    // --- Authentication States ---
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // --- UI/Settings States ---
    private val _isDarkMode = MutableStateFlow(true) // default dark for WA looks cool
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // --- Typing Indicators ---
    // Key: ChatId, Value: PeerUsername is typing
    private val _typingStatus = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val typingStatus: StateFlow<Map<String, Boolean>> = _typingStatus.asStateFlow()

    // --- Active Screens & Navigation ---
    sealed class Screen {
        object Splash : Screen()
        object Login : Screen()
        object Home : Screen()
        data class ChatDetail(val chatId: String, val peerUsername: String) : Screen()
        object Profile : Screen()
        object Admin : Screen()
        object CallActive : Screen()
    }
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // --- Flows for Data ---
    val allChats: StateFlow<List<ChatEntity>> = chatDao.getAllChatsFlow()
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStatuses: StateFlow<List<StatusEntity>> = statusDao.getAllStatusesFlow()
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCalls: StateFlow<List<CallEntity>> = callDao.getAllCallsFlow()
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = userDao.getAllUsersFlow()
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReports: StateFlow<List<ReportEntity>> = reportDao.getAllReportsFlow()
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Message list of current chat
    private val _currentChatId = MutableStateFlow<String?>(null)
    val currentMessages: StateFlow<List<MessageEntity>> = _currentChatId
        .flatMapLatest { id ->
            if (id != null) messageDao.getMessagesForChatFlow(id) else flowOf(emptyList())
        }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Blocked list
    val currentBlockedUsers: StateFlow<List<BlockedUserEntity>> = currentUser
        .flatMapLatest { user ->
            if (user != null) blockedUserDao.getBlockedUsersFlow(user.username) else flowOf(emptyList())
        }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active Call State ---
    data class ActiveCallInfo(
        val peerUsername: String,
        val isVoice: Boolean,
        val isIncoming: Boolean,
        val callState: String, // "Ringing", "Connected", "Ended"
        val durationSeconds: Int = 0
    )
    private val _activeCall = MutableStateFlow<ActiveCallInfo?>(null)
    val activeCall: StateFlow<ActiveCallInfo?> = _activeCall.asStateFlow()

    init {
        // Pre-populate Database and self credentials inside coroutine
        viewModelScope.launch(Dispatchers.IO) {
            setupDefaultData()
            delay(1000)
            _currentScreen.value = Screen.Login
        }
    }

    private suspend fun setupDefaultData() {
        // 1. Create System Mock Users
        val systemUsers = listOf(
            UserEntity("RK", "rk@mchat.com", "", "Hey, I developed M Chat! Ask me about UI design! 📱💻", "rk_avatar", isOnline = true, isSystemUser = true),
            UserEntity("Sarah", "sarah@bakes.com", "", "Life is short, eat dessert first! 🥐🍓✈️", "sarah_avatar", isOnline = true, isSystemUser = true),
            UserEntity("Tech_Guru", "guru@hardware.com", "", " lubed linear switches and 4K displays. ⌨️🖥️", "tech_avatar", isOnline = false, isSystemUser = true),
            UserEntity("ChefBot", "chef@ai.com", "", "Gastronomical wonders under 10 minutes. 🍳🔥", "chef_avatar", isOnline = true, isSystemUser = true)
        )
        for (user in systemUsers) {
            if (userDao.getUserByUsername(user.username) == null) {
                userDao.insertUser(user)
            }
        }

        // 2. Pre-create standard statuses
        val defaultStatuses = listOf(
            StatusEntity(username = "RK", text = "Perfecting the M Chat color palette! Light + Dark modes are both super sharp! 🎨✨", timestamp = System.currentTimeMillis() - 3600000),
            StatusEntity(username = "Sarah", text = "Look at this perfect morning sourdough! 🥖📸", mediaType = "IMAGE_TEXT_BG", mediaData = "#2E7D32", timestamp = System.currentTimeMillis() - 7200000),
            StatusEntity(username = "Tech_Guru", text = "Building an asymmetrical split layout keyboard today ⌨️🛸", timestamp = System.currentTimeMillis() - 12000000)
        )
        for (st in defaultStatuses) {
            // Check if user already has recent status to prevent cluttering
            statusDao.insertStatus(st)
        }

        // 3. Pre-populate some historical Call Logs for default UX
        val defaultCalls = listOf(
            CallEntity(username = "Sarah", timestamp = System.currentTimeMillis() - 86400000, isVoice = true, isIncoming = true, status = "Missed"),
            CallEntity(username = "RK", timestamp = System.currentTimeMillis() - 2 * 86400000, isVoice = false, isIncoming = false, status = "Completed"),
            CallEntity(username = "Tech_Guru", timestamp = System.currentTimeMillis() - 3 * 86400000, isVoice = true, isIncoming = true, status = "Declined")
        )
        for (call in defaultCalls) {
            callDao.insertCall(call)
        }
    }

    // --- User Security & Session Methods ---

    fun login(emailOrUsername: String, passwordText: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _authError.value = null
            if (emailOrUsername.isBlank() || passwordText.isBlank()) {
                _authError.value = "Credentials cannot be blank"
                return@launch
            }

            val user = if (emailOrUsername.contains("@")) {
                userDao.getUserByEmail(emailOrUsername.trim())
            } else {
                userDao.getUserByUsername(emailOrUsername.trim())
            }

            if (user == null) {
                _authError.value = "User not found!"
            } else if (user.passwordHash != passwordText) {
                _authError.value = "Incorrect Password!"
            } else if (user.isBanned) {
                _authError.value = "This account has been banned by administrators."
            } else {
                // Login Success
                userDao.updateOnlineStatus(user.username, isOnline = true, lastSeen = System.currentTimeMillis())
                _currentUser.value = user.copy(isOnline = true)
                // create default chat rooms with RK, Sarah, Tech_Guru and ChefBot if not exists
                setupActiveChatsForUser(user.username)
                _currentScreen.value = Screen.Home
            }
        }
    }

    fun signUp(emailInput: String, usernameInput: String, passwordText: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _authError.value = null
            val email = emailInput.trim()
            val username = usernameInput.trim()
            val password = passwordText.trim()

            if (email.isBlank() || username.isBlank() || password.isBlank()) {
                _authError.value = "All fields are required"
                return@launch
            }

            if (!email.contains("@")) {
                _authError.value = "Invalid email format"
                return@launch
            }

            // check unique username
            if (userDao.getUserByUsername(username) != null) {
                _authError.value = "Username already exists!"
                return@launch
            }

            // check unique email
            if (userDao.getUserByEmail(email) != null) {
                _authError.value = "Email is already registered!"
                return@launch
            }

            val newUser = UserEntity(
                username = username,
                email = email,
                passwordHash = password,
                isOnline = true
            )
            userDao.insertUser(newUser)
            _currentUser.value = newUser
            setupActiveChatsForUser(username)
            _currentScreen.value = Screen.Home
        }
    }

    fun loginWithGoogleSimulated(email: String, name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _authError.value = null
            val username = name.replace(" ", "_").lowercase()
            var existingUser = userDao.getUserByUsername(username)
            if (existingUser == null) {
                // Auto create account
                val newUser = UserEntity(
                    username = username,
                    email = email,
                    passwordHash = "google_auth_token_simulated",
                    isOnline = true,
                    bio = "Logged in using Google!"
                )
                userDao.insertUser(newUser)
                existingUser = newUser
            }

            if (existingUser.isBanned) {
                _authError.value = "This account has been banned by administrators."
                return@launch
            }

            userDao.updateOnlineStatus(existingUser.username, isOnline = true, lastSeen = System.currentTimeMillis())
            _currentUser.value = existingUser.copy(isOnline = true)
            setupActiveChatsForUser(existingUser.username)
            _currentScreen.value = Screen.Home
        }
    }

    private suspend fun setupActiveChatsForUser(username: String) {
        // Pre-create some chat records with RK, Sarah, Tech_Guru and ChefBot
        val systemPeers = listOf("RK", "Sarah", "Tech_Guru", "ChefBot")
        for (peer in systemPeers) {
            val chatId = getChatId(username, peer)
            if (chatDao.getChatById(chatId) == null) {
                val lastMsg = when (peer) {
                    "RK" -> "Welcome to M Chat! Ask me anything about Compose or visual styling! 💾🕹️"
                    "Sarah" -> "Look at this perfect morning sourdough! 🥖📸"
                    "Tech_Guru" -> "Always go for high-refresh screens and clean OLED panels. Settle for nothing less."
                    else -> "Hi! Ready to cook some amazing meals today? Let's go! 🍳🍕"
                }
                chatDao.insertChat(ChatEntity(
                    chatId = chatId,
                    peerUsername = peer,
                    lastMessageText = lastMsg,
                    unreadCount = 1
                ))

                // Also insert a default welcome message
                messageDao.insertMessage(MessageEntity(
                    chatId = chatId,
                    sender = peer,
                    receiver = username,
                    text = lastMsg,
                    timestamp = System.currentTimeMillis() - 600000,
                    isRead = false
                ))
            }
        }
    }

    fun logout() {
        val user = _currentUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            userDao.updateOnlineStatus(user.username, isOnline = false, lastSeen = System.currentTimeMillis())
            _currentUser.value = null
            _currentScreen.value = Screen.Login
        }
    }

    // --- Search Users & Initiate Custom Chat ---

    fun searchAndCreateChat(searchQuery: String): String? {
        val user = _currentUser.value ?: return null
        if (searchQuery.trim().lowercase() == user.username.lowercase()) return null

        val targetPeer = allUsers.value.firstOrNull { it.username.lowercase() == searchQuery.trim().lowercase() }
        if (targetPeer == null) return null

        val chatId = getChatId(user.username, targetPeer.username)
        viewModelScope.launch(Dispatchers.IO) {
            if (chatDao.getChatById(chatId) == null) {
                chatDao.insertChat(ChatEntity(
                    chatId = chatId,
                    peerUsername = targetPeer.username,
                    lastMessageText = "Chat started.",
                    lastMessageTimestamp = System.currentTimeMillis(),
                    unreadCount = 0
                ))
            }
        }
        return chatId
    }

    // --- Settings, Customizations and Privacy ---

    fun updateProfileInfo(bio: String, profilePhoto: String, emailVisible: Boolean) {
        val user = _currentUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            userDao.updateProfile(user.username, bio, profilePhoto, emailVisible)
            _currentUser.value = user.copy(bio = bio, profilePhoto = profilePhoto, emailVisible = emailVisible)
        }
    }

    fun toggleMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun updateWallpaper(chatId: String, wallpaperColorHex: String) {
        viewModelScope.launch(Dispatchers.IO) {
            chatDao.updateWallpaper(chatId, wallpaperColorHex)
        }
    }

    fun blockUser(blockedUsername: String) {
        val currentUserVal = _currentUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            blockedUserDao.blockUser(BlockedUserEntity(currentUserVal.username, blockedUsername))
        }
    }

    fun unblockUser(blockedUsername: String) {
        val currentUserVal = _currentUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            blockedUserDao.unblockUser(BlockedUserEntity(currentUserVal.username, blockedUsername))
        }
    }

    fun reportUser(reportedUsername: String, reason: String) {
        val currentUserVal = _currentUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            reportDao.insertReport(ReportEntity(
                reporter = currentUserVal.username,
                reportedUser = reportedUsername,
                reason = reason
            ))
            // Auto block reports
            blockedUserDao.blockUser(BlockedUserEntity(currentUserVal.username, reportedUsername))
        }
    }

    // --- Real-time Messaging ---

    fun loadMessages(chatId: String) {
        _currentChatId.value = chatId
        val currentUserVal = _currentUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            messageDao.markAsRead(chatId, currentUserVal.username)
            val chat = chatDao.getChatById(chatId)
            if (chat != null) {
                chatDao.insertChat(chat.copy(unreadCount = 0))
            }
        }
    }

    fun sendMessage(
        chatId: String,
        receiverUsername: String,
        text: String,
        mediaType: String = "TEXT",
        mediaPath: String? = null,
        replyToId: Int? = null,
        replyText: String? = null
    ) {
        val sender = _currentUser.value?.username ?: return
        viewModelScope.launch(Dispatchers.IO) {
            // Check if blocked
            if (blockedUserDao.isUserBlocked(receiverUsername, sender) != null) {
                // The receiver blocked the sender, cannot send!
                return@launch
            }

            // Build and insert message
            val msg = MessageEntity(
                chatId = chatId,
                sender = sender,
                receiver = receiverUsername,
                text = text,
                timestamp = System.currentTimeMillis(),
                mediaType = mediaType,
                mediaPath = mediaPath,
                isRead = false,
                isDelivered = false,
                isSent = true,
                replyToId = replyToId,
                replyText = replyText
            )
            val insertedId = messageDao.insertMessage(msg)

            val displayMsg = when (mediaType) {
                "IMAGE" -> "📷 Image"
                "VIDEO" -> "🎥 Video"
                "VOICE" -> "🎤 Voice note"
                "DOCUMENT" -> "📄 Document"
                else -> text
            }

            chatDao.updateChatDetails(chatId, displayMsg, System.currentTimeMillis(), 0)

            // Simulating real-time checkmarks:
            // 1. Sent immediately (ticks are handled via isSent and isDelivered parameters)
            delay(500)
            messageDao.insertMessage(msg.copy(id = insertedId.toInt(), isSent = true, isDelivered = true))

            // 2. Trigger Peer Automated Response
            val peer = userDao.getUserByUsername(receiverUsername)
            if (peer != null && peer.isSystemUser) {
                triggerSystemUserResponse(chatId, receiverUsername, text)
            } else {
                // Mock simple peer response if customized offline user
                delay(1200)
                messageDao.insertMessage(msg.copy(id = insertedId.toInt(), isSent = true, isDelivered = true, isRead = true))
            }
        }
    }

    private fun triggerSystemUserResponse(chatId: String, peerName: String, userMessage: String) {
        viewModelScope.launch(Dispatchers.IO) {
            // Update typing indicator
            val currentIndicators = _typingStatus.value.toMutableMap()
            currentIndicators[chatId] = true
            _typingStatus.value = currentIndicators

            // Wait a realistic delay for typing
            delay(2500)

            val apiKey = GeminiApiClient.getApiKey()
            val replyText = if (apiKey != null) {
                try {
                    val systemPrompt = GeminiApiClient.getSystemPrompt(peerName)
                    val response = GeminiApiClient.service.generateContent(
                        apiKey,
                        GeminiRequest(
                            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = userMessage)))),
                            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt)))
                        )
                    )
                    response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                        ?: GeminiApiClient.getOfflineReply(peerName, userMessage)
                } catch (e: Exception) {
                    GeminiApiClient.getOfflineReply(peerName, userMessage)
                }
            } else {
                GeminiApiClient.getOfflineReply(peerName, userMessage)
            }

            // Add peer message
            val peerMsg = MessageEntity(
                chatId = chatId,
                sender = peerName,
                receiver = _currentUser.value?.username ?: "",
                text = replyText,
                timestamp = System.currentTimeMillis(),
                isRead = _currentChatId.value == chatId // read if active chat
            )
            messageDao.insertMessage(peerMsg)

            // Update chat details
            val unreads = if (_currentChatId.value == chatId) 0 else 1
            chatDao.updateChatDetails(chatId, replyText, System.currentTimeMillis(), unreads)

            // Close typing status
            val indicatorsAfter = _typingStatus.value.toMutableMap()
            indicatorsAfter[chatId] = false
            _typingStatus.value = indicatorsAfter

            // Mark user's message as read now that bot replied
            // (Simulates typing/reading flow)
            val unresolvedUserMsgs = currentMessages.value.filter { it.sender != peerName && !it.isRead }
            for (m in unresolvedUserMsgs) {
                messageDao.insertMessage(m.copy(isRead = true, isDelivered = true, isSent = true))
            }
        }
    }

    fun deleteMessage(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            messageDao.deleteMessage(id)
        }
    }

    fun reactToMessage(id: Int, emoji: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            messageDao.updateReaction(id, emoji)
        }
    }

    fun editMessage(id: Int, text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            messageDao.editMessage(id, text)
        }
    }

    fun pinChat(chatId: String, isPinned: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            chatDao.togglePin(chatId, isPinned)
        }
    }

    fun archiveChat(chatId: String, isArchived: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            chatDao.toggleArchive(chatId, isArchived)
        }
    }

    // --- Status/Story Features ---

    fun uploadStatus(textValue: String, colorThemeHex: String = "") {
        val user = _currentUser.value?.username ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val status = StatusEntity(
                username = user,
                text = textValue,
                mediaType = if (colorThemeHex.isNotEmpty()) "IMAGE_TEXT_BG" else "TEXT",
                mediaData = colorThemeHex,
                timestamp = System.currentTimeMillis()
            )
            statusDao.insertStatus(status)
        }
    }

    fun viewStatus(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            statusDao.incrementView(id)
        }
    }

    fun deleteStatusStory(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            statusDao.deleteStatus(id)
        }
    }

    // --- Voice and Video Calls Simulation ---

    fun startCall(peerUsername: String, isVoice: Boolean) {
        _activeCall.value = ActiveCallInfo(
            peerUsername = peerUsername,
            isVoice = isVoice,
            isIncoming = false,
            callState = "Ringing"
        )
        _currentScreen.value = Screen.CallActive

        viewModelScope.launch(Dispatchers.IO) {
            // simulated ring for 3 seconds then connect
            delay(3000)
            if (_activeCall.value?.callState == "Ringing") {
                _activeCall.value = _activeCall.value?.copy(callState = "Connected")
                // Start call timer ticking
                startCallTimer()
            }
        }
    }

    fun receiveIncomingCallSimulated(peerUsername: String, isVoice: Boolean) {
        _activeCall.value = ActiveCallInfo(
            peerUsername = peerUsername,
            isVoice = isVoice,
            isIncoming = true,
            callState = "Ringing"
        )
        _currentScreen.value = Screen.CallActive
    }

    fun acceptCall() {
        val call = _activeCall.value ?: return
        _activeCall.value = call.copy(callState = "Connected")
        startCallTimer()
    }

    fun declineCall() {
        hangUpCall("Declined")
    }

    fun hangUpCall(customStatus: String = "Completed") {
        val call = _activeCall.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            _activeCall.value = call.copy(callState = "Ended")

            // Log call history to database
            callDao.insertCall(CallEntity(
                username = call.peerUsername,
                timestamp = System.currentTimeMillis(),
                isVoice = call.isVoice,
                isIncoming = call.isIncoming,
                status = if (call.durationSeconds == 0 && call.isIncoming) "Missed" else customStatus
            ))

            delay(1000)
            _activeCall.value = null
            _currentScreen.value = Screen.Home
        }
    }

    private fun startCallTimer() {
        viewModelScope.launch(Dispatchers.Main) {
            while (_activeCall.value?.callState == "Connected") {
                delay(1000)
                val curr = _activeCall.value
                if (curr != null && curr.callState == "Connected") {
                    _activeCall.value = curr.copy(durationSeconds = curr.durationSeconds + 1)
                }
            }
        }
    }

    fun clearCalls() {
        viewModelScope.launch(Dispatchers.IO) {
            callDao.clearHistory()
        }
    }

    // --- Admin Dashboard Controller ---

    fun banUserFromAdmin(username: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userDao.banUser(username, isBanned = true)
            // If the banned user is currently logged in (for simulation), we kick them out!
            if (_currentUser.value?.username == username) {
                withContext(Dispatchers.Main) {
                    logout()
                }
            }
            // Auto signout status of banned user
            userDao.updateOnlineStatus(username, false, System.currentTimeMillis())
        }
    }

    fun unbanUserFromAdmin(username: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userDao.banUser(username, isBanned = false)
        }
    }

    fun dismissReport(reportId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            reportDao.deleteReport(reportId)
        }
    }

    // --- Back Navigation helper ---
    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    private fun getChatId(user1: String, user2: String): String {
        return if (user1 < user2) "${user1}_$user2" else "${user2}_$user1"
    }
}
