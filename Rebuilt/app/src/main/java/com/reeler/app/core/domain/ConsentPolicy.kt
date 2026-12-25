package com.reeler.app.core.domain

/** Whether Reeler may look at the screen. Switching the Android service on is not consent. */
object ConsentPolicy {

    /**
     * @param answer what the person chose on the consent screen, or null if never asked.
     * @param onboarded true with a null [answer] means they set Reeler up before the consent screen
     *   existed. Their counting carries on, and the app asks the next time it is opened.
     */
    fun mayWatch(answer: Boolean?, onboarded: Boolean): Boolean = answer ?: onboarded

    fun mustAsk(answer: Boolean?, onboarded: Boolean): Boolean = answer == null && onboarded
}
