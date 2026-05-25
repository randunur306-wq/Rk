@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.database.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- Dynamic Visual / Custom SVG Icon Composables for High Polish ---

@Composable
fun ShieldIcon(modifier: Modifier = Modifier, color: Color = WhatsappGreen) {
    Canvas(modifier = modifier.size(16.dp)) {
        val width = size.width
        val height = size.height
        val path = Path().apply {
            moveTo(width / 2f, 2f)
            quadraticTo(width - 2f, 2f, width - 2f, height / 3f)
            quadraticTo(width - 2f, height - 4f, width / 2f, height - 1f)
            quadraticTo(2f, height - 4f, 2f, height / 3f)
            quadraticTo(2f, 2f, width / 2f, 2f)
            close()
        }
        drawPath(path = path, color = color, style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
fun CustomVideoIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier.size(24.dp)) {
        drawRoundRect(
            color = color,
            topLeft = Offset(2f, 4f),
            size = androidx.compose.ui.geometry.Size(14.dp.toPx(), 10.dp.toPx()),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
        )
        val path = Path().apply {
            moveTo(16.dp.toPx(), 7.dp.toPx())
            lineTo(22.dp.toPx(), 4.dp.toPx())
            lineTo(22.dp.toPx(), 14.dp.toPx())
            lineTo(16.dp.toPx(), 11.dp.toPx())
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
fun CustomMicIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier.size(24.dp)) {
        val cx = size.width / 2
        val cy = size.height / 2
        drawRoundRect(
            color = color,
            topLeft = Offset(cx - 3.dp.toPx(), cy - 8.dp.toPx()),
            size = androidx.compose.ui.geometry.Size(6.dp.toPx(), 11.dp.toPx()),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
        )
        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - 6.dp.toPx(), cy - 1.dp.toPx()),
            size = androidx.compose.ui.geometry.Size(12.dp.toPx(), 8.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
        drawLine(
            color = color,
            start = Offset(cx, cy + 7.dp.toPx()),
            end = Offset(cx, cy + 10.dp.toPx()),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
fun CustomPhotoIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier.size(24.dp)) {
        drawRoundRect(
            color = color,
            topLeft = Offset(2f, 3f),
            size = androidx.compose.ui.geometry.Size(20.dp.toPx(), 14.dp.toPx()),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(7.dp.toPx(), 7.dp.toPx()))
        val path = Path().apply {
            moveTo(4.dp.toPx(), 15.dp.toPx())
            lineTo(9.dp.toPx(), 10.dp.toPx())
            lineTo(14.dp.toPx(), 14.dp.toPx())
            lineTo(18.dp.toPx(), 9.dp.toPx())
            lineTo(20.dp.toPx(), 15.dp.toPx())
            close()
        }
        drawPath(path = path, color = color)
    }
}

// --- Initials Avatar generator to maintain zero offline asset dependency ---
@Composable
fun AvatarView(
    seedName: String,
    modifier: Modifier = Modifier,
    size: Double = 48.0,
    hasStatusRing: Boolean = false,
    ringColor: Color = WhatsappGreen,
    isOnline: Boolean = false
) {
    val initial = seedName.take(1).uppercase()
    val bgGradient = remember(seedName) {
        val colors = listOf(
            listOf(Color(0xFF00796B), Color(0xFF004D40)),
            listOf(Color(0xFF388E3C), Color(0xFF1B5E20)),
            listOf(Color(0xFF1976D2), Color(0xFF0D47A1)),
            listOf(Color(0xFFD32F2F), Color(0xFFB71C1C)),
            listOf(Color(0xFFF57C00), Color(0xFFE65100)),
            listOf(Color(0xFF7B1FA2), Color(0xFF4A148C))
        )
        val hash = seedName.hashCode().coerceAtLeast(0)
        colors[hash % colors.size]
    }

    Box(modifier = modifier.size(size.dp), contentAlignment = Alignment.Center) {
        if (hasStatusRing) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = ringColor,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                            floatArrayOf(35f, 15f), 0f
                        )
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (hasStatusRing) 3.5.dp else 0.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(bgGradient)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                color = Color.White,
                fontSize = (size * 0.44).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            )
        }

        if (isOnline) {
            Box(
                modifier = Modifier
                    .size((size * 0.28).dp)
                    .clip(CircleShape)
                    .background(WhatsappGreen)
                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                    .align(Alignment.BottomEnd)
            )
        }
    }
}

// --- MASTER SCREEN DISPATCHER ---

