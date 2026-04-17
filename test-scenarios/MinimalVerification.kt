package test.scenarios

/**
 * Minimal, compilable scenario to verify DRJ inspections quickly.
 */
class MinimalVerification {
    // Expected: KT-SEC001
    private val password = "123456"

    fun query(stmt: java.sql.Statement, userName: String) {
        // Expected: KT-SEC003
        stmt.executeQuery("SELECT * FROM users WHERE name = '" + userName + "'")
    }
}
