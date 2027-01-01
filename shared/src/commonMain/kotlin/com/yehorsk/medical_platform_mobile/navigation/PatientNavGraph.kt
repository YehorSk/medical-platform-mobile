package com.yehorsk.medical_platform_mobile.navigation

import androidx.navigation.NavDestination.Companion.hasRoute
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel.AppointmentsListAction
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel.AppointmentsListViewModel
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.DevicesScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointment_details.AppointmentDetailsScreen
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.AppointmentsListScreen
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.book_appointment.BookAppointmentScreen
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_list_detail.ChatListDetailAdaptiveLayout
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.DataAccessScreen
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.viewmodel.DataAccessViewModel
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access_details.DataAccessDetailsScreen
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.DoctorDetailsScreen
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.viewmodel.DoctorDetailsAction
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.viewmodel.DoctorDetailsViewModel
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_doctor.FindDoctorScreen
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_doctor.viewmodel.FindDoctorViewModel
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.main.ConnectionsMainScreen
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.main.navigation.ConnectionsMainDestination
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.PatientDashboardScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.MedicalCardScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details.ExportDetailsScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_viewer.ExportPdfScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.ExportsScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel.ExportsAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel.ExportsViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_main.MedicalMainDestination
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_main.MedicalMainScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.AttachmentViewerScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.MedicalFilesScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.MedicalRecordDetailsScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_history.RecordHistoryScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_version.RecordVersionScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel.MedicalRecordsAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel.MedicalRecordsViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.MedicalRecordsScreen
import com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.NotificationsScreen
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.ProfileScreen
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.SettingsScreen
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.account_activity.AccountActivityScreen
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.update_password.UpdatePasswordScreen
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.my_files
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.LanguageScreen

