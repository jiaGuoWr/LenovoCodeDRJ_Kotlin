package com.lenovo.drj.kotlin.inspections

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.codeInspection.LocalInspectionTool

/**
 * Base class for inspection tests.
 * Provides common test infrastructure for testing IntelliJ inspections.
 */
abstract class InspectionTestBase : BasePlatformTestCase() {
    
    override fun getTestDataPath(): String = "src/test/testData"
    
    /**
     * Helper to check that an inspection reports problems on given code
     */
    protected fun checkHighlighting(code: String, inspectionClass: Class<out LocalInspectionTool>) {
        myFixture.configureByText("Test.kt", code)
        myFixture.enableInspections(inspectionClass)
        myFixture.checkHighlighting()
    }
    
    /**
     * Helper to verify quick fix is available and apply it
     */
    protected fun checkQuickFix(
        code: String,
        expectedCode: String,
        inspectionClass: Class<out LocalInspectionTool>,
        quickFixName: String
    ) {
        myFixture.configureByText("Test.kt", code)
        myFixture.enableInspections(inspectionClass)
        
        val intention = myFixture.findSingleIntention(quickFixName)
        myFixture.launchAction(intention)
        
        myFixture.checkResult(expectedCode)
    }
}
