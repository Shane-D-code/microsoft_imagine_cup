package com.example.myapplication.ui

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ViewModelFactory
import com.example.myapplication.accessibility.AccessibilityManager
import com.example.myapplication.viewmodel.AlertViewModel
import com.example.myapplication.viewmodel.IncidentViewModel
import com.example.myapplication.viewmodel.ReportIncidentViewModel
import com.example.myapplication.viewmodel.SOSViewModel

@Composable
fun MainAppNavGraph(
    sosViewModel: SOSViewModel,
    alertViewModel: AlertViewModel,
    incidentViewModel: IncidentViewModel,
    accessibilityManager: AccessibilityManager? = null
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            MainScreen(
                sosViewModel = sosViewModel,
                alertViewModel = alertViewModel,
                onNavigateToTimeline = { navController.navigate("timeline") },
                onNavigateToScanArea = { navController.navigate("camera") },
                onNavigateToTrackLocation = { navController.navigate("location") },
                onNavigateToReportIncident = { navController.navigate("report_incident") },
                accessibilityManager = accessibilityManager
            )
        }
        composable("timeline") {
            MyIncidentTimelineScreen(viewModel = incidentViewModel)
        }
        composable("camera") {
            CameraScreen()
        }
        composable("location") {
            LocationScreen()
        }
        composable("report_incident") {
            val context = LocalContext.current
            val r_viewModel: ReportIncidentViewModel = viewModel(
                factory = ViewModelFactory(context.applicationContext as Application)
            )
            ReportIncidentScreen(
                viewModel = r_viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
