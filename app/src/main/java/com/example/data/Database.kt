package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

// --- CONVERTERS ---
class RoomTypeConverters {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val listAdapter = moshi.adapter<List<String>>(stringListType)

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.let { listAdapter.toJson(it) }
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.let { listAdapter.fromJson(it) }
    }
}

// --- ROOM ENTITIES ---

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = "usr_default_01",
    val name: String,
    val email: String,
    val activeWorkspaceId: String = "ws_default_01",
    val subscriptionTier: String = "FREE", // "FREE", "PRO", "AGENCY"
    val geminiApiKey: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workspaces")
data class WorkspaceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val role: String = "OWNER", // "OWNER", "ADMIN", "EDITOR", "VIEWER"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_accounts", indices = [Index(value = ["platform", "handle"], unique = true)])
data class SocialAccountEntity(
    @PrimaryKey val id: String,
    val platform: String, // "TELEGRAM", "FACEBOOK", "INSTAGRAM", "TWITTER", "LINKEDIN"
    val accountName: String,
    val handle: String,
    val isActive: Boolean = true,
    val lastHealthCheckTime: Long = System.currentTimeMillis(),
    val healthStatus: String = "HEALTHY", // "HEALTHY", "EXPIRED", "ERROR"
    val tokenExpiry: Long = System.currentTimeMillis() + 30 * 86400 * 1000L
)

@Entity(tableName = "scheduled_posts", indices = [Index(value = ["status", "scheduleTime"])])
data class ScheduledPostEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val mediaUri: String = "", // Reference to local library or Telegram CDN ID
    val scheduleTime: Long,
    val status: String = "QUEUED", // "DRAFT", "QUEUED", "PUBLISHED", "FAILED"
    val targetPlatforms: List<String>, // converted via converters
    val attemptCount: Int = 0,
    val platformError: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "post_logs")
data class PostLogEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val platform: String,
    val triedAt: Long = System.currentTimeMillis(),
    val isSuccess: Boolean,
    val logMessage: String,
    val resultUrl: String = ""
)

@Entity(tableName = "media_files")
data class MediaFileEntity(
    @PrimaryKey val id: String, // uuid or generated id
    val filename: String,
    val mimeType: String,
    val fileSize: Long,
    val localUri: String = "",
    val storageCdn: String = "LOCAL", // "LOCAL", "TELEGRAM_CDN"
    val telegramFileId: String = "",
    val telegramMessageId: Int = 0,
    val telegramChannelId: String = "",
    val metadataChecksum: String = "",
    val isDeduplicated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "analytics")
data class AnalyticsEntity(
    @PrimaryKey val id: String,
    val postId: String = "",
    val platform: String,
    val dateStr: String, // e.g. "2026-05-25"
    val reachCount: Int,
    val clickCount: Int,
    val engagementRate: Float,
    val likesCount: Int,
    val commentsCount: Int
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val desc: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val notificationType: String = "SYSTEM" // "SYSTEM", "BROADCAST", "ALERT"
)

@Entity(tableName = "ai_generations")
data class AiGenerationEntity(
    @PrimaryKey val id: String,
    val prompt: String,
    val generatedCaption: String,
    val hashtags: String,
    val systemPreset: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val actionName: String,
    val actor: String,
    val details: String,
    val workspaceId: String,
    val ipAddress: String = "127.0.0.1",
    val timestamp: Long = System.currentTimeMillis()
)

// --- ROOM DAO ---

@Dao
interface SocialFlowDao {
    // Users
    @Query("SELECT * FROM users LIMIT 1")
    fun getUserFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getUser(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // Workspaces
    @Query("SELECT * FROM workspaces ORDER BY createdAt DESC")
    fun getWorkspacesFlow(): Flow<List<WorkspaceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkspace(workspace: WorkspaceEntity)

    // Social Accounts
    @Query("SELECT * FROM social_accounts")
    fun getSocialAccountsFlow(): Flow<List<SocialAccountEntity>>

    @Query("SELECT * FROM social_accounts")
    suspend fun getSocialAccounts(): List<SocialAccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSocialAccount(account: SocialAccountEntity)

    @Delete
    suspend fun deleteSocialAccount(account: SocialAccountEntity)

    // Scheduled Posts
    @Query("SELECT * FROM scheduled_posts ORDER BY scheduleTime ASC")
    fun getScheduledPostsFlow(): Flow<List<ScheduledPostEntity>>

    @Query("SELECT * FROM scheduled_posts WHERE id = :id")
    suspend fun getPostById(id: String): ScheduledPostEntity?

    @Query("SELECT * FROM scheduled_posts WHERE status = 'QUEUED' AND scheduleTime <= :now")
    suspend fun getPendingScheduledPosts(now: Long): List<ScheduledPostEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduledPost(post: ScheduledPostEntity)

    @Delete
    suspend fun deleteScheduledPost(post: ScheduledPostEntity)

    // Post Logs
    @Query("SELECT * FROM post_logs ORDER BY triedAt DESC LIMIT 100")
    fun getPostLogsFlow(): Flow<List<PostLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostLog(log: PostLogEntity)

    // Media Files
    @Query("SELECT * FROM media_files ORDER BY createdAt DESC")
    fun getMediaFilesFlow(): Flow<List<MediaFileEntity>>

    @Query("SELECT * FROM media_files WHERE metadataChecksum = :hash LIMIT 1")
    suspend fun findMediaFileByHash(hash: String): MediaFileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMediaFile(media: MediaFileEntity)

    @Delete
    suspend fun deleteMediaFile(media: MediaFileEntity)

    // Analytics
    @Query("SELECT * FROM analytics ORDER BY dateStr DESC")
    fun getAnalyticsFlow(): Flow<List<AnalyticsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalytics(analytics: List<AnalyticsEntity>)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC LIMIT 50")
    fun getNotificationsFlow(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    // AI Generations
    @Query("SELECT * FROM ai_generations ORDER BY timestamp DESC")
    fun getAiGenerationsFlow(): Flow<List<AiGenerationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiGeneration(generation: AiGenerationEntity)

    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 100")
    fun getAuditLogsFlow(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)
}

// --- DATABASE SERVICE ---

@Database(
    entities = [
        UserEntity::class,
        WorkspaceEntity::class,
        SocialAccountEntity::class,
        ScheduledPostEntity::class,
        PostLogEntity::class,
        MediaFileEntity::class,
        AnalyticsEntity::class,
        NotificationEntity::class,
        AiGenerationEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomTypeConverters::class)
abstract class SocialFlowDatabase : RoomDatabase() {
    abstract val dao: SocialFlowDao
}
