package com.example.ui.screens

import android.content.Intent
import android.text.format.DateUtils
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.remote.CircleDocument
import com.example.data.remote.CircleMemberStats
import com.example.data.remote.CircleType
import com.example.data.remote.CommunityRepository
import com.example.data.remote.LocalWorshipStatsSnapshot
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.authStateFlow
import com.example.data.remote.onGoogleSignInClicked
import com.example.data.remote.signOutFromCircles
import com.example.viewmodel.CirclesUiState
import com.example.viewmodel.CommunityViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun CommunityFamilySettingsCard(
    circleDisplayName: String,
    localStatsBase: LocalWorshipStatsSnapshot,
    onSaveDisplayName: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var triedSilentSignIn by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!triedSilentSignIn && auth.currentUser == null) {
            triedSilentSignIn = true
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = "Community and Family",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Community & Family",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Share a circle code to encourage family & community in Salah, deeds & garden growth",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val user = currentUser
            if (user == null) {
                CirclesSignInGateCard(
                    onSignInSuccess = {
                        onShowMessage("Signed in! Create or join a Family or Community circle.")
                    },
                    onSignInError = { err ->
                        onShowMessage(err)
                    }
                )
            } else {
                key(user.uid) {
                    val effectiveName = circleDisplayName.ifBlank {
                        user.displayName?.trim()?.take(40).orEmpty().ifBlank { "Member" }
                    }
                    val resolvedStats = localStatsBase.copy(displayName = effectiveName)
                    val communityVm: CommunityViewModel = viewModel(
                        key = user.uid,
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY]) {
                                    "APPLICATION_KEY missing from CreationExtras"
                                }
                                val databaseId = app.getString(R.string.firestore_database_id)
                                val db = FirebaseFirestore.getInstance(databaseId)
                                CommunityViewModel(CommunityRepository(db), user.uid)
                            }
                        }
                    )

                    AuthenticatedCirclesContent(
                        currentUser = user,
                        displayName = effectiveName,
                        localStats = resolvedStats,
                        viewModel = communityVm,
                        onSaveDisplayName = onSaveDisplayName,
                        onShowMessage = onShowMessage,
                        onSignOut = {
                            signOutFromCircles(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = {
                                    onShowMessage("Signed out of Community & Family")
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CirclesSignInGateCard(
    onSignInSuccess: () -> Unit,
    onSignInError: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Sign in with Google to create separate Family and Community circles with private invite codes and live progress sharing.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = {
                    isSigningIn = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isSigningIn = false
                            onSignInSuccess()
                        },
                        onAuthError = { msg ->
                            isSigningIn = false
                            onSignInError(msg)
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isSigningIn = false
                        }
                    )
                },
                enabled = !isSigningIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("circles_google_sign_in_button")
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Signing in...")
                } else {
                    Text("Sign in with Google")
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedCirclesContent(
    currentUser: FirebaseUser,
    displayName: String,
    localStats: LocalWorshipStatsSnapshot,
    viewModel: CommunityViewModel,
    onSaveDisplayName: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val circlesState by viewModel.circlesState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    var selectedType by rememberSaveable { mutableStateOf(CircleType.FAMILY) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var circleToRename by remember { mutableStateOf<CircleDocument?>(null) }
    var circleToLeaveOrDelete by remember { mutableStateOf<CircleDocument?>(null) }

    LaunchedEffect(feedback) {
        feedback?.let {
            onShowMessage(it)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(circlesState, localStats) {
        if (circlesState is CirclesUiState.Success) {
            viewModel.autoSyncIfNeeded(localStats)
        }
    }

    // Signed-in profile bar
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sharing as $displayName",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${localStats.salahStreak} streak • ${localStats.todaySalahCount}/5 today • ${localStats.gardenPlantCount} plants",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { showEditNameDialog = true },
                    modifier = Modifier.testTag("edit_circle_name_button")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit shared display name")
                }
                IconButton(
                    onClick = { viewModel.syncStatsManually(localStats) },
                    enabled = !isBusy,
                    modifier = Modifier.testTag("sync_circle_stats_button")
                ) {
                    Icon(Icons.Rounded.Sync, contentDescription = "Sync stats now")
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("circles_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = "Sign out")
                }
            }
        }
    }

    // Family vs Community switcher
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CircleType.entries.forEach { type ->
            val selected = selectedType == type
            FilterChip(
                selected = selected,
                onClick = { selectedType = type },
                leadingIcon = {
                    Icon(
                        imageVector = if (type == CircleType.FAMILY) Icons.Rounded.FamilyRestroom else Icons.Rounded.Groups,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = { Text(type.label) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("circle_tab_${type.name.lowercase()}")
            )
        }
    }

    // Create / Join CTA row
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { showCreateDialog = true },
            enabled = !isBusy,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("create_circle_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Create ${selectedType.label}")
        }
        OutlinedButton(
            onClick = { showJoinDialog = true },
            enabled = !isBusy,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("join_circle_button")
        ) {
            Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Join w/ Code")
        }
    }

    // Circles List State
    AnimatedContent(
        targetState = circlesState,
        label = "circlesStateTransition"
    ) { state ->
        when (state) {
            CirclesUiState.Loading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Loading ${selectedType.label} circles...")
                }
            }

            is CirclesUiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            is CirclesUiState.Success -> {
                val filtered = remember(state.circles, selectedType) {
                    state.circles.filter { it.resolvedType == selectedType }
                }
                if (filtered.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "No ${selectedType.label} circles yet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (selectedType == CircleType.FAMILY) {
                                    "Create a Family circle to get a shareable code (FAM-XXXXXX) or enter a family member's code to view each other's Salah & Garden stats."
                                } else {
                                    "Create a Community circle to share your code (COM-XXXXXX) with friends or your local masjid study group."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        filtered.forEach { circle ->
                            CircleDetailCard(
                                circle = circle,
                                currentUid = currentUser.uid,
                                onCopyCode = {
                                    clipboard.setText(AnnotatedString(circle.code))
                                    onShowMessage("Copied code ${circle.code}")
                                },
                                onShareCode = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Join my Mihrab ${circle.resolvedType.label} circle \"${circle.name}\" using code: ${circle.code}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Circle Code"))
                                },
                                onRename = { circleToRename = circle },
                                onLeaveOrDelete = { circleToLeaveOrDelete = circle }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var circleNameInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create ${selectedType.label} Circle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "A unique share code (${selectedType.prefix}-XXXXXX) will be generated so members can join.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = circleNameInput,
                        onValueChange = { if (it.length <= 40) circleNameInput = it },
                        label = { Text("${selectedType.label} Name") },
                        placeholder = {
                            Text(if (selectedType == CircleType.FAMILY) "e.g., Khan Family" else "e.g., Fajr Accountability")
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_circle_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createCircle(circleNameInput, selectedType, localStats)
                        showCreateDialog = false
                    },
                    enabled = circleNameInput.trim().length >= 2,
                    modifier = Modifier.testTag("confirm_create_circle_button")
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showJoinDialog) {
        var codeInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJoinDialog = false },
            title = { Text("Join Circle by Code") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter the Family (FAM-...) or Community (COM-...) invite code shared with you.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { if (it.length <= 20) codeInput = it.uppercase() },
                        label = { Text("Invite Code") },
                        placeholder = { Text("FAM-7K9M2P") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("join_circle_code_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.joinCircle(codeInput, localStats)
                        showJoinDialog = false
                    },
                    enabled = codeInput.trim().length >= 5,
                    modifier = Modifier.testTag("confirm_join_circle_button")
                ) {
                    Text("Join")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJoinDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showEditNameDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Display Name in Circles") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 40) nameInput = it },
                    label = { Text("Name shown to members") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = nameInput.trim()
                        if (cleaned.isNotEmpty()) {
                            onSaveDisplayName(cleaned)
                            viewModel.syncStatsManually(localStats.copy(displayName = cleaned))
                        }
                        showEditNameDialog = false
                    },
                    enabled = nameInput.trim().isNotEmpty()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) { Text("Cancel") }
            }
        )
    }

    circleToRename?.let { target ->
        var newName by remember(target.code) { mutableStateOf(target.name) }
        AlertDialog(
            onDismissRequest = { circleToRename = null },
            title = { Text("Rename Circle") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { if (it.length <= 40) newName = it },
                    label = { Text("Circle Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.renameCircle(target.code, newName)
                        circleToRename = null
                    },
                    enabled = newName.trim().length >= 2
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { circleToRename = null }) { Text("Cancel") }
            }
        )
    }

    circleToLeaveOrDelete?.let { target ->
        val isOwner = target.ownerId == currentUser.uid
        AlertDialog(
            onDismissRequest = { circleToLeaveOrDelete = null },
            title = { Text(if (isOwner) "Delete Circle?" else "Leave Circle?") },
            text = {
                Text(
                    if (isOwner) {
                        "Deleting \"${target.name}\" removes this circle and code (${target.code}) for all ${target.memberUids.size} members."
                    } else {
                        "You will leave \"${target.name}\" and stop sharing your stats with this circle."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.leaveOrDeleteCircle(target)
                        circleToLeaveOrDelete = null
                    }
                ) {
                    Text(if (isOwner) "Delete" else "Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = { circleToLeaveOrDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CircleDetailCard(
    circle: CircleDocument,
    currentUid: String,
    onCopyCode: () -> Unit,
    onShareCode: () -> Unit,
    onRename: () -> Unit,
    onLeaveOrDelete: () -> Unit
) {
    val isOwner = circle.ownerId == currentUid
    val sortedMembers = remember(circle.memberStats, circle.memberUids) {
        circle.memberUids
            .mapNotNull { uid -> circle.memberStats[uid] }
            .sortedWith(
                compareByDescending<CircleMemberStats> { it.salahStreak }
                    .thenByDescending { it.todaySalahCount }
                    .thenByDescending { it.gardenPlantCount }
            )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .testTag("circle_card_${circle.code}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = circle.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (isOwner) "Owner" else "Member",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${circle.memberUids.size} member${if (circle.memberUids.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    if (isOwner) {
                        IconButton(onClick = onRename) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Rename circle", modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onLeaveOrDelete) {
                        Icon(
                            imageVector = if (isOwner) Icons.Rounded.DeleteOutline else Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = if (isOwner) "Delete circle" else "Leave circle",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Invite Code Share Row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Share Code",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = circle.code,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilledTonalButton(
                            onClick = onCopyCode,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("copy_code_${circle.code}")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy", style = MaterialTheme.typography.labelMedium)
                        }
                        FilledTonalButton(
                            onClick = onShareCode,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("share_code_${circle.code}")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            if (sortedMembers.isEmpty()) {
                Text(
                    text = "Waiting for member stats to sync...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                sortedMembers.forEach { member ->
                    MemberStatsRow(
                        member = member,
                        isSelf = member.uid == currentUid
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemberStatsRow(
    member: CircleMemberStats,
    isSelf: Boolean
) {
    val updatedLabel = remember(member.updatedAt) {
        val millis = member.updatedAt?.toDate()?.time
        if (millis != null) {
            DateUtils.getRelativeTimeSpanString(
                millis,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
            ).toString()
        } else {
            "Just now"
        }
    }
    val initial = member.displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "M"

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelf) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = member.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isSelf) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "You",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${member.gardenTierLabel} • Synced $updatedLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 5-dot Today's Salah mini progress
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val todayCount = member.todaySalahCount.toInt().coerceIn(0, 5)
                    repeat(5) { idx ->
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx < todayCount) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                )
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$todayCount/5",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatMiniPill(
                    icon = Icons.Rounded.Whatshot,
                    text = "${member.salahStreak} streak (best ${member.bestStreak})"
                )
                StatMiniPill(
                    icon = Icons.Rounded.CheckCircle,
                    text = "${member.todayDeedsCount} deeds • ${member.totalPrayersLogged} salah total"
                )
                StatMiniPill(
                    icon = Icons.Rounded.AutoAwesome,
                    text = "${member.zikrTodayCount} zikr today"
                )
                StatMiniPill(
                    icon = Icons.Rounded.Park,
                    text = "${member.gardenPlantCount} plants"
                )
            }
        }
    }
}

@Composable
private fun StatMiniPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
