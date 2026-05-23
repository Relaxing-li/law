package com.example.lawguard.ui.navigation

import android.net.Uri
import com.example.lawguard.domain.model.CaseInfo
import com.example.lawguard.domain.model.LawInfo
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object LegalQA : Screen("qa?question={question}") {
        fun createRoute(question: String = "") = if (question.isNotEmpty()) "qa?question=${Uri.encode(question)}" else "qa"
    }
    data object ContractReview : Screen("contract_review")
    data object ContractCamera : Screen("contract_camera/{contractType}") {
        fun createRoute(contractType: String) = "contract_camera/$contractType"
    }
    data object ContractUpload : Screen("contract_upload/{contractType}") {
        fun createRoute(contractType: String) = "contract_upload/$contractType"
    }
    data object ContractResult : Screen("contract_result/{contractType}/{imagePath}") {
        fun createRoute(contractType: String, imagePath: String) =
            "contract_result/${Uri.encode(contractType)}/${Uri.encode(imagePath)}"
    }
    data object LegalResearch : Screen("legal_research")
    data object CaseDetail : Screen("case/{caseJson}") {
        fun createRoute(caseInfo: CaseInfo): String {
            val json = Uri.encode(Json.encodeToString(CaseInfo.serializer(), caseInfo))
            return "case/$json"
        }
    }
    data object LawDetail : Screen("law/{lawId}/{keyword}") {
        fun createRoute(lawId: String, keyword: String = ""): String {
            return "law/${Uri.encode(lawId)}/${Uri.encode(keyword)}"
        }
    }
}
