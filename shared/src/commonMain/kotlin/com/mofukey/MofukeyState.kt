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

    init {
        if (memory.accounts.isEmpty()) {
            val demo = AuthAccount(DemoUsername, hash(DemoUsername, DemoPassword))
            memory = AuthMemory(accounts = listOf(demo))
            store.writeAuthMemory(memory)
        }
    }

    fun login(username: String, password: String): AuthResult {
        val key = normalize(username)
        if (key.isEmpty() || password.isEmpty()) return AuthResult(false, "请输入账号和密码")
        val account = memory.accounts.firstOrNull { it.username == key }
            ?: return AuthResult(false, "账号不存在，请先注册")
        if (account.passwordHash != hash(key, password)) return AuthResult(false, "账号或密码不正确")
        memory = memory.copy(session = key)
        store.writeAuthMemory(memory)
        return AuthResult(true)
    }

    fun register(username: String, password: String, confirmPassword: String): AuthResult {
        val key = normalize(username)
        if (key.length !in 3..20 || key.any { it.isWhitespace() }) {
            return AuthResult(false, "账号需要 3–20 个字符且不能包含空格")
        }
        if (password.length < 6) return AuthResult(false, "密码至少需要 6 位")
        if (password != confirmPassword) return AuthResult(false, "两次输入的密码不一致")
        if (memory.accounts.any { it.username == key }) return AuthResult(false, "这个账号已经被注册")

        val account = AuthAccount(key, hash(key, password))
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
        val updated = AuthAccount(key, hash(key, newPassword))
        memory = memory.copy(accounts = memory.accounts.map { if (it.username == key) updated else it })
        store.writeAuthMemory(memory)
        return AuthResult(true, "密码已更新")
    }

    fun logout() {
        memory = memory.copy(session = null)
        store.writeAuthMemory(memory)
    }

    private fun hash(username: String, password: String): String =
        crypto.sha256("$username:$password")

    private fun normalize(value: String): String = value.trim().lowercase()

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
        )
        persist()
        return joined
    }

    fun toggleFollow(userId: String): Boolean {
        val followed = userId !in memory.followedUsers
        memory = memory.copy(
            followedUsers = if (followed) memory.followedUsers + userId else memory.followedUsers - userId,
            subscribedUsers = if (followed) memory.subscribedUsers else memory.subscribedUsers - userId,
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
        )
        persist()
        return post
    }

    fun allPosts(profile: MofukeyProfile, avatarPath: String?): List<FeedPost> =
        memory.localPosts.map { it.toFeedPost(profile, avatarPath) } + SampleFeed

    fun postsForBoard(
        boardId: String,
        profile: MofukeyProfile,
        avatarPath: String?,
    ): List<FeedPost> = allPosts(profile, avatarPath).filter { it.boardId == boardId }

    fun notices(): List<DynamicNotice> =
        memory.notices.filter { it.system || it.authorId in memory.subscribedUsers }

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
        memory = memory.copy(comments = memory.comments + (postId to existing + comment))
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