@Composable
fun MChatMasterView(viewModel: ChatViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    MyApplicationTheme(darkTheme = isDarkMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
                when (screen) {
                    is ChatViewModel.Screen.Splash -> SplashScreen()
                    is ChatViewModel.Screen.Login -> LoginScreen(viewModel)
                    is ChatViewModel.Screen.Home -> HomeScreen(viewModel)
                    is ChatViewModel.Screen.ChatDetail -> ChatDetailScreen(
                        viewModel = viewModel,
                        chatId = screen.chatId,
                        peerUsername = screen.peerUsername
                    )
                    is ChatViewModel.Screen.Profile -> ProfileScreen(viewModel)
                    is ChatViewModel.Screen.Admin -> AdminDashboardScreen(viewModel)
                    is ChatViewModel.Screen.CallActive -> CallActiveScreen(viewModel)
                }
            }
        }
    }
}

// --- 1. SPLASH SCREEN ---

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(WhatsappGreen)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = "M Chat Logo",
                    tint = Color.White,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "M Chat",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = FontFamily.SansSerif
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Secure Mobile Messenger",
                fontSize = 13.sp,
                color = TextGray
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ShieldIcon(color = WhatsappGreen, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "End-to-End Encrypted Style System",
                fontSize = 11.sp,
                color = TextGray,
                letterSpacing = 1.sp
            )
        }
    }
}

// --- 2. LOGIN & SIGN UP SCREEN ---

