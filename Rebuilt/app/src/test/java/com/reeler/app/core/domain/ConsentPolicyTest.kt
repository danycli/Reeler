package com.reeler.app.core.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsentPolicyTest {

    @Test
    fun nothingIsWatchedBeforeSetupEvenWithTheServiceOn() =
        assertFalse(ConsentPolicy.mayWatch(answer = null, onboarded = false))

    @Test
    fun refusingMeansNothingIsWatched() =
        assertFalse(ConsentPolicy.mayWatch(answer = false, onboarded = true))

    @Test
    fun agreeingAllowsCounting() =
        assertTrue(ConsentPolicy.mayWatch(answer = true, onboarded = true))

    @Test
    fun someoneFromAnOlderVersionKeepsCountingAndIsAskedOnce() {
        assertTrue(ConsentPolicy.mayWatch(answer = null, onboarded = true))
        assertTrue(ConsentPolicy.mustAsk(answer = null, onboarded = true))
        assertFalse(ConsentPolicy.mustAsk(answer = true, onboarded = true))
        assertFalse(ConsentPolicy.mustAsk(answer = false, onboarded = true))
    }
}
