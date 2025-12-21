
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatActiveStatus(lastActive: Long): String {
    if (lastActive == 0L) return "Offline"
    
    val now = System.currentTimeMillis()
    val diff = now - lastActive
    
    return when {
        diff < 60000 -> "Active now" // Less than 1 minute
        diff < 3600000 -> "Active ${diff / 60000}m ago" // Less than 1 hour
        diff < 86400000 -> "Active ${diff / 3600000}h ago" // Less than 1 day
        else -> "Last seen ${SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(lastActive))}"
    }
}
