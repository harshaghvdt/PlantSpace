package `in`.theplantsprouts.plantspace.data.model

/**
 * User model representing a PlantSpace user
 */
data class User(
    val id: String = "",
    val username: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "", // Optional phone number
    val bio: String = "",
    val profileImageUrl: String = "",
    val coverImageUrl: String = "",
    val location: String = "",
    val city: String = "",
    val state: String = "",
    val country: String = "",
    val website: String = "",
    val plantsGrown: List<String> = emptyList(), // List of plant names user grows
    val plantsLiked: List<String> = emptyList(), // List of plant names user likes
    val interests: List<String> = emptyList(), // Gardening interests/topics
    val experienceLevel: String = "", // Beginner, Intermediate, Advanced, Expert
    val purpose: List<String> = emptyList(), // Why they are on PlantSpace
    val plantZoneBadge: String = "", // User identity badge
    val gardenType: String = "", // Balcony, Terrace, etc.
    val gardeningStyle: String = "", // Organic, Hydroponic, etc.
    val socialLinks: Map<String, String> = emptyMap(), // Instagram, YouTube, etc.
    val birthday: Long = 0, // Optional birthday timestamp
    val gender: String = "", // Optional gender
    val privacySettings: Map<String, Boolean> = emptyMap(), // Privacy toggles
    val joinDate: Long = System.currentTimeMillis(),
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val postsCount: Int = 0,
    val isVerified: Boolean = false,
    val isFollowing: Boolean = false,
    val isFollowedBy: Boolean = false,
    val isProfileComplete: Boolean = false, // Flag to check if profile setup is done
    val lastActive: Long = 0, // Timestamp of last activity
    val blockedUsers: List<String> = emptyList(), // List of blocked user IDs
    val chatFolders: Map<String, String> = emptyMap() // conversationId -> folderName (e.g., "work", "personal")
)
