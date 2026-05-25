package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class SocialFlowRepository(private val database: SocialFlowDatabase) {
    private val dao = database.dao

    // Users & Workspace
    val userFlow: Flow<UserEntity?> = dao.getUserFlow()
    val workspacesFlow: Flow<List<WorkspaceEntity>> = dao.getWorkspacesFlow()

    suspend fun getUser() = dao.getUser()
    suspend fun saveUser(user: UserEntity) = dao.insertUser(user)
    suspend fun saveWorkspace(workspace: WorkspaceEntity) = dao.insertWorkspace(workspace)

    // Social Accounts
    val socialAccountsFlow: Flow<List<SocialAccountEntity>> = dao.getSocialAccountsFlow()
    suspend fun saveSocialAccount(account: SocialAccountEntity) = dao.insertSocialAccount(account)
    suspend fun deleteSocialAccount(account: SocialAccountEntity) = dao.deleteSocialAccount(account)
    suspend fun getSocialAccounts() = dao.getSocialAccounts()

    // Scheduled Posts
    val scheduledPostsFlow: Flow<List<ScheduledPostEntity>> = dao.getScheduledPostsFlow()
    suspend fun saveScheduledPost(post: ScheduledPostEntity) = dao.insertScheduledPost(post)
    suspend fun deleteScheduledPost(post: ScheduledPostEntity) = dao.deleteScheduledPost(post)
    suspend fun getPostById(id: String) = dao.getPostById(id)
    suspend fun getPendingScheduledPosts(now: Long) = dao.getPendingScheduledPosts(now)

    // Logs & Media
    val postLogsFlow: Flow<List<PostLogEntity>> = dao.getPostLogsFlow()
    suspend fun savePostLog(log: PostLogEntity) = dao.insertPostLog(log)

    val mediaFilesFlow: Flow<List<MediaFileEntity>> = dao.getMediaFilesFlow()
    suspend fun findMediaFileByHash(hash: String) = dao.findMediaFileByHash(hash)
    suspend fun saveMediaFile(media: MediaFileEntity) = dao.insertMediaFile(media)
    suspend fun deleteMediaFile(media: MediaFileEntity) = dao.deleteMediaFile(media)

    // Analytics & Alerts
    val analyticsFlow: Flow<List<AnalyticsEntity>> = dao.getAnalyticsFlow()
    suspend fun saveAnalytics(analytics: List<AnalyticsEntity>) = dao.insertAnalytics(analytics)

    val notificationsFlow: Flow<List<NotificationEntity>> = dao.getNotificationsFlow()
    suspend fun insertNotification(notification: NotificationEntity) = dao.insertNotification(notification)
    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

    // AI history
    val aiGenerationsFlow: Flow<List<AiGenerationEntity>> = dao.getAiGenerationsFlow()
    suspend fun saveAiGeneration(generation: AiGenerationEntity) = dao.insertAiGeneration(generation)

    // Audit logs
    val auditLogsFlow: Flow<List<AuditLogEntity>> = dao.getAuditLogsFlow()
    suspend fun saveAuditLog(log: AuditLogEntity) = dao.insertAuditLog(log)

    // Seed Initial Data
    suspend fun seedInitialDataIfEmpty() {
        val currentUser = dao.getUser()
        if (currentUser == null) {
            // Seed default user
            val defaultUser = UserEntity(
                id = "usr_99",
                name = "Professor Imam",
                email = "professorimamulislam@gmail.com",
                activeWorkspaceId = "ws_01",
                subscriptionTier = "AGENCY",
                geminiApiKey = ""
            )
            dao.insertUser(defaultUser)

            // Seed default workspace
            dao.insertWorkspace(WorkspaceEntity("ws_01", "Professor's Growth Team", "OWNER"))
            dao.insertWorkspace(WorkspaceEntity("ws_02", "Agency Client Brand", "ADMIN"))

            // Seed Linked accounts
            dao.insertSocialAccount(SocialAccountEntity("sa_01", "TELEGRAM", "Growth Tech Channel", "@growth_tech", true))
            dao.insertSocialAccount(SocialAccountEntity("sa_02", "FACEBOOK", "Professor Tech Blog", "facebook.com/proftech", true))
            dao.insertSocialAccount(SocialAccountEntity("sa_03", "INSTAGRAM", "Imam Tech Pix", "@prof_imam_tech", true))
            dao.insertSocialAccount(SocialAccountEntity("sa_04", "TWITTER", "Imam Tech Feed", "x.com/prof_imam", true))
            dao.insertSocialAccount(SocialAccountEntity("sa_05", "LINKEDIN", "Imamul Islam", "linkedin.com/in/imamul", true))

            // Seed Initial posts (Draft, Queued, Published, Failed)
            val now = System.currentTimeMillis()
            dao.insertScheduledPost(
                ScheduledPostEntity(
                    id = "post_01",
                    title = "AI SaaS Launch Trend",
                    content = "The future of automation is completely asynchronous. SaaS clients paired with local neural modules achieve 4x performance. #saas #future",
                    scheduleTime = now - 3600000 * 2, // 2 hours ago
                    status = "PUBLISHED",
                    targetPlatforms = listOf("TELEGRAM", "TWITTER", "LINKEDIN")
                )
            )
            dao.insertScheduledPost(
                ScheduledPostEntity(
                    id = "post_02",
                    title = "Machine Learning Tips",
                    content = "Top 5 paradigms for pruning parameters on constrained devices. Tip 1: Quantization is non-negotiable. #ai #ml",
                    scheduleTime = now + 3600000 * 24, // tomorrow
                    status = "QUEUED",
                    targetPlatforms = listOf("TELEGRAM", "FACEBOOK")
                )
            )
            dao.insertScheduledPost(
                ScheduledPostEntity(
                    id = "post_03",
                    title = "Staggered Launch Draft",
                    content = "Drafting a campaign for our private Telegram Storage CDN. Direct streaming indices are fully encrypted. #storage #security",
                    scheduleTime = now + 3600000 * 48, // 2 days later
                    status = "DRAFT",
                    targetPlatforms = listOf("TELEGRAM", "LINKEDIN")
                )
            )

            // Seed Post logs
            dao.insertPostLog(PostLogEntity("log_01", "post_01", "TELEGRAM", now - 3605000, true, "Successfully posted content via bot API with payload ID msg_881920", "@growth_tech/881920"))
            dao.insertPostLog(PostLogEntity("log_02", "post_01", "TWITTER", now - 3603000, true, "Successfully posted status via v2 sandbox endpoints", "x.com/prof_imam/status/992812"))

            // Seed Media Vault
            dao.insertMediaFile(
                MediaFileEntity(
                    id = "media_img_01",
                    filename = "cloud_architecture.jpg",
                    mimeType = "image/jpeg",
                    fileSize = 1048576,
                    localUri = "content://media/external/images/media/112",
                    storageCdn = "TELEGRAM_CDN",
                    telegramFileId = "AQAD-asgU1mC_U_q2_8829",
                    telegramMessageId = 442,
                    telegramChannelId = "-1002049921102",
                    metadataChecksum = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                    isDeduplicated = false
                )
            )

            // Seed Analytics history
            dao.insertAnalytics(
                listOf(
                    AnalyticsEntity("a_01", "post_01", "TELEGRAM", "2026-05-21", 1250, 480, 0.38f, 120, 15),
                    AnalyticsEntity("a_02", "post_01", "TWITTER", "2026-05-22", 2440, 890, 0.36f, 320, 22),
                    AnalyticsEntity("a_03", "post_01", "LINKEDIN", "2026-05-23", 1990, 310, 0.15f, 145, 12),
                    // General platform totals over time for the trend chart
                    AnalyticsEntity("a_trend_1", "", "TELEGRAM", "2026-05-24", 5100, 1200, 0.23f, 250, 50),
                    AnalyticsEntity("a_trend_2", "", "FACEBOOK", "2026-05-24", 3200, 450, 0.14f, 180, 30),
                    AnalyticsEntity("a_trend_3", "", "INSTAGRAM", "2026-05-24", 8900, 3100, 0.34f, 950, 120),
                    AnalyticsEntity("a_trend_4", "", "TWITTER", "2026-05-24", 12200, 1800, 0.14f, 400, 80),
                    AnalyticsEntity("a_trend_5", "", "LINKEDIN", "2026-05-24", 4500, 950, 0.21f, 220, 40)
                )
            )

            // Seed generic notifications
            dao.insertNotification(
                NotificationEntity(
                    id = "notif_01",
                    title = "System Workspace Synced",
                    desc = "SocialFlow AI connected active workspace 'Growth Team' safely with Redis core.",
                    notificationType = "SYSTEM"
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    id = "notif_02",
                    title = "Meta API Tokens Refreshed",
                    desc = "Renewed token leases for Professor Tech Blog automatically. Status: HEALTHY.",
                    notificationType = "ALERT"
                )
            )

            // Seed audit logs
            dao.insertAuditLog(
                AuditLogEntity(
                    id = "audit_01",
                    actionName = "WORKSPACE_INITIALIZATION",
                    actor = "professorimamulislam@gmail.com",
                    details = "Initialized database tables and successfully provisioned Redis task channels",
                    workspaceId = "ws_01"
                )
            )
        }
    }
}