@Composable
fun LoginScreen(viewModel: ChatViewModel) {
    var isSignUp by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    val authError by viewModel.authError.collectAsState()

    var showGoogleDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Main Branding Header
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(WhatsappGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "M",
                    color = Color.White,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "M Chat",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSystemInDarkTheme()) Color.White else TealDark
            )
            Text(
                text = if (isSignUp) "Create unique account" else "Sign with Email or @Username",
                fontSize = 14.sp,
                color = TextGray,
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Auth Selector Slider
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (isSystemInDarkTheme()) BorderDark else BorderLight)
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(19.dp))
                        .background(if (!isSignUp) WhatsappGreen else Color.Transparent)
                        .clickable { isSignUp = false }
                        .testTag("login_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sign In",
                        color = if (!isSignUp) Color.White else TextGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(19.dp))
                        .background(if (isSignUp) WhatsappGreen else Color.Transparent)
                        .clickable { isSignUp = true }
                        .testTag("signup_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sign Up",
                        color = if (isSignUp) Color.White else TextGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Input Fields Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSystemInDarkTheme()) SurfaceDark else SurfaceLight
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    if (isSignUp) {
                        OutlinedTextField(
                            value = usernameInput,
                            onValueChange = { usernameInput = it.trim().replace(" ", "") },
                            label = { Text("Choose Unique Username") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = WhatsappGreen) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("username_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = WhatsappGreen,
                                focusedLabelColor = WhatsappGreen
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text(if (isSignUp) "Email Address" else "Email or Username") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = WhatsappGreen) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WhatsappGreen,
                            focusedLabelColor = WhatsappGreen
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = WhatsappGreen) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WhatsappGreen,
                            focusedLabelColor = WhatsappGreen
                        )
                    )
                }
            }

            if (authError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFEBEE))
                        .padding(12.dp)
                ) {
                    Text(
                        text = authError ?: "",
                        color = Color(0xFFC62828),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            Button(
                onClick = {
                    if (isSignUp) {
                        viewModel.signUp(emailInput, usernameInput, passwordInput)
                    } else {
                        viewModel.login(emailInput, passwordInput)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = WhatsappGreen),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text(
                    text = if (isSignUp) "Create Account" else "Let's Chat",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Google Sign In integration
            OutlinedButton(
                onClick = { showGoogleDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("google_login_button"),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (isSystemInDarkTheme()) Color.White else Color.Black
                ),
                border = BorderStroke(1.dp, if (isSystemInDarkTheme()) BorderDark else BorderLight)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star, // representing Google Logo Star
                        contentDescription = "Google Sign In",
                        tint = AccentYellow,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Sign in with Google",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // RK footer requested explicitly at the bottom of login
            Text(
                text = "Developed by RK",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = WhatsappGreen.copy(alpha = 0.8f),
                letterSpacing = 1.2.sp
            )

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Google Signin Simulation Chooser Modal
    if (showGoogleDialog) {
        Dialog(onDismissRequest = { showGoogleDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(12.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Google Accounts",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Select a profile to sign in with Google",
                        fontSize = 13.sp,
                        color = TextGray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val dummyAccounts = listOf(
                        "Alex Smith" to "alex.smith@gmail.com",
                        "Jane Doe" to "jane.doe@gmail.com",
                        "Android Developer" to "developer.rk@gmail.com"
                    )

                    dummyAccounts.forEach { (name, email) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showGoogleDialog = false
                                    viewModel.loginWithGoogleSimulated(email, name)
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarView(seedName = name, size = 32.0)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(text = email, fontSize = 11.sp, color = TextGray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(
                        onClick = { showGoogleDialog = false },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Cancel", color = WhatsappGreen)
                    }
                }
            }
        }
    }
}

// --- 3. HOME SCREEN WITH CHATS, STATUS, CALLS ---

@Composable
fun HomeScreen(viewModel: ChatViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allChats by viewModel.allChats.collectAsState()
    val allStatuses by viewModel.allStatuses.collectAsState()
    val allCalls by viewModel.allCalls.collectAsState()
    var searchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var selectedTab by remember { mutableStateOf(0) } // 0=Chats, 1=Status, 2=Calls

    // Search Peer Sheet trigger
    var showPeerSearchSheet by remember { mutableStateOf(false) }

    // Dropdown Settings menu State
    var showMenu by remember { mutableStateOf(false) }

    // Wallpaper custom status sheets
    var showStatusCreationSheet by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .background(if (isSystemInDarkTheme()) SurfaceDark else TealDark)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                // Primary Title bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (searchActive) {
                        IconButton(onClick = {
                            searchActive = false
                            searchQuery = ""
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Close Search", tint = Color.White)
                        }
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search chats or users...", color = Color.White.copy(alpha = 0.7f)) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                cursorColor = Color.White,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                            }
                        }
                    } else {
                        Text(
                            text = "M Chat",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(onClick = { searchActive = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                        }

                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.White)
                        }

                        // Options Drawer
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                text = { Text("My Profile") },
                                onClick = {
                                    showMenu = false
                                    viewModel.navigateTo(ChatViewModel.Screen.Profile)
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                text = { Text("Toggle Dark Mode") },
                                onClick = {
                                    showMenu = false
                                    viewModel.toggleMode()
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                text = { Text("Admin Console") },
                                onClick = {
                                    showMenu = false
                                    viewModel.navigateTo(ChatViewModel.Screen.Admin)
                                }
                            )
                            Divider()
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Close, contentDescription = null) },
                                text = { Text("Log Out") },
                                onClick = {
                                    showMenu = false
                                    viewModel.logout()
                                }
                            )
                        }
                    }
                }

                // WhatsApp Sliding Tabs layout
                Row(modifier = Modifier.fillMaxWidth()) {
                    val tabs = listOf("Chats", "Status", "Calls")
                    tabs.forEachIndexed { index, title ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = index }
                                .padding(vertical = 12.dp)
                                .testTag("tab_$title"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = title.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (selectedTab == index) Color.White else Color.White.copy(alpha = 0.65f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                // Indicator bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(3.dp)
                                        .background(if (selectedTab == index) WhatsappGreen else Color.Transparent)
                                )
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            // Context specific Floating Action Button
            when (selectedTab) {
                0 -> {
                    FloatingActionButton(
                        onClick = { showPeerSearchSheet = true },
                        containerColor = WhatsappGreen,
                        contentColor = Color.White,
                        modifier = Modifier
                            .testTag("fab_chats")
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New chat")
                    }
                }
                1 -> {
                    FloatingActionButton(
                        onClick = { showStatusCreationSheet = true },
                        containerColor = WhatsappGreen,
                        contentColor = Color.White,
                        modifier = Modifier
                            .testTag("fab_status")
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Create status text")
                    }
                }
                2 -> {
                    FloatingActionButton(
                        onClick = {
                            // simulated quick call from RK to trigger call interface
                            viewModel.receiveIncomingCallSimulated("RK", isVoice = true)
                        },
                        containerColor = WhatsappGreen,
                        contentColor = Color.White,
                        modifier = Modifier
                            .testTag("fab_calls")
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Simulate Incoming Call")
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> ChatsTab(viewModel, allChats, searchQuery)
                1 -> StatusTab(viewModel, allStatuses)
                2 -> CallsTab(viewModel, allCalls)
            }
        }
    }

    // Modal Sheet Directory User Search list
    if (showPeerSearchSheet) {
        Dialog(onDismissRequest = { showPeerSearchSheet = false }) {
            Card(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .heightIn(max = 500.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Start chat with user", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    var searchUserQuery by remember { mutableStateOf("") }
                    OutlinedTextField(
                        value = searchUserQuery,
                        onValueChange = { searchUserQuery = it },
                        placeholder = { Text("Type username...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WhatsappGreen)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val filteredUsers = viewModel.allUsers.value.filter {
                        it.username.contains(searchUserQuery, ignoreCase = true) &&
                                it.username != (currentUser?.username ?: "")
                    }

                    if (filteredUsers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "No user found with '$searchUserQuery'", color = TextGray)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(filteredUsers) { peer ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showPeerSearchSheet = false
                                            val cId = viewModel.searchAndCreateChat(peer.username)
                                            if (cId != null) {
                                                viewModel.navigateTo(ChatViewModel.Screen.ChatDetail(cId, peer.username))
                                            }
                                        }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AvatarView(seedName = peer.username, size = 42.0, isOnline = peer.isOnline)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = peer.username, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Text(text = peer.bio, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp, color = TextGray)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showPeerSearchSheet = false }) {
                            Text("Cancel", color = WhatsappGreen)
                        }
                    }
                }
            }
        }
    }

    // Modal Status text uploader
    if (showStatusCreationSheet) {
        var statusMsg by remember { mutableStateOf("") }
        val statusBgColors = listOf("#004D40", "#1E88E5", "#D81B60", "#F4511E", "#3949AB", "#43A047")
        var selectedColorIdx by remember { mutableStateOf(0) }

        Dialog(onDismissRequest = { showStatusCreationSheet = false }) {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(
                    modifier = Modifier
                        .background(Color(android.graphics.Color.parseColor(statusBgColors[selectedColorIdx])))
                        .padding(20.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "Share Story Status",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    TextField(
                        value = statusMsg,
                        onValueChange = { statusMsg = it },
                        placeholder = { Text("What is on your mind?", color = Color.White.copy(alpha = 0.6f)) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            cursorColor = Color.White,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("status_compose_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Color picker row
                    Text(text = "Wallpaper color", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        statusBgColors.forEachIndexed { i, c ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(c)))
                                    .border(
                                        width = if (selectedColorIdx == i) 2.5.dp else 0.dp,
                                        color = Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColorIdx = i }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { showStatusCreationSheet = false },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                        ) {
                            Text("Close")
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = {
                                if (statusMsg.isNotBlank()) {
                                    viewModel.uploadStatus(statusMsg, statusBgColors[selectedColorIdx])
                                    showStatusCreationSheet = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Post")
                        }
                    }
                }
            }
        }
    }
}

// --- TAB CHATS VIEW ---

@Composable
fun ChatsTab(
    viewModel: ChatViewModel,
    chatList: List<ChatEntity>,
    searchQuery: String
) {
    val typingMap by viewModel.typingStatus.collectAsState()

    val filteredList = chatList.filter {
        it.peerUsername.contains(searchQuery, ignoreCase = true) ||
                it.lastMessageText.contains(searchQuery, ignoreCase = true)
    }

    if (filteredList.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = null,
                    tint = TextGray.copy(alpha = 0.5f),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "No active conversations", color = TextGray)
                Text(text = "Tap + button below to start chatting!", fontSize = 12.sp, color = TextGray.copy(alpha = 0.8f))
            }
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(filteredList) { chat ->
                val isTyping = typingMap[chat.chatId] ?: false
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.navigateTo(
                                ChatViewModel.Screen.ChatDetail(
                                    chat.chatId,
                                    chat.peerUsername
                                )
                            )
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("chat_row_${chat.peerUsername}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarView(seedName = chat.peerUsername, size = 52.0)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = chat.peerUsername,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier.weight(1f)
                            )
                            val timeStr = remember(chat.lastMessageTimestamp) {
                                val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
                                sdf.format(java.util.Date(chat.lastMessageTimestamp))
                            }
                            Text(
                                text = timeStr,
                                fontSize = 11.sp,
                                color = if (chat.unreadCount > 0) WhatsappGreen else TextGray
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        if (isTyping) {
                            Text(
                                text = "typing...",
                                color = WhatsappGreen,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = chat.lastMessageText,
                                color = TextGray,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (chat.unreadCount > 0) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(WhatsappGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chat.unreadCount.toString(),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Divider(
                    color = if (isSystemInDarkTheme()) BorderDark else BorderLight,
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(start = 80.dp)
                )
            }
        }
    }
}

// --- TAB STATUS VIEW ---

@Composable
fun StatusTab(viewModel: ChatViewModel, list: List<StatusEntity>) {
    val currentUser by viewModel.currentUser.collectAsState()

    var activeViewedStatus by remember { mutableStateOf<StatusEntity?>(null) }

    val myStatusList = list.filter { it.username == (currentUser?.username ?: "") }
    val otherStatusList = list.filter { it.username != (currentUser?.username ?: "") }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Core header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                AvatarView(seedName = currentUser?.username ?: "You", size = 48.0)
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(WhatsappGreen)
                        .align(Alignment.BottomEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = "My Status", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    text = if (myStatusList.isNotEmpty()) "Tap to view active updates" else "Tap to add status story",
                    fontSize = 13.sp,
                    color = TextGray
                )
            }
        }

        // Recent Updates Divider Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isSystemInDarkTheme()) BorderDark else BorderLight.copy(alpha = 0.5f))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(text = "Recent updates", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextGray)
        }

        if (otherStatusList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No status stories active", color = TextGray, fontSize = 13.sp)
            }
        } else {
            // Group status stories by user to avoid duplications
            val groupedStories = otherStatusList.groupBy { it.username }
            groupedStories.forEach { (username, stories) ->
                val recentStory = stories.first()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            activeViewedStatus = recentStory
                            viewModel.viewStatus(recentStory.id)
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarView(seedName = username, size = 52.0, hasStatusRing = true)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = username, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        val relativeTime = remember(recentStory.timestamp) {
                            val diff = System.currentTimeMillis() - recentStory.timestamp
                            when {
                                diff < 60000 -> "Just now"
                                diff < 3600000 -> "${diff / 60000} mins ago"
                                else -> "${diff / 3600000} hours ago"
                            }
                        }
                        Text(text = relativeTime, fontSize = 13.sp, color = TextGray)
                    }
                }
                Divider(
                    color = if (isSystemInDarkTheme()) BorderDark else BorderLight,
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(start = 80.dp)
                )
            }
        }
    }

    // Modal Status Story Viewer dialog
    if (activeViewedStatus != null) {
        val currVal = activeViewedStatus!!
        Dialog(onDismissRequest = { activeViewedStatus = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.7f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (currVal.mediaType == "IMAGE_TEXT_BG") {
                            Color(android.graphics.Color.parseColor(currVal.mediaData))
                        } else {
                            BackgroundDark
                        }
                    )
                    .padding(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header top info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarView(seedName = currVal.username, size = 38.0)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = currVal.username, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "M Chat Stories", color = Color.White.copy(0.7f), fontSize = 11.sp)
                        }
                        IconButton(onClick = { activeViewedStatus = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Text Content
                    Text(
                        text = currVal.text,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Views footer info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Face, contentDescription = null, tint = Color.White.copy(0.8f), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${currVal.viewCount} views",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// --- TAB CALLS VIEW ---

@Composable
fun CallsTab(viewModel: ChatViewModel, list: List<CallEntity>) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (list.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = TextGray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "No call records logged", color = TextGray)
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.clearCalls() }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Recent Phone Logs", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextGray)
                Text(text = "Clear History", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WhatsappGreen)
            }
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(list) { call ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarView(seedName = call.username, size = 48.0)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = call.username, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (call.status == "Missed") Icons.Default.Close else Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (call.status == "Missed") Color.Red else WhatsappGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                val timeStr = remember(call.timestamp) {
                                    val sdf = java.text.SimpleDateFormat("MMM dd, hh:mm a", java.util.Locale.getDefault())
                                    sdf.format(java.util.Date(call.timestamp))
                                }
                                Text(text = "$timeStr (${call.status})", fontSize = 12.sp, color = TextGray)
                            }
                        }

                        IconButton(onClick = { viewModel.startCall(call.username, call.isVoice) }) {
                            Icon(
                                imageVector = if (call.isVoice) Icons.Default.Call else Icons.Default.Star,
                                contentDescription = "Call peer back",
                                tint = WhatsappGreen
                            )
                        }
                    }
                    Divider(color = if (isSystemInDarkTheme()) BorderDark else BorderLight, thickness = 0.5.dp, modifier = Modifier.padding(start = 78.dp))
                }
            }
        }
    }
}

