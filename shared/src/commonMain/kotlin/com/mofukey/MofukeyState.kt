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

@Stable
class MofukeyAuthState(
    private val store: KeyValueStore,
    private val crypto: PlatformCrypto,
) {
    var memory by mutableStateOf(store.readAuthMemory())
        private set

    val isLoggedIn: Boolean get() = memory.session != null

    val currentUsername: String? get() = memory.session

    val currentDisplayName: String?
        get() = currentAccount()?.displayName

    val currentNumericId: Long?
        get() = currentAccount()?.numericId

    init {
        if (memory.accounts.isEmpty()) {
            val demo = AuthAccount(
                username = DemoUsername,
                passwordHash = hash(DemoUsername, DemoPassword),
                accountId = DemoUsername,
                displayName = "秋奈",
                numericId = 437334646L,
            )
            memory = AuthMemory(accounts = listOf(demo))
            store.writeAuthMemory(memory)
        } else {
            var changed = false
            val usedNumbers = mutableSetOf<Long>()
            val migrated = memory.accounts.map { account ->
                var updated = account.copy(username = normalize(account.username))
                if (updated.username != account.username) changed = true
                val displayName = updated.displayName.trim().ifBlank {
                    if (updated.username == DemoUsername) "秋奈" else updated.username
                }
                if (displayName != updated.displayName) {
                    updated = updated.copy(displayName = displayName)
                    changed = true
                }
                var numericId = updated.numericId
                if (numericId <= 0L || numericId in usedNumbers) {
                    numericId = generateNumericId(updated.username, usedNumbers)
                    updated = updated.copy(numericId = numericId)
                    changed = true
                }
                usedNumbers += numericId
                updated
            }
            if (changed) {
                memory = memory.copy(accounts = migrated)
                store.writeAuthMemory(memory)
            }
        }
    }

    fun login(username: String, password: String): AuthResult {
        val key = normalize(username)
        if (key.isEmpty() || password.isEmpty()) return AuthResult(false, "请输入用户名和密码")
        val account = memory.accounts.firstOrNull { normalize(it.username) == key }
            ?: return AuthResult(false, "用户名不存在，请先注册")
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
    ): AuthResult {
        usernameError(username)?.let { return AuthResult(false, it) }
        val key = username.lowercase()
        if (password.length < 6) return AuthResult(false, "密码至少需要 6 位")
        if (password != confirmPassword) return AuthResult(false, "两次输入的密码不一致")
        if (memory.accounts.any { normalize(it.username) == key }) {
            return AuthResult(false, "这个用户名已经被注册")
        }
        val nickname = displayName.trim()
        if (nickname.length > 50) return AuthResult(false, "显示名称最多 50 个字符")

        val account = AuthAccount(
            username = key,
            passwordHash = hash(key, password),
            accountId = key,
            displayName = nickname.ifBlank { key },
            numericId = generateNumericId(key, memory.accounts.mapTo(mutableSetOf()) { it.numericId }),
        )
        memory = AuthMemory(accounts = memory.accounts + account, session = key)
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

    fun updateDisplayName(displayName: String): AuthResult {
        val account = currentAccount() ?: return AuthResult(false, "请先登录")
        val nickname = displayName.trim().ifBlank { account.username }
        if (nickname.length > 50) return AuthResult(false, "显示名称最多 50 个字符")
        memory = memory.copy(
            accounts = memory.accounts.map {
                if (it.username == account.username) it.copy(displayName = nickname) else it
            },
        )
        store.writeAuthMemory(memory)
        return AuthResult(true)
    }

    fun logout() {
        memory = memory.copy(session = null)
        store.writeAuthMemory(memory)
    }

    private fun currentAccount(): AuthAccount? =
        memory.accounts.firstOrNull { normalize(it.username) == memory.session }

    private fun hash(username: String, password: String): String =
        crypto.sha256("$username:$password")

    private fun normalize(value: String): String = value.trim().lowercase()

    private fun usernameError(value: String): String? {
        if (value.any { it.isWhitespace() }) return "用户名不能包含空格"
        if (value.length !in 5..15) return "用户名需要 5–15 个字符"
        if (!value.all { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' || it == '_' }) {
            return "用户名只能包含英文字母、数字和下划线"
        }
        val key = value.lowercase()
        if (key.contains("admin") || key.contains("mofukey") || key == "x") {
            return "该用户名属于平台保留名称"
        }
        return null
    }

    private fun generateNumericId(username: String, used: Set<Long>): Long {
        var attempt = 0
        while (true) {
            val hex = crypto.sha256("mofukey:numeric:$username:$attempt").take(12)
            val candidate = (hex.toLong(16) % 900_000_000L) + 100_000_000L
            if (candidate !in used) return candidate
            attempt++
        }
    }

    companion object {
        const val DemoUsername = "mofukey"
        const val DemoPassword = "mofukey"
    }
}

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
        Conversations.filterNot { it.user.id in memory.blockedUsers }

    fun commentsFor(postId: String): List<LocalComment> = memory.comments[postId].orEmpty()

    fun addComment(postId: String, authorName: String, text: String) {
        val content = text.trim()
        if (content.isEmpty()) return
        val existing = memory.comments[postId].orEmpty()
        val comment = LocalComment(
            id = "$postId-${existing.size + 1}",
            authorName = authorName,
            text = content,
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

    fun repost(postId: String, comment: String) {
        val already = postId in memory.repostedPosts
        val note = comment.trim()
        memory = memory.copy(
            repostedPosts = memory.repostedPosts + postId,
            repostComments = if (note.isEmpty()) {
                memory.repostComments - postId
            } else {
                memory.repostComments + (postId to note)
            },
            experience = memory.experience + if (already) 0 else 2,
        )
        persist()
    }

    fun cancelRepost(postId: String) {
        memory = memory.copy(
            repostedPosts = memory.repostedPosts - postId,
            repostComments = memory.repostComments - postId,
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

    fun reportUser(userId: String) {
        memory = memory.copy(reportedUsers = memory.reportedUsers + userId)
        persist()
    }

    fun reportPost(postId: String) {
        memory = memory.copy(reportedPosts = memory.reportedPosts + postId)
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
