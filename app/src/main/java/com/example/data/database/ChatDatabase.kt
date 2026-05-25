package com.example.data.database

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Room Entities ---

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val username: String,
    val email: String,
    val passwordHash: String,
    val bio: String = "Hey there! I am using M Chat.",
    val profilePhoto: String = "", // e.g. a seed string or color index
    val isOnline: Boolean = false,
    val lastSeen: Long = System.currentTimeMillis(),
    val emailVisible: Boolean = false,
    val isBanned: Boolean = false,
    val isSystemUser: Boolean = false
)

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val chatId: String,
    val peerUsername: String,
    val lastMessageText: String = "",
    val lastMessageTimestamp: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val chatWallpaper: String = "" // custom color or theme identifier
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chatId: String,
    val sender: String,
    val receiver: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val mediaType: String = "TEXT", // "TEXT", "IMAGE", "VIDEO", "VOICE", "DOCUMENT"
    val mediaPath: String? = null,
    val isRead: Boolean = false,
    val isDelivered: Boolean = true,
    val isSent: Boolean = true,
    val replyToId: Int? = null,
    val replyText: String? = null,
    val reaction: String? = null,
    val isEdited: Boolean = false
)

@Entity(tableName = "statuses")
data class StatusEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val text: String = "",
    val mediaType: String = "TEXT", // "TEXT" or "IMAGE_TEXT_BG" or "IMAGE"
    val mediaData: String = "", // text string or simulated url
    val timestamp: Long = System.currentTimeMillis(),
    val viewCount: Int = 0
)

@Entity(tableName = "calls")
data class CallEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isVoice: Boolean = true,
    val isIncoming: Boolean = true,
    val status: String = "Missed" // "Missed", "Completed", "Declined"
)

@Entity(tableName = "blocked_users", primaryKeys = ["username", "blockedUsername"])
data class BlockedUserEntity(
    val username: String,
    val blockedUsername: String
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reporter: String,
    val reportedUser: String,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis()
)

// --- DAOs ---

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE username = :username")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET isOnline = :isOnline, lastSeen = :lastSeen WHERE username = :username")
    suspend fun updateOnlineStatus(username: String, isOnline: Boolean, lastSeen: Long)

    @Query("UPDATE users SET bio = :bio, profilePhoto = :profilePhoto, emailVisible = :emailVisible WHERE username = :username")
    suspend fun updateProfile(username: String, bio: String, profilePhoto: String, emailVisible: Boolean)

    @Query("UPDATE users SET isBanned = :isBanned WHERE username = :username")
    suspend fun banUser(username: String, isBanned: Boolean)

    @Query("DELETE FROM users WHERE username = :username")
    suspend fun deleteUser(username: String)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chats ORDER BY isPinned DESC, lastMessageTimestamp DESC")
    fun getAllChatsFlow(): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE chatId = :chatId")
    suspend fun getChatById(chatId: String): ChatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity)

    @Query("UPDATE chats SET lastMessageText = :text, lastMessageTimestamp = :timestamp, unreadCount = :unreads WHERE chatId = :chatId")
    suspend fun updateChatDetails(chatId: String, text: String, timestamp: Long, unreads: Int)

    @Query("UPDATE chats SET isPinned = :isPinned WHERE chatId = :chatId")
    suspend fun togglePin(chatId: String, isPinned: Boolean)

    @Query("UPDATE chats SET isArchived = :isArchived WHERE chatId = :chatId")
    suspend fun toggleArchive(chatId: String, isArchived: Boolean)

    @Query("UPDATE chats SET chatWallpaper = :wallpaper WHERE chatId = :chatId")
    suspend fun updateWallpaper(chatId: String, wallpaper: String)

    @Query("DELETE FROM chats WHERE chatId = :chatId")
    suspend fun deleteChat(chatId: String)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    fun getMessagesForChatFlow(chatId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE id = :id")
    suspend fun getMessageById(id: Int): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteMessage(id: Int)

    @Query("UPDATE messages SET text = :text, isEdited = 1 WHERE id = :id")
    suspend fun editMessage(id: Int, text: String)

    @Query("UPDATE messages SET reaction = :reaction WHERE id = :id")
    suspend fun updateReaction(id: Int, reaction: String?)

    @Query("UPDATE messages SET isRead = 1 WHERE chatId = :chatId AND receiver = :username")
    suspend fun markAsRead(chatId: String, username: String)

    @Query("SELECT COUNT(*) FROM messages WHERE chatId = :chatId AND receiver = :username AND isRead = 0")
    suspend fun getUnreadCount(chatId: String, username: String): Int
}

@Dao
interface StatusDao {
    @Query("SELECT * FROM statuses ORDER BY timestamp DESC")
    fun getAllStatusesFlow(): Flow<List<StatusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatus(status: StatusEntity)

    @Query("DELETE FROM statuses WHERE id = :id")
    suspend fun deleteStatus(id: Int)

    @Query("SELECT * FROM statuses WHERE username = :username ORDER BY timestamp DESC")
    suspend fun getStatusesByUser(username: String): List<StatusEntity>

    @Query("UPDATE statuses SET viewCount = viewCount + 1 WHERE id = :id")
    suspend fun incrementView(id: Int)
}

@Dao
interface CallDao {
    @Query("SELECT * FROM calls ORDER BY timestamp DESC")
    fun getAllCallsFlow(): Flow<List<CallEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCall(call: CallEntity)

    @Query("DELETE FROM calls")
    suspend fun clearHistory()
}

@Dao
interface BlockedUserDao {
    @Query("SELECT * FROM blocked_users WHERE username = :username")
    fun getBlockedUsersFlow(username: String): Flow<List<BlockedUserEntity>>

    @Query("SELECT * FROM blocked_users WHERE username = :username AND blockedUsername = :blockedUsername")
    suspend fun isUserBlocked(username: String, blockedUsername: String): BlockedUserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun blockUser(blocked: BlockedUserEntity)

    @Delete
    suspend fun unblockUser(blocked: BlockedUserEntity)
}

@Dao
interface ReportDao {
    @Query("SELECT * FROM reports ORDER BY timestamp DESC")
    fun getAllReportsFlow(): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)

    @Query("DELETE FROM reports WHERE id = :id")
    suspend fun deleteReport(id: Int)
}

// --- App Database Definition ---

@Database(
    entities = [
        UserEntity::class,
        ChatEntity::class,
        MessageEntity::class,
        StatusEntity::class,
        CallEntity::class,
        BlockedUserEntity::class,
        ReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun statusDao(): StatusDao
    abstract fun callDao(): CallDao
    abstract fun blockedUserDao(): BlockedUserDao
    abstract fun reportDao(): ReportDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "m_chat_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