// --- 4. CHAT DETAIL CONVERSATION SCREEN ---

@Composable
fun ChatDetailScreen(
    viewModel: ChatViewModel,
    chatId: String,
    peerUsername: String
) {
    val messages by viewModel.currentMessages.collectAsState()
    val typingStatus by viewModel.typingStatus.collectAsState()
    val isPeerTyping = typingStatus[chatId] ?: false

    var textInput by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()

    var showMenuOptions by remember { mutableStateOf(false) }

    // Custom wallpapers choice list
    var wallpaperColor by remember { mutableStateOf("#111B21") } // default Dark Slate
    val wallpapersHex = listOf("#111B21", "#3F4E4F", "#202C33", "#232D3F", "#A5C0F3", "#B1C29E")

    // Active message interaction context (Reactions / Reply)
    var selectedMsgForActions by remember { mutableStateOf<MessageEntity?>(null) }
    var replyingMessageContext by remember { mutableStateOf<MessageEntity?>(null) }

    // Media attachment chooser sheet
    var showMediaSheet by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(chatId) {
        viewModel.loadMessages(chatId)
    }

    LaunchedEffect(messages.size, isPeerTyping) {
        if (messages.isNotEmpty()) {
            delay(100)
            lazyListState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isSystemInDarkTheme()) SurfaceDark else TealDark)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(ChatViewModel.Screen.Home) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                AvatarView(seedName = peerUsername, size = 36.0)
                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = peerUsername, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                    Text(
                        text = if (isPeerTyping) "typing..." else "online",
                        color = if (isPeerTyping) WhatsappGreen else Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        fontWeight = if (isPeerTyping) FontWeight.Bold else FontWeight.Normal
                    )
                }

                IconButton(onClick = { viewModel.startCall(peerUsername, isVoice = true) }) {
                    Icon(Icons.Default.Call, contentDescription = "Voice Call", tint = Color.White)
                }

                IconButton(onClick = { viewModel.startCall(peerUsername, isVoice = false) }) {
                    Icon(Icons.Default.Star, contentDescription = "Video Call", tint = Color.White)
                }

                IconButton(onClick = { showMenuOptions = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = Color.White)
                }

                DropdownMenu(expanded = showMenuOptions, onDismissRequest = { showMenuOptions = false }) {
                    DropdownMenuItem(
                        text = { Text("Report Peer") },
                        onClick = {
                            showMenuOptions = false
                            viewModel.reportUser(peerUsername, "Aggressive language simulated.")
                            viewModel.navigateTo(ChatViewModel.Screen.Home)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Block Peer") },
                        onClick = {
                            showMenuOptions = false
                            viewModel.blockUser(peerUsername)
                            viewModel.navigateTo(ChatViewModel.Screen.Home)
                        }
                    )
                    Divider()
                    // Wallpaper picker trigger within items
                    wallpapersHex.forEachIndexed { i, hex ->
                        DropdownMenuItem(
                            text = { Text("Set Wallpaper: Theme ${i + 1}") },
                            onClick = {
                                showMenuOptions = false
                                wallpaperColor = hex
                                viewModel.updateWallpaper(chatId, hex)
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(android.graphics.Color.parseColor(wallpaperColor)))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Secure encryption badge warning
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isSystemInDarkTheme()) BorderDark else Color(0xFFFFF9C4)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            ShieldIcon(color = WhatsappGreen, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Messages are locally stored using Room SQLite. Tap to verify.",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSystemInDarkTheme()) Color.White else Color.Black
                            )
                        }
                    }
                }

                // Scrollable chat column
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages) { msg ->
                        val isSelf = msg.sender == (viewModel.currentUser.value?.username ?: "")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(0.82f)
                                    .combinedClickable(
                                        onClick = { /* trigger reactions sheet */ },
                                        onLongClick = { selectedMsgForActions = msg }
                                    ),
                                horizontalAlignment = if (isSelf) Alignment.End else Alignment.Start
                            ) {
                                Card(
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (isSelf) 16.dp else 4.dp,
                                        bottomEnd = if (isSelf) 4.dp else 16.dp
                                    ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelf) {
                                            if (isSystemInDarkTheme()) OutgoingBubbleDark else OutgoingBubbleLight
                                        } else {
                                            if (isSystemInDarkTheme()) IncomingBubbleDark else IncomingBubbleLight
                                        }
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                        // Reply details header if replied
                                        if (msg.replyText != null) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 4.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color.Black.copy(alpha = 0.08f))
                                                    .padding(8.dp)
                                            ) {
                                                Text(
                                                    text = msg.replyText,
                                                    fontSize = 12.sp,
                                                    color = TextGray,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        // Media Message elements
                                        if (msg.mediaType != "TEXT") {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(140.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color.Black.copy(0.15f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Icon(
                                                        imageVector = when (msg.mediaType) {
                                                            "IMAGE" -> Icons.Default.Face
                                                            "VIDEO" -> Icons.Default.PlayArrow
                                                            "VOICE" -> Icons.Default.Settings
                                                            else -> Icons.Default.Email
                                                        },
                                                        contentDescription = null,
                                                        tint = WhatsappGreen,
                                                        modifier = Modifier.size(36.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = msg.text,
                                                        color = if (isSystemInDarkTheme()) Color.White else Color.Black,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                        } else {
                                            // Regular Text
                                            Text(
                                                text = msg.text,
                                                fontSize = 14.sp,
                                                color = if (isSystemInDarkTheme() || isSelf) Color.White else Color.Black
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        // Footer specs
                                        Row(
                                            modifier = Modifier.align(Alignment.End),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val timeStr = remember(msg.timestamp) {
                                                val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
                                                sdf.format(java.util.Date(msg.timestamp))
                                            }
                                            Text(
                                                text = if (msg.isEdited) "edited $timeStr" else timeStr,
                                                fontSize = 10.sp,
                                                color = TextGray
                                            )
                                            if (isSelf) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Read receipt",
                                                    tint = if (msg.isRead) WhatsappGreen else TextGray,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Interactive message Reaction Shelf Display
                                if (msg.reaction != null) {
                                    Box(
                                        modifier = Modifier
                                            .offset(y = (-6).dp)
                                            .padding(end = 4.dp, start = 4.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSystemInDarkTheme()) BorderDark else BorderLight)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = msg.reaction, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // If currently replying to something, show context banner above input
                if (replyingMessageContext != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSystemInDarkTheme()) BorderDark else BorderLight)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Replying to:", color = WhatsappGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = replyingMessageContext!!.text, color = TextGray, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { replyingMessageContext = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close Reply", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Custom media message simulated files bar
                if (showMediaSheet) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSystemInDarkTheme()) SurfaceDark else BorderLight)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        val mediaOptions = listOf(
                            Triple("IMAGE", "Photo", Color(0xFF9C27B0)),
                            Triple("VIDEO", "Video", Color(0xFFE91E63)),
                            Triple("VOICE", "Voice", Color(0xFF4CAF50)),
                            Triple("DOCUMENT", "Doc", Color(0xFF2196F3))
                        )
                        mediaOptions.forEach { (type, label, col) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    showMediaSheet = false
                                    viewModel.sendMessage(
                                        chatId = chatId,
                                        receiverUsername = peerUsername,
                                        text = "Simulated $label Attachment",
                                        mediaType = type,
                                        mediaPath = "dummy_filepath"
                                    )
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(col),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Input bar row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isSystemInDarkTheme()) SurfaceDark else SurfaceLight)
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { /* Insert custom smiley list */ }) {
                            Icon(Icons.Default.Face, contentDescription = "Smiley", tint = TextGray)
                        }

                        TextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            placeholder = { Text("Message...", color = TextGray) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                cursorColor = WhatsappGreen,
                                focusedTextColor = if (isSystemInDarkTheme()) Color.White else Color.Black,
                                unfocusedTextColor = if (isSystemInDarkTheme()) Color.White else Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_input_text")
                        )

                        IconButton(onClick = { showMediaSheet = !showMediaSheet }) {
                            Icon(Icons.Default.Star, contentDescription = "Attach media", tint = TextGray)
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(WhatsappGreen)
                            .clickable {
                                if (textInput.isNotBlank()) {
                                    viewModel.sendMessage(
                                        chatId = chatId,
                                        receiverUsername = peerUsername,
                                        text = textInput,
                                        replyToId = replyingMessageContext?.id,
                                        replyText = replyingMessageContext?.text
                                    )
                                    textInput = ""
                                    replyingMessageContext = null
                                }
                            }
                            .testTag("send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }

    // Modal Action sheet when user longs press a chat message
    if (selectedMsgForActions != null) {
        val activeMsg = selectedMsgForActions!!
        Dialog(onDismissRequest = { selectedMsgForActions = null }) {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(18.dp).fillMaxWidth()) {
                    Text(text = "Message Actions", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Reactions line
                    Text(text = "React with emoji:", fontSize = 11.sp, color = TextGray)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        listOf("👍", "❤️", "😂", "😮", "😢", "🙏").forEach { emoji ->
                            Text(
                                text = emoji,
                                fontSize = 28.sp,
                                modifier = Modifier
                                    .clickable {
                                        viewModel.reactToMessage(activeMsg.id, emoji)
                                        selectedMsgForActions = null
                                    }
                                    .padding(4.dp)
                            )
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    // List controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                replyingMessageContext = activeMsg
                                selectedMsgForActions = null
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = WhatsappGreen)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "Reply to this message")
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedMsgForActions = null
                                viewModel.deleteMessage(activeMsg.id)
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "Delete Message", color = Color.Red)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { selectedMsgForActions = null }) {
                            Text("Close", color = WhatsappGreen)
                        }
                    }
                }
            }
        }
    }
}

// --- 5. EDIT PROFILE INFO SCREEN ---

@Composable
fun ProfileScreen(viewModel: ChatViewModel) {
    val user by viewModel.currentUser.collectAsState()
    var bioInput by remember(user) { mutableStateOf(user?.bio ?: "Hey there!") }
    var showVisibilityToggle by remember(user) { mutableStateOf(user?.emailVisible ?: false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Settings Profile") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(ChatViewModel.Screen.Home) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isSystemInDarkTheme()) SurfaceDark else TealDark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.padding(26.dp), contentAlignment = Alignment.Center) {
                AvatarView(seedName = user?.username ?: "You", size = 110.0)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(WhatsappGreen)
                        .align(Alignment.BottomEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Picture", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "@${user?.username ?: "Guest"}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = user?.email ?: "guest@mchat.com",
                fontSize = 14.sp,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(30.dp))

            OutlinedTextField(
                value = bioInput,
                onValueChange = { bioInput = it },
                label = { Text("About Info / Bio status") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WhatsappGreen, focusedLabelColor = WhatsappGreen)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Email visibility row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(0.5.dp, TextGray.copy(0.4f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Email Visibility Settings", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = "Allow search contacts to view my register email credentials dynamically.", fontSize = 11.sp, color = TextGray)
                }
                Switch(
                    checked = showVisibilityToggle,
                    onCheckedChange = { showVisibilityToggle = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = WhatsappGreen)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = {
                    viewModel.updateProfileInfo(bioInput, "", showVisibilityToggle)
                    viewModel.navigateTo(ChatViewModel.Screen.Home)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WhatsappGreen),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text(text = "Save Profile updates", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- 6. VOICE AND VIDEO CALLS SIMULATION SCREEN ---

@Composable
fun CallActiveScreen(viewModel: ChatViewModel) {
    val activeCall by viewModel.activeCall.collectAsState()
    val callVal = activeCall ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 48.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShieldIcon(color = WhatsappGreen, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "End-to-End Encrypted VoIP", color = TextGray, fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(32.dp))

                AvatarView(seedName = callVal.peerUsername, size = 110.0)
                Spacer(modifier = Modifier.height(14.dp))
                Text(text = callVal.peerUsername, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)

                val callStatusInfo = when (callVal.callState) {
                    "Ringing" -> if (callVal.isIncoming) "Incoming voice call ringing..." else "Ringing outgoing connection..."
                    "Connected" -> {
                        val mins = callVal.durationSeconds / 60
                        val secs = callVal.durationSeconds % 60
                        String.format("%02d:%02d", mins, secs)
                    }
                    else -> "Ended..."
                }
                Text(
                    text = callStatusInfo,
                    color = if (callVal.callState == "Connected") WhatsappGreen else TextGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Bottom Buttons
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (callVal.callState == "Ringing" && callVal.isIncoming) {
                    // Incoming buttons block
                    Row(
                        modifier = Modifier.fillMaxWidth(0.81f),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        // Accept green button
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(WhatsappGreen)
                                .clickable { viewModel.acceptCall() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Accept", tint = Color.White)
                        }

                        // Decline red button
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color.Red)
                                .clickable { viewModel.declineCall() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Decline", tint = Color.White)
                        }
                    }
                } else {
                    // On call buttons context
                    Row(
                        modifier = Modifier.fillMaxWidth(0.85f),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Settings, contentDescription = "Muter", tint = Color.White.copy(0.8f))
                        }

                        // Outgoing Red Hang-up ringer
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color.Red)
                                .clickable { viewModel.hangUpCall() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Hang up", tint = Color.White)
                        }

                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Face, contentDescription = "Speaker toggle", tint = Color.White.copy(0.8f))
                        }
                    }
                }
            }
        }
    }
}

