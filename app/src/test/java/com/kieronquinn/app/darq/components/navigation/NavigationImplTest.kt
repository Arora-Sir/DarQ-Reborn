package com.kieronquinn.app.darq.components.navigation

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationImplTest {

    //A file picker result can reach the app before the rebuilt screen collects, so the event has to wait for it
    @Test
    fun eventSentWithNoCollectorReachesTheNextOne() = runBlocking {
        val navigation = NavigationImpl()
        navigation.navigate(42)
        val event = withTimeout(1000) { navigation.navigationBus.first() }
        assertEquals(Navigation.NavigationEvent.Id(42), event)
    }

}
