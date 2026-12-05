package pb.first_app.callblockerandroid

import android.Manifest
import android.app.role.RoleManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.delay
import pb.first_app.callblockerandroid.app.CallBlockerApplication
import pb.first_app.callblockerandroid.data.BlockListRepository
import pb.first_app.callblockerandroid.ui.AddNumberScreen
import pb.first_app.callblockerandroid.ui.BlockedNumbersScreen
import pb.first_app.callblockerandroid.ui.theme.CallBlockerAndroidTheme
import pb.first_app.callblockerandroid.viewmodel.BlockListViewModel
import pb.first_app.callblockerandroid.viewmodel.BlockListViewModelFactory

class MainActivity : ComponentActivity() {

    private val callScreeningRoleHeld = mutableStateOf(false)

    private fun refreshCallScreeningRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)

            callScreeningRoleHeld.value =
                roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
        } else {
            callScreeningRoleHeld.value = false
        }
    }

    override fun onResume() {
        super.onResume()
        refreshCallScreeningRole()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val roleManager =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                getSystemService(RoleManager::class.java)
            } else {
                null
            }

        val roleRequestLauncher =
            registerForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) {
                refreshCallScreeningRole()
            }

        val contactsPermissionLauncher =
            registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { }

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_CONTACTS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            contactsPermissionLauncher.launch(
                Manifest.permission.READ_CONTACTS
            )
        }

        refreshCallScreeningRole()

        val app = application as CallBlockerApplication

        val repository = BlockListRepository(
            app.database.blockedNumberDao()
        )

        val factory = BlockListViewModelFactory(repository)

        val viewModel = ViewModelProvider(
            this,
            factory
        )[BlockListViewModel::class.java]

        setContent {
            CallBlockerAndroidTheme {
                HomeScreen(
                    viewModel = viewModel,
                    isCallScreeningRoleHeld = callScreeningRoleHeld.value,
                    onRequestCallScreeningRole = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            if (
                                roleManager?.isRoleAvailable(
                                    RoleManager.ROLE_CALL_SCREENING
                                ) == true
                            ) {
                                roleRequestLauncher.launch(
                                    roleManager.createRequestRoleIntent(
                                        RoleManager.ROLE_CALL_SCREENING
                                    )
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: BlockListViewModel,
    isCallScreeningRoleHeld: Boolean,
    onRequestCallScreeningRole: () -> Unit
) {
    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }

    var showCallScreeningDialog by rememberSaveable {
        mutableStateOf(!isCallScreeningRoleHeld)
    }

    var phoneNumber by rememberSaveable {
        mutableStateOf("")
    }

    var addNumberMessage by rememberSaveable {
        mutableStateOf("")
    }

    var viewListMessage by rememberSaveable {
        mutableStateOf("")
    }

    var addMessageVersion by rememberSaveable {
        mutableIntStateOf(0)
    }

    var viewListMessageVersion by rememberSaveable {
        mutableIntStateOf(0)
    }

    val blockedNumbers by viewModel.blockedNumbers.collectAsState()

    LaunchedEffect(isCallScreeningRoleHeld) {
        showCallScreeningDialog = !isCallScreeningRoleHeld
    }

    LaunchedEffect(addNumberMessage, addMessageVersion) {
        if (
            addNumberMessage == "Number saved" ||
            addNumberMessage == "Number saved with country code 91"
        ) {
            val savedMessage = addNumberMessage
            val currentVersion = addMessageVersion

            delay(10_000)

            if (
                addMessageVersion == currentVersion &&
                addNumberMessage == savedMessage
            ) {
                addNumberMessage = ""
            }
        }
    }

    LaunchedEffect(viewListMessage, viewListMessageVersion) {
        if (viewListMessage == "Number removed successfully") {
            val message = viewListMessage
            val version = viewListMessageVersion

            delay(10_000)

            if (
                viewListMessageVersion == version &&
                viewListMessage == message
            ) {
                viewListMessage = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Text(
            text = "Call Blocker",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (isCallScreeningRoleHeld) {
                "Call blocking is enabled"
            } else {
                "Call blocking is not enabled"
            },
            color = if (isCallScreeningRoleHeld) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.error
            },
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Add Number") }
            )

            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("View List") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedTab == 0) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AddNumberScreen(
                    phoneNumber = phoneNumber,
                    onPhoneNumberChange = {
                        phoneNumber = it
                        addNumberMessage = ""
                    },
                    message = addNumberMessage,
                    onAddNumber = { numberToAdd, title, note ->
                        viewModel.addNumber(
                            numberToAdd,
                            title,
                            note
                        ) { result ->
                            addNumberMessage = result

                            if (
                                result == "Number saved" ||
                                result == "Number saved with country code 91"
                            ) {
                                phoneNumber = ""
                                addMessageVersion++
                            }
                        }
                    }
                )
            }
        } else {
            BlockedNumbersScreen(
                modifier = Modifier.weight(1f),
                blockedNumbers = blockedNumbers,
                message = viewListMessage,
                onSortChange = {
                    viewModel.setSortOrder(it)
                },
                onRemoveNumber = { blockedNumber ->
                    viewModel.removeNumber(blockedNumber) { result ->
                        viewListMessage = result

                        if (result == "Number removed successfully") {
                            viewListMessageVersion++
                        }
                    }
                },
                onEditNumber = { item, number, title, note ->
                    viewModel.editNumber(
                        item,
                        number,
                        title,
                        note
                    ) {
                        viewListMessage = it
                    }
                }
            )
        }
    }

    if (showCallScreeningDialog) {
        AlertDialog(
            onDismissRequest = {
                showCallScreeningDialog = false
            },
            title = {
                Text("Enable call screening")
            },
            text = {
                Text(
                    "Allow Call Blocker to identify and block unwanted calls."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCallScreeningDialog = false
                        onRequestCallScreeningRole()
                    }
                ) {
                    Text("Enable")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCallScreeningDialog = false
                    }
                ) {
                    Text("Not now")
                }
            }
        )
    }
}