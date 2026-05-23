package com.example.lawguard.ui.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lawguard.domain.model.CaseInfo
import com.example.lawguard.ui.screens.contract.ContractCameraScreen
import com.example.lawguard.ui.screens.contract.ContractResultScreen
import com.example.lawguard.ui.screens.contract.ContractReviewScreen
import com.example.lawguard.ui.screens.contract.ContractReviewViewModel
import com.example.lawguard.ui.screens.contract.ContractUploadScreen
import com.example.lawguard.ui.screens.home.HomeScreen
import com.example.lawguard.ui.screens.qa.LegalQAScreen
import com.example.lawguard.ui.screens.research.CaseDetailScreen
import com.example.lawguard.ui.screens.research.CaseDetailViewModel
import com.example.lawguard.ui.screens.research.LawDetailScreen
import com.example.lawguard.ui.screens.research.LegalResearchScreen
import com.example.lawguard.ui.screens.research.LegalResearchViewModel
import kotlinx.serialization.json.Json

@Composable
fun LawGuardNavHost(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToQA = { question ->
                    navController.navigate(Screen.LegalQA.createRoute(question))
                },
                onNavigateToContractReview = {
                    navController.navigate(Screen.ContractReview.route)
                },
                onNavigateToLegalResearch = {
                    navController.navigate(Screen.LegalResearch.route)
                }
            )
        }

        composable(
            route = Screen.LegalQA.route,
            arguments = listOf(navArgument("question") { type = NavType.StringType; nullable = true })
        ) { backStackEntry ->
            val question = Uri.decode(backStackEntry.arguments?.getString("question") ?: "")
            LegalQAScreen(
                initialQuestion = question,
                onBack = { navController.popBackStack() },
                onNavigateHome = { navController.navigate(Screen.Home.route) }
            )
        }

        composable(Screen.ContractReview.route) {
            val sharedViewModel: ContractReviewViewModel = hiltViewModel()
            ContractReviewScreen(
                onBack = { navController.popBackStack() },
                onNavigateHome = { navController.navigate(Screen.Home.route) },
                onNavigateToCamera = { contractType ->
                    navController.navigate(Screen.ContractCamera.createRoute(contractType))
                }
            )
        }

        composable(
            route = Screen.ContractCamera.route,
            arguments = listOf(navArgument("contractType") { type = NavType.StringType })
        ) { backStackEntry ->
            val contractType = backStackEntry.arguments?.getString("contractType") ?: "rent"
            ContractCameraScreen(
                contractType = contractType,
                onBack = { navController.popBackStack() },
                onNavigateHome = { navController.navigate(Screen.Home.route) },
                onImageCaptured = { capturedContractType, imagePath ->
                    navController.navigate(Screen.ContractResult.createRoute(capturedContractType, imagePath)) {
                        popUpTo(Screen.ContractCamera.route) { inclusive = true }
                    }
                },
                onError = { error ->
                    Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                }
            )
        }

        composable(
            route = Screen.ContractUpload.route,
            arguments = listOf(navArgument("contractType") { type = NavType.StringType })
        ) { backStackEntry ->
            val contractType = backStackEntry.arguments?.getString("contractType") ?: "rent"
            val parentEntry = navController.getBackStackEntry(Screen.ContractReview.route)
            val sharedViewModel: ContractReviewViewModel = hiltViewModel(parentEntry)
            ContractUploadScreen(
                contractType = contractType,
                onBack = { navController.popBackStack() },
                onNavigateHome = { navController.navigate(Screen.Home.route) },
                onFilesSelected = {
                    navController.navigate(Screen.ContractResult.createRoute(contractType, "uploaded"))
                },
                viewModel = sharedViewModel
            )
        }

        composable(
            route = Screen.ContractResult.route,
            arguments = listOf(
                navArgument("contractType") { type = NavType.StringType },
                navArgument("imagePath") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val contractType = backStackEntry.arguments?.getString("contractType") ?: "rent"
            val imagePath = backStackEntry.arguments?.getString("imagePath") ?: ""
            // For upload path (imagePath = "uploaded"), get shared ViewModel from parent ContractReview entry
            val sharedViewModel: ContractReviewViewModel? = if (imagePath == "uploaded") {
                val parentEntry = navController.getBackStackEntry(Screen.ContractReview.route)
                hiltViewModel(parentEntry)
            } else {
                null
            }
            ContractResultScreen(
                contractType = contractType,
                imagePath = imagePath,
                onBack = {
                    navController.popBackStack(Screen.ContractReview.route, inclusive = false)
                },
                onNavigateHome = { navController.navigate(Screen.Home.route) },
                sharedViewModel = sharedViewModel
            )
        }

        composable(Screen.LegalResearch.route) {
            val viewModel: LegalResearchViewModel = hiltViewModel()
            LegalResearchScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigateHome = { navController.navigate(Screen.Home.route) },
                onNavigateToCase = { caseInfo ->
                    navController.navigate(Screen.CaseDetail.createRoute(caseInfo))
                },
                onNavigateToLaw = { lawId, keyword ->
                    navController.navigate(Screen.LawDetail.createRoute(lawId, keyword))
                }
            )
        }

        composable(
            route = Screen.CaseDetail.route,
            arguments = listOf(navArgument("caseJson") { type = NavType.StringType })
        ) { backStackEntry ->
            val caseJson = backStackEntry.arguments?.getString("caseJson") ?: ""
            val caseInfo = try {
                Uri.decode(caseJson).let { Json.decodeFromString(CaseInfo.serializer(), it) }
            } catch (e: Exception) {
                CaseInfo()
            }
            CaseDetailScreen(
                initialCaseInfo = caseInfo,
                onBack = { navController.popBackStack() },
                onNavigateHome = { navController.navigate(Screen.Home.route) }
            )
        }

        composable(
            route = Screen.LawDetail.route,
            arguments = listOf(
                navArgument("lawId") { type = NavType.StringType },
                navArgument("keyword") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val lawId = Uri.decode(backStackEntry.arguments?.getString("lawId") ?: "")
            val keyword = Uri.decode(backStackEntry.arguments?.getString("keyword") ?: "")
            LawDetailScreen(
                lawId = lawId,
                keyword = keyword,
                onBack = { navController.popBackStack() },
                onNavigateHome = { navController.navigate(Screen.Home.route) }
            )
        }
    }
}
