package com.example.lawguard.domain.model

data class ContractAnalysisResult(
    val rawText: String,
    val scenario: ContractScenario,
    val riskClauses: List<RiskClause>,
    val overallRisk: RiskLevel,
    val suggestions: List<String>
)

enum class RiskLevel {
    HIGH,
    MEDIUM,
    LOW
}

enum class ContractScenario(val title: String, val description: String) {
    RENT("租房纠纷", "租房合同、押金、维修等"),
    PART_TIME("兼职维权", "工资结算、工伤责任、拖欠工资"),
    INTERNSHIP("实习权益", "实习期限、知识产权、转正问题")
}

data class RiskClause(
    val clauseText: String,
    val riskLevel: RiskLevel,
    val category: String,
    val suggestion: String,
    val originalIndex: Int
)
