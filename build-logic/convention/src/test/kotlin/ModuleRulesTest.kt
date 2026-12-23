import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ModuleRulesTest {
    @Test
    fun `feature depending on another feature is rejected`() {
        val problems = ModuleRules.violations(":feature:wallets", listOf(":core:ui", ":feature:tasks"))
        assertEquals(1, problems.size)
        assertTrue(problems.single().contains(":feature:tasks"))
    }

    @Test
    fun `feature depending on core modules is allowed`() {
        assertTrue(ModuleRules.violations(":feature:wallets", listOf(":core:domain", ":core:ui")).isEmpty())
    }

    @Test
    fun `domain must not depend on anything`() {
        assertEquals(1, ModuleRules.violations(":core:domain", listOf(":core:ui")).size)
    }

    @Test
    fun `parsing may depend on domain only`() {
        assertTrue(ModuleRules.violations(":core:parsing", listOf(":core:domain")).isEmpty())
        assertEquals(1, ModuleRules.violations(":core:parsing", listOf(":core:database")).size)
    }

    @Test
    fun `core module must not depend on a feature or the app`() {
        assertEquals(2, ModuleRules.violations(":core:reports", listOf(":feature:reports", ":app")).size)
    }
}
