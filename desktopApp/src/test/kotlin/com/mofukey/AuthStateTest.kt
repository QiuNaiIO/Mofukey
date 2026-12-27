package com.mofukey

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class MemoryKeyValueStore : KeyValueStore {
    private val values = mutableMapOf<String, Any>()

    override fun getString(key: String, default: String?): String? =
        values[key] as? String ?: default

    override fun getInt(key: String, default: Int): Int =
        values[key] as? Int ?: default

    override fun getFloat(key: String, default: Float): Float =
        values[key] as? Float ?: default

    override fun getBoolean(key: String, default: Boolean): Boolean =
        values[key] as? Boolean ?: default

    override fun getStringSet(key: String, default: Set<String>): Set<String> =
        (values[key] as? Set<String>) ?: default

    override fun putString(key: String, value: String) {
        values[key] = value
    }

    override fun putInt(key: String, value: Int) {
        values[key] = value
    }

    override fun putFloat(key: String, value: Float) {
        values[key] = value
    }

    override fun putBoolean(key: String, value: Boolean) {
        values[key] = value
    }

    override fun putStringSet(key: String, value: Set<String>) {
        values[key] = value
    }

    override fun remove(vararg keys: String) {
        keys.forEach(values::remove)
    }
}

private class TestCrypto : PlatformCrypto {
    override fun sha256(value: String): String = value
}

class AuthStateTest {
    @Test
    fun handleKeepsDisplayCaseAndUniquenessIsCaseInsensitive() {
        val auth = MofukeyAuthState(MemoryKeyValueStore(), TestCrypto())

        val registered = auth.register(
            displayName = "Alice",
            username = "Alice_1",
            password = "secret1",
            confirmPassword = "secret1",
            email = "Alice@Example.com",
        )
        assertTrue(registered.success)
        assertEquals("Alice_1", auth.currentHandle)
        assertEquals("alice@example.com", auth.currentEmail)

        auth.logout()
        assertTrue(auth.login("ALICE@EXAMPLE.COM", "secret1").success)
        assertEquals("Alice_1", auth.currentHandle)

        assertTrue(auth.changeHandle("ALICE_1").success)
        assertEquals("ALICE_1", auth.currentHandle)

        auth.logout()
        assertFalse(
            auth.register(
                displayName = "Duplicate",
                username = "alice_1",
                password = "secret9",
                confirmPassword = "secret9",
            ).success,
        )
    }
}