fun NavGraphBuilder.patientNavGraph(
    modifier: Modifier = Modifier,
    navController: NavController,
    onChatFullScreenChange: (Boolean) -> Unit = {}
){
    navigation<Graph.Patient>(
        startDestination = Screen.Home
    ){
        composable<Screen.Home> {
            PatientDashboardScreen(
                modifier = modifier,
                navigateToDoctorsScreen = { navController.navigate(Screen.FindDoctor) },
                navigateToChatScreen = { navController.navigateToTab(Screen.Chat) },
                navigateToAppointmentsScreen = { navController.navigate(Screen.MyAppointments) },
                navigateToConversation = { id -> navController.navigate(Screen.ChatDetails(id)) },
                navigateToAppointmentDetails = { id -> navController.navigate(Screen.AppointmentDetails(id)) },
                navigateToMedicalRecords = { navController.navigate(Screen.PatientMedicalRecords) },
                navigateToMedicalRecordDetails = { id -> navController.navigate(Screen.PatientMedicalRecordDetails(id)) },
                navigateToNotifications = { navController.navigate(Screen.Notifications) },
                navigateToTerms = { navController.navigate(Screen.Terms(canAccept = true)) { launchSingleTop = true } }
            )
        }
        composable<Screen.Connect> {
            ConnectionsMainScreen(
                modifier = modifier,
                role = UserRole.PATIENT,
                navigateTo = { destination ->
                    when(destination){
                        ConnectionsMainDestination.Back -> navController.popBackStack()
                        ConnectionsMainDestination.Appointments -> navController.navigate(Screen.MyAppointments)
                        ConnectionsMainDestination.DataAccess -> navController.navigate(Screen.DataAccessGDPR)
                        ConnectionsMainDestination.FindDoctor -> navController.navigate(Screen.FindDoctor)
                        ConnectionsMainDestination.MyDoctors -> navController.navigate(Screen.PatientDoctors)
                        else -> {}
                    }
                }
            )
        }
        composable<Screen.Health> {
            MedicalMainScreen(
                modifier = modifier
                    .fillMaxSize(),
                navigateTo = { destination ->
                    when(destination){
                        MedicalMainDestination.Back -> navController.popBackStack()
                        MedicalMainDestination.MedicalCard -> navController.navigate(Screen.PatientMedicalCard)
                        MedicalMainDestination.MedicalRecords -> navController.navigate(Screen.PatientMedicalRecords)
                        MedicalMainDestination.MyFiles -> navController.navigate(Screen.PatientMyFiles)
                        MedicalMainDestination.Exports -> navController.navigate(Screen.PatientExports)
                    }
                },
                role = UserRole.PATIENT
            )
        }
        composable<Screen.MyAppointments> { backStackEntry ->
            val viewModel: AppointmentsListViewModel = koinViewModel()
            NavigationResultEffect<Boolean>(backStackEntry, APPOINTMENT_CHANGED_RESULT) {
                viewModel.onAction(AppointmentsListAction.OnAppointmentChanged)
            }
            AppointmentsListScreen(
                modifier = modifier
                    .fillMaxSize(),
                viewModel = viewModel,
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onAppointmentClicked = { appointmentId ->
                    navController.navigate(Screen.AppointmentDetails(appointmentId))
                },
                role = UserRole.PATIENT
            )
        }
        composable<Screen.BookAppointment> {
            BookAppointmentScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                goToAppointmentsScreen = {
                    navController.navigate(Screen.MyAppointments) {
                        popUpTo<Screen.Home> {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<Screen.Chat> {
            ChatListDetailAdaptiveLayout(
                modifier = modifier,
                initialChatId = null,
                onFullScreenDetailChange = onChatFullScreenChange,
                onDoctorDetailsClick = { navController.navigateToDoctorFromChat(it) }
            )
        }
        composable<Screen.ChatDetails> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.ChatDetails>()
            ChatListDetailAdaptiveLayout(
                modifier = modifier
                    .fillMaxSize(),
                initialChatId = args.chatId,
                onExitChat = { navController.popBackStack() },
                onDoctorDetailsClick = { navController.navigateToDoctorFromChat(it) }
            )
        }
        composable<Screen.Settings> {
            SettingsScreen(
                modifier = modifier
                    .fillMaxSize(),
                navigateToProfilePage = {
                    navController.navigate(Screen.Profile)
                },
                navigateToUpdatePwdPage = {
                    navController.navigate(Screen.UpdatePwd)
                },
                navigateToLanguagePage = {
                    navController.navigate(Screen.Language)
                },
                navigateToAccountActivityPage = {
                    navController.navigate(Screen.AccountActivity)
                },
                navigateToDevicesPage = {
                    navController.navigate(Screen.Devices())
                }
            )
        }
        composable<Screen.Language>{
            LanguageScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.Devices>{ backStackEntry ->
            DevicesScreen(
                modifier = modifier
                    .fillMaxSize(),
                newSessionId = backStackEntry.toRoute<Screen.Devices>().newSessionId,
                onGoBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.AccountActivity>{
            AccountActivityScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.Notifications>{
            NotificationsScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                navigateTo = { target ->
                    navController.navigate(target.toScreen(UserRole.PATIENT)) { launchSingleTop = true }
                }
            )
        }
        composable<Screen.FindDoctor>{
            val viewModel: FindDoctorViewModel = koinViewModel { parametersOf(false) }
            FindDoctorScreen(
                modifier = modifier
                    .fillMaxSize(),
                viewModel = viewModel,
                goBack = {
                    navController.popBackStack()
                },
                onDoctorClicked = {
                    navController.navigate(Screen.DoctorDetails(it))
                }
            )
        }
        composable<Screen.PatientDoctors>{
            val viewModel: FindDoctorViewModel = koinViewModel { parametersOf(true) }
            FindDoctorScreen(
                modifier = modifier
                    .fillMaxSize(),
                viewModel = viewModel,
                goBack = {
                    navController.popBackStack()
                },
                onDoctorClicked = {
                    navController.navigate(Screen.DoctorDetails(it))
                }
            )
        }
        composable<Screen.DoctorDetails> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.DoctorDetails>()
            val viewModel: DoctorDetailsViewModel = koinViewModel()
            LaunchedEffect(args.doctorId) {
                args.doctorId.let { id ->
                    viewModel.onAction(DoctorDetailsAction.OnGetDoctorById(id))
                }
            }
            DoctorDetailsScreen(
                modifier = modifier
                    .fillMaxSize(),
                goBack = {
                    navController.popBackStack()
                },
                viewModel = viewModel,
                onBookAppointmentClicked = {
                    navController.navigate(Screen.BookAppointment(doctorId = it.id))
                },
                onOpenChatClicked = { conversationId ->
                    if (navController.isOpenedFromChat()) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Screen.ChatDetails(conversationId))
                    }
                }
            )
        }
        composable<Screen.AppointmentDetails> {
            AppointmentDetailsScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onRescheduleClicked = { doctorId, appointmentId ->
                    navController.navigate(Screen.BookAppointment(doctorId, appointmentId))
                },
                onAppointmentChanged = { navController.setResult(APPOINTMENT_CHANGED_RESULT, true) },
                userRole = UserRole.PATIENT,
                onViewMedicalRecordClicked = { recordId, _ ->
                    navController.navigate(Screen.PatientMedicalRecordDetails(recordId))
                }
            )
        }
        composable<Screen.Profile>{
            ProfileScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.UpdatePwd>{
            UpdatePasswordScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.DataAccessGDPR>{
            DataAccessScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onLogClicked = { logId ->
                    navController.navigate(Screen.DataAccessDetails(logId))
                }
            )
        }
        composable<Screen.DataAccessDetails>{ backStackEntry ->
            val args = backStackEntry.toRoute<Screen.DataAccessDetails>()
            val listEntry = remember(backStackEntry) {
                navController.getBackStackEntry<Screen.DataAccessGDPR>()
            }
            val viewModel: DataAccessViewModel = koinViewModel(viewModelStoreOwner = listEntry)
            DataAccessDetailsScreen(
                modifier = modifier
                    .fillMaxSize(),
                logId = args.logId,
                viewModel = viewModel,
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onManageAccessClicked = { doctorId ->
                    navController.navigate(Screen.DoctorDetails(doctorId))
                }
            )
        }
        composable<Screen.PatientMedicalCard>{
            MedicalCardScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.PatientMedicalRecords>{ backStackEntry ->
            val viewModel: MedicalRecordsViewModel = koinViewModel()
            NavigationResultEffect<Boolean>(backStackEntry, RECORD_CHANGED_RESULT) {
                viewModel.onAction(MedicalRecordsAction.OnRecordChanged)
            }
            MedicalRecordsScreen(
                modifier = modifier
                    .fillMaxSize(),
                viewModel = viewModel,
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onRecordClicked = { recordId ->
                    navController.navigate(Screen.PatientMedicalRecordDetails(recordId))
                }
            )
        }
        composable<Screen.PatientMedicalRecordDetails>{
            MedicalRecordDetailsScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onOpenAttachment = { recordId, attachment ->
                    navController.navigate(
                        Screen.PatientAttachmentViewer(
                            recordId = recordId,
                            attachmentId = attachment.id,
                            fileName = attachment.originalFilename,
                            contentType = attachment.contentType.orEmpty()
                        )
                    )
                },
                onHistoryClicked = { recordId, patientGender ->
                    navController.navigate(Screen.PatientMedicalRecordHistory(recordId, patientGender.name))
                },
                onRecordChanged = { navController.setResult(RECORD_CHANGED_RESULT, true) }
            )
        }
        composable<Screen.PatientMedicalRecordHistory> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.PatientMedicalRecordHistory>()
            RecordHistoryScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onVersionClicked = { number ->
                    navController.navigate(
                        Screen.PatientMedicalRecordVersion(args.recordId, number, args.patientGender)
                    )
                }
            )
        }
        composable<Screen.PatientMedicalRecordVersion> {
            RecordVersionScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.PatientMyFiles>{
            MedicalFilesScreen(
                modifier = modifier
                    .fillMaxSize(),
                title = stringResource(UiRes.string.my_files),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onOpenFile = { file ->
                    navController.navigate(
                        Screen.PatientAttachmentViewer(
                            recordId = file.recordId,
                            attachmentId = file.id,
                            fileName = file.originalFilename,
                            contentType = file.contentType
                        )
                    )
                }
            )
        }
        composable<Screen.PatientAttachmentViewer>{
            AttachmentViewerScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.PatientExports>{ backStackEntry ->
            val viewModel: ExportsViewModel = koinViewModel()
            NavigationResultEffect<String>(backStackEntry, DELETED_EXPORT_RESULT) { exportId ->
                viewModel.onAction(ExportsAction.OnExportDeleted(exportId))
            }
            ExportsScreen(
                modifier = modifier
                    .fillMaxSize(),
                viewModel = viewModel,
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onExportClicked = { exportId ->
                    navController.navigate(Screen.PatientExportDetails(exportId))
                }
            )
        }
        composable<Screen.PatientExportDetails>{
            ExportDetailsScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onOpenPdf = { exportId ->
                    navController.navigate(Screen.PatientExportPdf(exportId))
                },
                onExportDeleted = { exportId ->
                    navController.setResult(DELETED_EXPORT_RESULT, exportId)
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.PatientExportPdf>{
            ExportPdfScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                }
            )
        }
    }
}

private fun NavController.navigateToDoctorFromChat(doctorId: String) {
    navigate(Screen.DoctorDetails(doctorId)) { launchSingleTop = true }
}

private fun NavController.isOpenedFromChat(): Boolean =
    previousBackStackEntry?.destination?.let { it.hasRoute<Screen.Chat>() || it.hasRoute<Screen.ChatDetails>() } == true
