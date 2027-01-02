package com.mofukey

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

enum class AppStage { Splash, Auth, Main }

data class AuthResult(
    val success: Boolean,
    val message: String = "",
)

private val EmailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

@Stable
class MofukeyAuthState(
    private val store: KeyValueStore,
    private val crypto: PlatformCrypto,
) {
    var memory by mutableStateOf(store.readAuthMemory())
        private set

    val isLoggedIn: Boolean get() = memory.session != null

    val currentUsername: String? get() = memory.session

    val currentHandle: String?
        get() = currentAccount()?.handle?.takeIf { it.isNotBlank() }
            ?: memory.session

    val currentDisplayName: String?
        get() = currentAccount()?.displayName

    val currentNumericId: Long?
        get() = currentAccount()?.numericId

    val currentEmail: String?
        get() = currentAccount()?.email?.takeIf { it.isNotBlank() }

    val isCurrentAdmin: Boolean
        get() = currentAccount()?.isAdmin == true

    val accounts: List<AuthAccount>
        get() = memory.accounts

    init {
        if (memory.accounts.isEmpty()) {
            val demo = AuthAccount(
                username = DemoUsername,
                passwordHash = hash(DemoUsername, DemoPassword),
                accountId = DemoUsername,
                displayName = "秋奈",
                numericId = 1L,
                handle = DemoUsername,
                isAdmin = true,
            )
            memory = AuthMemory(accounts = listOf(demo), uidSchema = 2)
            store.writeAuthMemory(memory)
        } else if (memory.uidSchema < 2) {
            val sessionName = memory.session?.let(::normalize)
            val primary = memory.accounts.firstOrNull { normalize(it.username) == sessionName }
                ?: memory.accounts.firstOrNull {
                    handleError(normalize(it.username), allowReserved = true) != null
                }
                ?: memory.accounts.firstOrNull()
            val ordered = if (primary != null) {
                listOf(primary) + memory.accounts.filter { it !== primary }
            } else {
                memory.accounts
            }
            val usedHandles = mutableSetOf<String>()
            val allUsernames = memory.accounts.map { normalize(it.username) }.toSet()
            val migrated = ordered.mapIndexed { index, account ->
                val uid = (index + 1).toLong()
                val admin = index == 0
                val normalizedUsername = normalize(account.username)
                val displayName = account.displayName.trim()
                    .ifBlank { if (normalizedUsername == DemoUsername) "秋奈" else normalizedUsername }
                    .take(50)
                val desiredHandle = account.handle.trim().ifBlank { account.username.trim() }
                val handle = availableHandle(
                    candidate = desiredHandle,
                    uid = uid,
                    used = usedHandles,
                    allowReserved = admin,
                    reservedByOthers = allUsernames - normalize(account.username),
                )
                usedHandles += handle.lowercase()
                account.copy(
                    username = normalizedUsername,
                    displayName = displayName,
                    numericId = uid,
                    handle = handle,
                    isAdmin = admin,
                )
            }
            memory = memory.copy(
                accounts = migrated,
                session = primary?.let { normalize(it.username) } ?: memory.session,
                uidSchema = 2,
            )
            store.writeAuthMemory(memory)
        } else if (memory.accounts.none { it.isAdmin }) {
            memory.accounts.firstOrNull()?.let { first ->
                memory = memory.copy(
                    accounts = memory.accounts.map {
                        if (it.username == first.username) it.copy(isAdmin = true) else it
                    },
                )
                store.writeAuthMemory(memory)
            }
        }
    }

    fun login(username: String, password: String): AuthResult {
        val key = normalize(username)
        if (key.isEmpty() || password.isEmpty()) return AuthResult(false, "请输入用户名或邮箱和密码")
        val account = memory.accounts.firstOrNull {
            normalize(it.username) == key ||
                normalize(it.handle) == key ||
                (it.email.isNotBlank() && normalize(it.email) == key)
        }
            ?: return AuthResult(false, "用户名或邮箱不存在，请先注册")
        if (account.disabled) return AuthResult(false, "账号已被停用，请联系管理员")
        if (account.passwordHash != hash(account.username, password)) {
            return AuthResult(false, "用户名或密码不正确")
        }
        memory = memory.copy(session = account.username)
        store.writeAuthMemory(memory)
        return AuthResult(true)
    }

    fun register(
        displayName: String,
        username: String,
        password: String,
        confirmPassword: String,
        email: String = "",
    ): AuthResult {
        handleError(username, allowReserved = false)?.let { return AuthResult(false, it) }
        val key = username.lowercase()
        if (password.length < 6) return AuthResult(false, "密码至少需要 6 位")
        if (password != confirmPassword) return AuthResult(false, "两次输入的密码不一致")
        val emailKey = normalize(email)
        if (emailKey.isNotBlank() && !EmailPattern.matches(emailKey)) {
            return AuthResult(false, "邮箱格式不正确")
        }
        if (emailKey.isNotBlank() && memory.accounts.any { normalize(it.email) == emailKey }) {
            return AuthResult(false, "这个邮箱已经被使用")
        }
        if (memory.accounts.any {
                normalize(it.username) == key || normalize(it.handle) == key
            }
        ) {
            return AuthResult(false, "这个用户名已经被注册")
        }
        val nickname = displayName.trim()
        if (nickname.length > 50) return AuthResult(false, "显示名称最多 50 个字符")

        val account = AuthAccount(
            username = key,
            passwordHash = hash(key, password),
            accountId = key,
            displayName = nickname.ifBlank { key },
            email = emailKey,
            numericId = (memory.accounts.maxOfOrNull { it.numericId } ?: 0L) + 1L,
            handle = username,
        )
        memory = memory.copy(accounts = memory.accounts + account, session = key)
        store.writeAuthMemory(memory)
        return AuthResult(true)
    }

    fun changePassword(currentPassword: String, newPassword: String): AuthResult {
        val key = memory.session ?: return AuthResult(false, "请先登录")
        val account = memory.accounts.firstOrNull { it.username == key }
            ?: return AuthResult(false, "当前账号不存在")
        if (account.passwordHash != hash(key, currentPassword)) return AuthResult(false, "当前密码不正确")
        if (newPassword.length < 6) return AuthResult(false, "新密码至少需要 6 位")
        memory = memory.copy(
            accounts = memory.accounts.map {
                if (it.username == key) it.copy(passwordHash = hash(key, newPassword)) else it
            },
        )
        store.writeAuthMemory(memory)
        return AuthResult(true, "密码已更新")
    }

    fun updateEmail(email: String): AuthResult {
        val account = currentAccount() ?: return AuthResult(false, "请先登录")
        val key = normalize(email)
        if (key.isNotBlank()) {
            if (!EmailPattern.matches(key)) return AuthResult(false, "邮箱格式不正确")
            if (memory.accounts.any {
                    it.username != account.username && normalize(it.email) == key
                }
            ) {
                return AuthResult(false, "这个邮箱已经被使用")
            }
        }
        memory = memory.copy(
            accounts = memory.accounts.map {
                if (it.username == account.username) it.copy(email = key) else it
            },
        )
        store.writeAuthMemory(memory)
        return AuthResult(true, if (key.isBlank()) "已解绑邮箱" else "邮箱已更新")
    }

    fun updateDisplayName(displayName: String): AuthResult {
        val account = currentAccount() ?: return AuthResult(false, "请先登录")
        val nickname = displayName.trim().ifBlank { account.handle.ifBlank { account.username } }
        if (nickname.length > 50) return AuthResult(false, "显示名称最多 50 个字符")
        memory = memory.copy(
            accounts = memory.accounts.map {
                if (it.username == account.username) it.copy(displayName = nickname) else it
            },
        )
        store.writeAuthMemory(memory)
        return AuthResult(true)
    }

    fun changeHandle(newHandle: String): AuthResult {
        val account = currentAccount() ?: return AuthResult(false, "请先登录")
        handleError(newHandle, allowReserved = account.isAdmin)?.let {
            return AuthResult(false, it)
        }
        val displayHandle = newHandle
        val key = displayHandle.lowercase()
        if (displayHandle == account.handle) return AuthResult(true, "用户名没有变化")
        if (memory.accounts.any {
                it.username != account.username &&
                    (normalize(it.handle) == key || normalize(it.username) == key)
            }
        ) {
            return AuthResult(false, "这个用户名已经被使用")
        }
        memory = memory.copy(
            accounts = memory.accounts.map {
                if (it.username == account.username) it.copy(handle = displayHandle) else it
            },
        )
        store.writeAuthMemory(memory)
        return AuthResult(true, "用户名已更新")
    }

    fun setAccountDisabled(username: String, disabled: Boolean): AuthResult {
        val admin = currentAccount()
        if (admin?.isAdmin != true) return AuthResult(false, "需要管理员权限")
        val target = memory.accounts.firstOrNull { it.username == username }
            ?: return AuthResult(false, "账号不存在")
        if (target.username == admin.username && disabled) {
            return AuthResult(false, "不能停用当前登录的管理员账号")
        }
        memory = memory.copy(
            accounts = memory.accounts.map {
                if (it.username == target.username) it.copy(disabled = disabled) else it
            },
        )
        store.writeAuthMemory(memory)
        return AuthResult(true, if (disabled) "账号已停用" else "账号已启用")
    }

    fun setAccountAdmin(username: String, admin: Boolean): AuthResult {
        val current = currentAccount()
        if (current?.isAdmin != true) return AuthResult(false, "需要管理员权限")
        val target = memory.accounts.firstOrNull { it.username == username }
            ?: return AuthResult(false, "账号不存在")
        if (target.username == current.username && !admin) {
            return AuthResult(false, "不能取消当前登录管理员的权限")
        }
        memory = memory.copy(
            accounts = memory.accounts.map {
                if (it.username == target.username) it.copy(isAdmin = admin) else it
            },
        )
        store.writeAuthMemory(memory)
        return AuthResult(true, if (admin) "已设为管理员" else "已取消管理员")
    }

    fun logout() {
        memory = memory.copy(session = null)
        store.writeAuthMemory(memory)
    }

    private fun currentAccount(): AuthAccount? =
        memory.accounts.firstOrNull { it.username == memory.session }

    private fun hash(username: String, password: String): String =
        crypto.sha256("$username:$password")

    private fun normalize(value: String): String = value.trim().lowercase()

    private fun handleError(value: String, allowReserved: Boolean): String? {
        if (value.any { it.isWhitespace() }) return "用户名不能包含空格"
        if (value.length !in 5..15) return "用户名需要 5–15 个字符"
        if (!value.all { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' || it == '_' }) {
            return "用户名只能包含英文字母、数字和下划线"
        }
        val key = value.lowercase()
        if (!allowReserved && (key.contains("admin") || key.contains("mofukey") || key == "x")) {
            return "该用户名属于平台保留名称"
        }
        return null
    }

    private fun availableHandle(
        candidate: String,
        uid: Long,
        used: MutableSet<String>,
        allowReserved: Boolean,
        reservedByOthers: Set<String> = emptySet(),
    ): String {
        val display = candidate.trim()
        val normalized = display.lowercase()
        if (display.isNotEmpty() &&
            normalized !in used &&
            normalized !in reservedByOthers &&
            handleError(display, allowReserved) == null
        ) {
            return display
        }
        val base = "user_${uid.toString().padStart(5, '0')}"
        if (base !in used && base !in reservedByOthers) return base
        var suffix = 2
        while (true) {
            val candidateName = "${base}_$suffix"
            if (candidateName !in used && candidateName !in reservedByOthers) return candidateName
            suffix++
        }
    }

    companion object {
        const val DemoUsername = "mofukey"
        const val DemoPassword = "mofukey"
    }
}

internal fun formatNumericUid(value: Long): String =
    value.toString().padStart(5, '0')

@Stable
class MofukeySocialState(private val store: KeyValueStore) {
    var memory by mutableStateOf(store.readSocialMemory())
        private set

    val joinedBoards: Set<String> get() = memory.joinedBoards
    val followedUsers: Set<String> get() = memory.followedUsers
    val subscribedUsers: Set<String> get() = memory.subscribedUsers

    fun toggleJoined(boardId: String): Boolean {
        val joined = boardId !in memory.joinedBoards
        memory = memory.copy(
            joinedBoards = if (joined) memory.joinedBoards + boardId else memory.joinedBoards - boardId,
            experience = memory.experience + if (joined) 2 else 0,
        )
        persist()
        return joined
    }

    fun toggleFollow(userId: String): Boolean {
        val followed = userId !in memory.followedUsers
        memory = memory.copy(
            followedUsers = if (followed) memory.followedUsers + userId else memory.followedUsers - userId,
            subscribedUsers = if (followed) memory.subscribedUsers else memory.subscribedUsers - userId,
            experience = memory.experience + if (followed) 5 else 0,
        )
        persist()
        return followed
    }

    fun toggleSubscribe(user: SocialUser): Boolean {
        val subscribed = user.id !in memory.subscribedUsers
        val notice = if (subscribed) {
            DynamicNotice(
                id = "notice-sub-${user.id}-${memory.notices.size + 1}",
                authorId = user.id,
                title = "已追更 ${user.name}",
                summary = "${user.name} 的新更新会出现在这里。",
                timeLabel = "刚刚",
            )
        } else {
            null
        }
        memory = memory.copy(
            followedUsers = if (subscribed) memory.followedUsers + user.id else memory.followedUsers,
            subscribedUsers = if (subscribed) memory.subscribedUsers + user.id else memory.subscribedUsers - user.id,
            notices = listOfNotNull(notice) + memory.notices,
            experience = memory.experience + if (subscribed) 5 else 0,
        )
        persist()
        return subscribed
    }

    fun publishPost(
        boardId: String,
        text: String,
        imageKey: String? = null,
    ): LocalPost {
        val sequence = memory.postSequence + 1
        val post = LocalPost(
            id = "local-$sequence",
            boardId = boardId,
            text = text.trim(),
            imageKey = imageKey,
            likes = 0,
            comments = 0,
            shares = 0,
        )
        memory = memory.copy(
            postSequence = sequence,
            localPosts = listOf(post) + memory.localPosts,
            experience = memory.experience + 20,
            draftText = "",
            draftBoardId = null,
        )
        persist()
        return post
    }

    fun saveDraft(boardId: String, text: String) {
        memory = memory.copy(
            draftText = text,
            draftBoardId = boardId,
        )
        persist()
    }

    fun clearDraft() {
        if (memory.draftText.isEmpty() && memory.draftBoardId == null) return
        memory = memory.copy(draftText = "", draftBoardId = null)
        persist()
    }

    fun allPosts(
        profile: MofukeyProfile,
        avatarPath: String?,
        experience: Int = memory.experience,
    ): List<FeedPost> =
        (memory.localPosts.map { it.toFeedPost(profile, avatarPath, experience) } + SampleFeed)
            .filterNot { post ->
                post.user.id in memory.hiddenUsers ||
                    post.user.id in memory.blockedUsers ||
                    post.id in memory.uninterestedPosts
            }

    fun postsForBoard(
        boardId: String,
        profile: MofukeyProfile,
        avatarPath: String?,
        experience: Int = memory.experience,
    ): List<FeedPost> = allPosts(profile, avatarPath, experience).filter { it.boardId == boardId }

    fun notices(): List<DynamicNotice> =
        memory.notices.filter { !it.system && it.authorId in memory.subscribedUsers }

    fun officialNotices(): List<DynamicNotice> =
        memory.notices.filter { it.system }

    fun visibleConversations(): List<ConversationInfo> =
        Conversations
            .filterNot { it.user.id in memory.blockedUsers }
            .map { conversation ->
                conversation.copy(
                    unread = memory.chatUnreadOverrides[conversation.user.id] ?: conversation.unread,
                    pinned = conversation.user.id in memory.pinnedChats,
                    muted = conversation.user.id in memory.mutedChats,
                )
            }
            .sortedWith(compareByDescending<ConversationInfo> { it.pinned }.thenByDescending { it.unread })

    fun setConversationRead(userId: String, read: Boolean) {
        memory = memory.copy(
            chatUnreadOverrides = memory.chatUnreadOverrides + (userId to if (read) 0 else 1),
        )
        persist()
    }

    fun toggleConversationPinned(userId: String): Boolean {
        val pinned = userId !in memory.pinnedChats
        memory = memory.copy(
            pinnedChats = if (pinned) memory.pinnedChats + userId else memory.pinnedChats - userId,
        )
        persist()
        return pinned
    }

    fun toggleConversationMuted(userId: String): Boolean {
        val muted = userId !in memory.mutedChats
        memory = memory.copy(
            mutedChats = if (muted) memory.mutedChats + userId else memory.mutedChats - userId,
        )
        persist()
        return muted
    }

    fun markAllConversationsRead() {
        val overrides = memory.chatUnreadOverrides.toMutableMap()
        visibleConversations().forEach { overrides[it.user.id] = 0 }
        memory = memory.copy(chatUnreadOverrides = overrides)
        persist()
    }

    fun commentsFor(postId: String): List<LocalComment> = memory.comments[postId].orEmpty()

    fun addComment(
        postId: String,
        authorName: String,
        text: String,
        attachments: List<ChatAttachment> = emptyList(),
    ) {
        val content = text.trim()
        if (content.isEmpty() && attachments.isEmpty()) return
        val existing = memory.comments[postId].orEmpty()
        val comment = LocalComment(
            id = "$postId-${existing.size + 1}",
            authorName = authorName,
            text = content,
            attachments = attachments,
        )
        memory = memory.copy(
            comments = memory.comments + (postId to existing + comment),
            experience = memory.experience + 5,
        )
        persist()
    }

    fun toggleLike(postId: String): Boolean {
        val liked = postId !in memory.likedPosts
        memory = memory.copy(
            likedPosts = if (liked) memory.likedPosts + postId else memory.likedPosts - postId,
        )
        persist()
        return liked
    }

    fun toggleFavorite(postId: String): Boolean {
        val favorited = postId !in memory.favoritedPosts
        memory = memory.copy(
            favoritedPosts = if (favorited) memory.favoritedPosts + postId else memory.favoritedPosts - postId,
        )
        persist()
        return favorited
    }

    fun toggleRepost(postId: String): Boolean {
        val reposted = postId !in memory.repostedPosts
        memory = memory.copy(
            repostedPosts = if (reposted) memory.repostedPosts + postId else memory.repostedPosts - postId,
            experience = memory.experience + if (reposted) 2 else 0,
        )
        persist()
        return reposted
    }

    fun repostComment(postId: String): String = memory.repostComments[postId].orEmpty()

    fun repostAttachments(postId: String): List<ChatAttachment> =
        memory.repostAttachments[postId].orEmpty()

    fun repost(
        postId: String,
        comment: String,
        attachments: List<ChatAttachment> = emptyList(),
    ) {
        val already = postId in memory.repostedPosts
        val note = comment.trim()
        memory = memory.copy(
            repostedPosts = memory.repostedPosts + postId,
            repostComments = if (note.isEmpty()) {
                memory.repostComments - postId
            } else {
                memory.repostComments + (postId to note)
            },
            repostAttachments = if (attachments.isEmpty()) {
                memory.repostAttachments - postId
            } else {
                memory.repostAttachments + (postId to attachments)
            },
            experience = memory.experience + if (already) 0 else 2,
        )
        persist()
    }

    fun cancelRepost(postId: String) {
        memory = memory.copy(
            repostedPosts = memory.repostedPosts - postId,
            repostComments = memory.repostComments - postId,
            repostAttachments = memory.repostAttachments - postId,
        )
        persist()
    }

    fun markUninterested(postId: String) {
        memory = memory.copy(uninterestedPosts = memory.uninterestedPosts + postId)
        persist()
    }

    fun toggleHidden(userId: String): Boolean {
        val hidden = userId !in memory.hiddenUsers
        memory = memory.copy(
            hiddenUsers = if (hidden) memory.hiddenUsers + userId else memory.hiddenUsers - userId,
        )
        persist()
        return hidden
    }

    fun toggleBlocked(userId: String): Boolean {
        val blocked = userId !in memory.blockedUsers
        memory = memory.copy(
            blockedUsers = if (blocked) memory.blockedUsers + userId else memory.blockedUsers - userId,
            followedUsers = if (blocked) memory.followedUsers - userId else memory.followedUsers,
            subscribedUsers = if (blocked) memory.subscribedUsers - userId else memory.subscribedUsers,
        )
        persist()
        return blocked
    }

    fun clearContentPreferences() {
        memory = memory.copy(
            hiddenUsers = emptySet(),
            blockedUsers = emptySet(),
            uninterestedPosts = emptySet(),
        )
        persist()
    }

    fun remarkFor(userId: String): String = memory.userRemarks[userId].orEmpty()

    fun setRemark(userId: String, remark: String) {
        val text = remark.trim().take(30)
        memory = memory.copy(
            userRemarks = if (text.isBlank()) {
                memory.userRemarks - userId
            } else {
                memory.userRemarks + (userId to text)
            },
        )
        persist()
    }

    fun reportUser(userId: String, reason: String = "") {
        val text = reason.trim().take(300)
        memory = memory.copy(
            reportedUsers = memory.reportedUsers + userId,
            userReportReasons = if (text.isBlank()) {
                memory.userReportReasons
            } else {
                memory.userReportReasons + (userId to text)
            },
        )
        persist()
    }

    fun reportPost(postId: String, reason: String = "") {
        val text = reason.trim().take(300)
        memory = memory.copy(
            reportedPosts = memory.reportedPosts + postId,
            postReportReasons = if (text.isBlank()) {
                memory.postReportReasons
            } else {
                memory.postReportReasons + (postId to text)
            },
        )
        persist()
    }

    fun chatMessages(userId: String): List<ChatMessage> =
        memory.chatMessages[userId] ?: DefaultChatMessages[userId].orEmpty()

    fun sendChatMessage(
        userId: String,
        text: String,
        attachments: List<ChatAttachment> = emptyList(),
        replyToSender: String? = null,
        replyToText: String? = null,
    ) {
        val content = text.trim()
        if (content.isEmpty() && attachments.isEmpty()) return
        val existing = chatMessages(userId)
        val sequence = memory.chatSequence + 1
        val message = ChatMessage(
            id = "chat-local-$sequence",
            text = content,
            outgoing = true,
            attachments = attachments,
            replyToSender = replyToSender,
            replyToText = replyToText,
        )
        memory = memory.copy(
            chatMessages = memory.chatMessages + (userId to existing + message),
            chatSequence = sequence,
            experience = memory.experience + 1,
        )
        persist()
    }

    fun setMessageReaction(userId: String, messageId: String, reactionIndex: Int) {
        val current = chatMessages(userId).toMutableList()
        val index = current.indexOfFirst { it.id == messageId }
        if (index < 0) return
        val message = current[index]
        val next = if (message.reactionIndex == reactionIndex) -1 else reactionIndex
        current[index] = message.copy(reactionIndex = next)
        memory = memory.copy(chatMessages = memory.chatMessages + (userId to current))
        persist()
    }

    private fun persist() {
        store.putString(SocialMemoryKey, MofukeyJson.encodeToString(memory))
    }

    private companion object {
        const val SocialMemoryKey = "social_memory"
    }
}

@Stable
class MofukeyAppState(
    store: KeyValueStore,
    crypto: PlatformCrypto,
) {
    val settings = MofukeySettingsState(store)
    val profile = MofukeyProfileState(store)
    val auth = MofukeyAuthState(store, crypto)
    val social = MofukeySocialState(store)
    val update = MofukeyUpdateState(store)

    var stage by mutableStateOf(AppStage.Splash)
        private set

    fun finishSplash() {
        stage = if (auth.isLoggedIn) AppStage.Main else AppStage.Auth
    }

    fun onAuthenticated() {
        stage = AppStage.Main
    }

    fun logout() {
        auth.logout()
        stage = AppStage.Auth
    }
}

private fun KeyValueStore.readAuthMemory(): AuthMemory {
    val raw = getString("auth_memory") ?: return AuthMemory()
    return runCatching { MofukeyJson.decodeFromString<AuthMemory>(raw) }.getOrDefault(AuthMemory())
}

private fun KeyValueStore.writeAuthMemory(value: AuthMemory) {
    putString("auth_memory", MofukeyJson.encodeToString(value))
}

private fun KeyValueStore.readSocialMemory(): SocialMemory {
    val raw = getString("social_memory")
    if (raw != null) {
        return runCatching { MofukeyJson.decodeFromString<SocialMemory>(raw) }
            .getOrDefault(SocialMemory(notices = DefaultDynamicNotices))
    }
    val initial = SocialMemory(notices = DefaultDynamicNotices)
    putString("social_memory", MofukeyJson.encodeToString(initial))
    return initial
}
