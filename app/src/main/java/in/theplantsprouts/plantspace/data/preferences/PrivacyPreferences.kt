package `in`.theplantsprouts.plantspace.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Message permission levels
 */
enum class MessagePermission {
    EVERYONE,
    FOLLOWERS_ONLY,
    NO_ONE;
    
    companion object {
        fun fromString(value: String): MessagePermission {
            return try {
                valueOf(value)
            } catch (e: IllegalArgumentException) {
                EVERYONE
            }
        }
    }
}

/**
 * Comment permission levels
 */
enum class CommentPermission {
    EVERYONE,
    FOLLOWERS_ONLY,
    OFF;
    
    companion object {
        fun fromString(value: String): CommentPermission {
            return try {
                valueOf(value)
            } catch (e: IllegalArgumentException) {
                EVERYONE
            }
        }
    }
}

/**
 * Privacy settings data class
 */
data class PrivacySettings(
    val isPrivateAccount: Boolean = false,
    val showActivityStatus: Boolean = true,
    val messagePermission: MessagePermission = MessagePermission.EVERYONE,
    val commentPermission: CommentPermission = CommentPermission.EVERYONE,
    val allowMentions: Boolean = true,
    val showReadReceipts: Boolean = true,
    val hideOffensiveComments: Boolean = false,
    val allowScreenshots: Boolean = true,
    val showFollowersList: Boolean = true,
    val showFollowingList: Boolean = true,
    val showPostsToPublic: Boolean = true
) {
    val messagePermissionLabel: String
        get() = when (messagePermission) {
            MessagePermission.EVERYONE -> "Everyone"
            MessagePermission.FOLLOWERS_ONLY -> "People You Follow"
            MessagePermission.NO_ONE -> "No One"
        }
    
    val commentPermissionLabel: String
        get() = when (commentPermission) {
            CommentPermission.EVERYONE -> "Everyone"
            CommentPermission.FOLLOWERS_ONLY -> "Followers Only"
            CommentPermission.OFF -> "Off"
        }
}

/**
 * DataStore for privacy preferences
 */
private val Context.privacyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "privacy_preferences"
)

class PrivacyPreferences(private val context: Context) {
    
    companion object {
        private val PRIVATE_ACCOUNT_KEY = booleanPreferencesKey("private_account")
        private val ACTIVITY_STATUS_KEY = booleanPreferencesKey("activity_status")
        private val MESSAGE_PERMISSION_KEY = stringPreferencesKey("message_permission")
        private val COMMENT_PERMISSION_KEY = stringPreferencesKey("comment_permission")
        private val ALLOW_MENTIONS_KEY = booleanPreferencesKey("allow_mentions")
        private val READ_RECEIPTS_KEY = booleanPreferencesKey("read_receipts")
        private val HIDE_OFFENSIVE_COMMENTS_KEY = booleanPreferencesKey("hide_offensive_comments")
        private val ALLOW_SCREENSHOTS_KEY = booleanPreferencesKey("allow_screenshots")
        private val SHOW_FOLLOWERS_KEY = booleanPreferencesKey("show_followers")
        private val SHOW_FOLLOWING_KEY = booleanPreferencesKey("show_following")
        private val SHOW_POSTS_PUBLIC_KEY = booleanPreferencesKey("show_posts_public")
    }
    
    /**
     * Get privacy settings as Flow
     */
    val settings: Flow<PrivacySettings> = context.privacyDataStore.data
        .map { preferences ->
            PrivacySettings(
                isPrivateAccount = preferences[PRIVATE_ACCOUNT_KEY] ?: false,
                showActivityStatus = preferences[ACTIVITY_STATUS_KEY] ?: true,
                messagePermission = MessagePermission.fromString(
                    preferences[MESSAGE_PERMISSION_KEY] ?: MessagePermission.EVERYONE.name
                ),
                commentPermission = CommentPermission.fromString(
                    preferences[COMMENT_PERMISSION_KEY] ?: CommentPermission.EVERYONE.name
                ),
                allowMentions = preferences[ALLOW_MENTIONS_KEY] ?: true,
                showReadReceipts = preferences[READ_RECEIPTS_KEY] ?: true,
                hideOffensiveComments = preferences[HIDE_OFFENSIVE_COMMENTS_KEY] ?: false,
                allowScreenshots = preferences[ALLOW_SCREENSHOTS_KEY] ?: true,
                showFollowersList = preferences[SHOW_FOLLOWERS_KEY] ?: true,
                showFollowingList = preferences[SHOW_FOLLOWING_KEY] ?: true,
                showPostsToPublic = preferences[SHOW_POSTS_PUBLIC_KEY] ?: true
            )
        }
    
    /**
     * Toggle private account
     */
    suspend fun setPrivateAccount(isPrivate: Boolean) {
        context.privacyDataStore.edit { preferences ->
            preferences[PRIVATE_ACCOUNT_KEY] = isPrivate
        }
    }
    
    /**
     * Toggle activity status
     */
    suspend fun setActivityStatus(show: Boolean) {
        context.privacyDataStore.edit { preferences ->
            preferences[ACTIVITY_STATUS_KEY] = show
        }
    }
    
    /**
     * Set message permission
     */
    suspend fun setMessagePermission(permission: MessagePermission) {
        context.privacyDataStore.edit { preferences ->
            preferences[MESSAGE_PERMISSION_KEY] = permission.name
        }
    }
    
    /**
     * Set comment permission
     */
    suspend fun setCommentPermission(permission: CommentPermission) {
        context.privacyDataStore.edit { preferences ->
            preferences[COMMENT_PERMISSION_KEY] = permission.name
        }
    }
    
    /**
     * Toggle mentions
     */
    suspend fun setAllowMentions(allow: Boolean) {
        context.privacyDataStore.edit { preferences ->
            preferences[ALLOW_MENTIONS_KEY] = allow
        }
    }
    
    /**
     * Toggle read receipts
     */
    suspend fun setReadReceipts(show: Boolean) {
        context.privacyDataStore.edit { preferences ->
            preferences[READ_RECEIPTS_KEY] = show
        }
    }
    
    /**
     * Toggle hide offensive comments
     */
    suspend fun setHideOffensiveComments(hide: Boolean) {
        context.privacyDataStore.edit { preferences ->
            preferences[HIDE_OFFENSIVE_COMMENTS_KEY] = hide
        }
    }
    
    /**
     * Toggle screenshots
     */
    suspend fun setAllowScreenshots(allow: Boolean) {
        context.privacyDataStore.edit { preferences ->
            preferences[ALLOW_SCREENSHOTS_KEY] = allow
        }
    }
    
    /**
     * Set followers list visibility
     */
    suspend fun setShowFollowersList(show: Boolean) {
        context.privacyDataStore.edit { preferences ->
            preferences[SHOW_FOLLOWERS_KEY] = show
        }
    }
    
    /**
     * Set following list visibility
     */
    suspend fun setShowFollowingList(show: Boolean) {
        context.privacyDataStore.edit { preferences ->
            preferences[SHOW_FOLLOWING_KEY] = show
        }
    }
    
    /**
     * Set posts public visibility
     */
    suspend fun setShowPostsToPublic(show: Boolean) {
        context.privacyDataStore.edit { preferences ->
            preferences[SHOW_POSTS_PUBLIC_KEY] = show
        }
    }
    
    /**
     * Reset to defaults
     */
    suspend fun resetToDefaults() {
        context.privacyDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