// --- 7. ADMIN DASHBOARD SCREEN ---

@Composable
fun AdminDashboardScreen(viewModel: ChatViewModel) {
    val usersList by viewModel.allUsers.collectAsState()
    val reportsList by viewModel.allReports.collectAsState()

    var activeAdminTab by remember { mutableStateOf(0) } // 0=Users List, 1=Reports

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("M Chat Administration") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(ChatViewModel.Screen.Home) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.DarkGray,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Slider Console Tab Header Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Gray.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeAdminTab = 0 }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "User Ban Console (${usersList.size})",
                        fontWeight = FontWeight.Bold,
                        color = if (activeAdminTab == 0) WhatsappGreen else TextGray
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeAdminTab = 1 }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Reports Center (${reportsList.size})",
                        fontWeight = FontWeight.Bold,
                        color = if (activeAdminTab == 1) WhatsappGreen else TextGray
                    )
                }
            }

            if (activeAdminTab == 0) {
                // User database Ban/Unban lists
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(usersList) { u ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarView(seedName = u.username, size = 42.0)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = u.username, fontWeight = FontWeight.Bold)
                                    Text(text = u.email, fontSize = 11.sp, color = TextGray)
                                }
                            }
                            if (u.isBanned) {
                                Button(
                                    onClick = { viewModel.unbanUserFromAdmin(u.username) },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsappGreen)
                                ) {
                                    Text(text = "Unban", color = Color.White)
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.banUserFromAdmin(u.username) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                ) {
                                    Text(text = "Ban user", color = Color.White)
                                }
                            }
                        }
                        Divider()
                    }
                }
            } else {
                // Reports list flow
                if (reportsList.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "No user reports submitted", color = TextGray)
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(reportsList) { r ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(text = "Reporter: @${r.reporter}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(
                                        text = "Reported Offender: @${r.reportedUser}",
                                        color = Color.Red,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "Reason: ${r.reason}", fontSize = 13.sp)

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = { viewModel.banUserFromAdmin(r.reportedUser) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                        ) {
                                            Text("Ban Offender")
                                        }
                                        TextButton(onClick = { viewModel.dismissReport(r.id) }) {
                                            Text("Dismiss Report", color = WhatsappGreen)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
