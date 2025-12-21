package `in`.theplantsprouts.plantspace.ui.screens.settings.general

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsTopBar

data class Country(
    val code: String,
    val name: String,
    val flag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionSettingsScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var selectedCountry by remember { mutableStateOf("US") }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    
    val countries = remember {
        listOf(
            Country("US", "United States", "🇺🇸"),
            Country("GB", "United Kingdom", "🇬🇧"),
            Country("CA", "Canada", "🇨🇦"),
            Country("AU", "Australia", "🇦🇺"),
            Country("IN", "India", "🇮🇳"),
            Country("DE", "Germany", "🇩🇪"),
            Country("FR", "France", "🇫🇷"),
            Country("ES", "Spain", "🇪🇸"),
            Country("IT", "Italy", "🇮🇹"),
            Country("BR", "Brazil", "🇧🇷"),
            Country("MX", "Mexico", "🇲🇽"),
            Country("JP", "Japan", "🇯🇵"),
            Country("KR", "South Korea", "🇰🇷"),
            Country("CN", "China", "🇨🇳"),
            Country("NL", "Netherlands", "🇳🇱"),
            Country("SE", "Sweden", "🇸🇪"),
            Country("NO", "Norway", "🇳🇴"),
            Country("DK", "Denmark", "🇩🇰"),
            Country("FI", "Finland", "🇫🇮"),
            Country("PL", "Poland", "🇵🇱"),
            Country("PT", "Portugal", "🇵🇹"),
            Country("GR", "Greece", "🇬🇷"),
            Country("TR", "Turkey", "🇹🇷"),
            Country("RU", "Russia", "🇷🇺"),
            Country("ZA", "South Africa", "🇿🇦"),
            Country("AR", "Argentina", "🇦🇷"),
            Country("CL", "Chile", "🇨🇱"),
            Country("CO", "Colombia", "🇨🇴"),
            Country("PE", "Peru", "🇵🇪"),
            Country("NZ", "New Zealand", "🇳🇿"),
            Country("SG", "Singapore", "🇸🇬"),
            Country("MY", "Malaysia", "🇲🇾"),
            Country("TH", "Thailand", "🇹🇭"),
            Country("VN", "Vietnam", "🇻🇳"),
            Country("PH", "Philippines", "🇵🇭"),
            Country("ID", "Indonesia", "🇮🇩"),
            Country("PK", "Pakistan", "🇵🇰"),
            Country("BD", "Bangladesh", "🇧🇩"),
            Country("EG", "Egypt", "🇪🇬"),
            Country("NG", "Nigeria", "🇳🇬"),
            Country("KE", "Kenya", "🇰🇪"),
            Country("AE", "United Arab Emirates", "🇦🇪"),
            Country("SA", "Saudi Arabia", "🇸🇦"),
            Country("IL", "Israel", "🇮🇱")
        ).sortedBy { it.name }
    }
    
    val filteredCountries = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            countries
        } else {
            countries.filter { 
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.code.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    
    LaunchedEffect(Unit) {
        try {
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                val doc = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(userId)
                    .get()
                    .await()
                
                selectedCountry = doc.getString("country") ?: "US"
            }
        } catch (e: Exception) {
            // Handle error
        } finally {
            isLoading = false
        }
    }
    
    fun saveCountry(countryCode: String) {
        scope.launch {
            isSaving = true
            try {
                val userId = FirebaseAuth.getInstance().currentUser?.uid
                if (userId != null) {
                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(userId)
                        .update("country", countryCode)
                        .await()
                    
                    selectedCountry = countryCode
                    snackbarHostState.showSnackbar(
                        message = "Region updated successfully",
                        duration = SnackbarDuration.Short
                    )
                }
            } catch (e: Exception) {
                snackbarHostState.showSnackbar(
                    message = "Failed to update region: ${e.message}",
                    duration = SnackbarDuration.Long
                )
            } finally {
                isSaving = false
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 100.dp)
            ) {
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    placeholder = { Text("Search countries...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true
                )
                
                // Country List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    items(filteredCountries) { country ->
                        CountryItem(
                            country = country,
                            isSelected = selectedCountry == country.code,
                            onClick = { saveCountry(country.code) },
                            enabled = !isSaving
                        )
                    }
                    
                    if (filteredCountries.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No countries found",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
        
        SettingsTopBar(
            title = "Country/Region",
            onBackClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.TopCenter)
        )
        
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun CountryItem(
    country: Country,
    isSelected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        enabled = enabled,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = country.flag,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = country.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                    Text(
                        text = country.code,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
