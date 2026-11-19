package com.reeler.app

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Verifies that the local JVM unit-test harness is wired up and executable.
 *
 * This is a deliberately trivial assertion: its only purpose is to prove that
 * the `testDebugUnitTest` task discovers, compiles, and runs a test in the
 * `src/test` source set. It does not exercise application behavior, which is
 * covered by later tasks (REEL-02, REEL-03).
 */
class InfrastructureVerificationTest {

    @Test
    fun unitTestHarness_executes() {
        assertEquals(4, 2 + 2)
    }
}
