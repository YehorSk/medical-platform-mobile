package com.yehorsk.medical_platform_mobile.navigation

import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel.AppointmentsListAction
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel.AppointmentsListViewModel
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.DevicesScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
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
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.ProfileScreen
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.update_password.UpdatePasswordScreen
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_list_detail.ChatListDetailAdaptiveLayout
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_patient.FindPatientScreen
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.main.ConnectionsMainScreen
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.main.navigation.ConnectionsMainDestination
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.DoctorDashboardScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.AttachmentViewerScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.CreateMedicalRecordScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.MedicalFilesScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.CorrectMedicalRecordScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.MedicalRecordDetailsScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_history.RecordHistoryScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_version.RecordVersionScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel.MedicalRecordsAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel.MedicalRecordsViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.MedicalRecordsScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.patient_medical_card.PatientMedicalCardScreen
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.medical_files
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.NotificationsScreen
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.SettingsScreen
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.account_activity.AccountActivityScreen
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.DoctorScheduleScreen
import medicalplatformmobile.shared.generated.resources.medical_records
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.LanguageScreen

fun NavGraphBuilder.doctorNavGraph(
    modifier: Modifier = Modifier,
    navController: NavController,
    onChatFullScreenChange: (Boolean) -> Unit = {}
){
    navigation<Graph.Doctor>(
        startDestination = Screen.Home
    ){
        composable<Screen.Home> {
            DoctorDashboardScreen(
                modifier = modifier,
                navigateToChatScreen = { navController.navigateToTab(Screen.Chat) },
                navigateToConversation = { id -> navController.navigate(Screen.ChatDetails(id)) },
                navigateToNotifications = { navController.navigate(Screen.Notifications) },
                navigateToAppointmentsScreen = { navController.navigate(Screen.MyAppointments) },
                navigateToAppointmentDetails = { id -> navController.navigate(Screen.AppointmentDetails(id)) },
                navigateToTerms = { navController.navigate(Screen.Terms(canAccept = true)) { launchSingleTop = true } }
            )
        }
        composable<Screen.Connect> {
            ConnectionsMainScreen(
                modifier = modifier,
                role = UserRole.DOCTOR,
                navigateTo = { destination ->
                    when(destination){
                        ConnectionsMainDestination.Back -> navController.popBackStack()
                        ConnectionsMainDestination.Appointments -> navController.navigate(Screen.MyAppointments)
                        ConnectionsMainDestination.DataAccess -> {}
                        ConnectionsMainDestination.MyPatients -> { navController.navigate(Screen.MyPatients)}
                        else -> {}
                    }
                }
            )
        }
        composable<Screen.Health> {
            Box(
                modifier = modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ){
                Text(
                    text = stringResource(UiRes.string.medical_records)
                )
            }
        }
        composable<Screen.Chat> {
            ChatListDetailAdaptiveLayout(
                modifier = modifier,
                initialChatId = null,
                onFullScreenDetailChange = onChatFullScreenChange
            )
        }
        composable<Screen.ChatDetails> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.ChatDetails>()
            ChatListDetailAdaptiveLayout(
                modifier = modifier
                    .fillMaxSize(),
                initialChatId = args.chatId,
                onExitChat = { navController.popBackStack() }
            )
        }
        composable<Screen.CreateMedicalRecord> {
            CreateMedicalRecordScreen(
                modifier = modifier
                    .fillMaxSize(),
                goBack = {
                    navController.popBackStack()
                },
                onRecordCreatedSuccessfully = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.MyPatients> {
            FindPatientScreen(
                modifier = modifier
                    .fillMaxSize(),
                onPatientClicked = { patientId ->
                    navController.navigate(Screen.DoctorPatientMedicalCard(patientId))
                },
                goBack = {
                    navController.popBackStack()
                },
            )
        }
        composable<Screen.DoctorPatientMedicalCard> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.DoctorPatientMedicalCard>()
            PatientMedicalCardScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onMedicalRecordsClicked = {
                    navController.navigate(Screen.DoctorPatientMedicalRecords(args.patientId))
                },
                onMedicalFilesClicked = {
                    navController.navigate(Screen.DoctorPatientMedicalFiles(args.patientId))
                }
            )
        }
        composable<Screen.DoctorPatientMedicalRecords> { backStackEntry ->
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
                    navController.navigate(Screen.DoctorMedicalRecordDetails(recordId))
                }
            )
        }
        composable<Screen.DoctorMedicalRecordDetails> {
            MedicalRecordDetailsScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onOpenAttachment = { recordId, attachment ->
                    navController.navigate(
                        Screen.DoctorAttachmentViewer(
                            recordId = recordId,
                            attachmentId = attachment.id,
                            fileName = attachment.originalFilename,
                            contentType = attachment.contentType.orEmpty()
                        )
                    )
                },
                onHistoryClicked = { recordId, patientGender ->
                    navController.navigate(Screen.DoctorMedicalRecordHistory(recordId, patientGender.name))
                },
                onCorrectClicked = { recordId, patientGender ->
                    navController.navigate(Screen.DoctorCorrectMedicalRecord(recordId, patientGender.name))
                },
                onRecordChanged = { navController.setResult(RECORD_CHANGED_RESULT, true) }
            )
        }
        composable<Screen.DoctorCorrectMedicalRecord> {
            CorrectMedicalRecordScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onRecordCorrected = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.DoctorMedicalRecordHistory> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.DoctorMedicalRecordHistory>()
            RecordHistoryScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onVersionClicked = { number ->
                    navController.navigate(
                        Screen.DoctorMedicalRecordVersion(args.recordId, number, args.patientGender)
                    )
                }
            )
        }
        composable<Screen.DoctorMedicalRecordVersion> {
            RecordVersionScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.DoctorAttachmentViewer> {
            AttachmentViewerScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                }
            )
        }
        composable<Screen.DoctorPatientMedicalFiles> {
            MedicalFilesScreen(
                modifier = modifier
                    .fillMaxSize(),
                title = stringResource(UiRes.string.medical_files),
                onGoBackClicked = {
                    navController.popBackStack()
                },
                onOpenFile = { file ->
                    navController.navigate(
                        Screen.DoctorAttachmentViewer(
                            recordId = file.recordId,
                            attachmentId = file.id,
                            fileName = file.originalFilename,
                            contentType = file.contentType
                        )
                    )
                }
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
                navigateToMySchedulePage = {
                    navController.navigate(Screen.MySchedule)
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
                    navController.navigate(target.toScreen(UserRole.DOCTOR)) { launchSingleTop = true }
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
        composable<Screen.MySchedule> {
            DoctorScheduleScreen(
                modifier = modifier
                    .fillMaxSize(),
                onGoBackClicked = {
                    navController.popBackStack()
                },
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
                role = UserRole.DOCTOR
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
                userRole = UserRole.DOCTOR,
                onCreateMedicalRecordClicked = { appointmentId ->
                    navController.navigate(Screen.CreateMedicalRecord(appointmentId))
                },
                onViewMedicalRecordClicked = { recordId, patientGender ->
                    navController.navigate(Screen.DoctorMedicalRecordDetails(recordId, patientGender.name))
                }
            )
        }
    }
}