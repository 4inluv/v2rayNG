package com.v2ray.ang.ui.main

import com.v2ray.ang.ui.mobile.main.component.ImportMenuAction
import com.v2ray.ang.ui.mobile.main.component.MainImportMenu
import com.v2ray.ang.ui.mobile.main.component.MainMoreMenuAction
import com.v2ray.ang.ui.mobile.main.component.ServerMenuAction
import com.v2ray.ang.ui.mobile.main.component.serverMenuActions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MainImportMenuTest {

    @Test
    fun importMenuOffersOnlyLantlsSources() {
        assertEquals(
            listOf(
                ImportMenuAction.Clipboard,
                ImportMenuAction.LocalFile,
                ImportMenuAction.Lantls,
            ),
            MainImportMenu.importActions(),
        )
    }

    @Test
    fun moreMenuContainsOnlyKeptActions() {
        assertEquals(
            listOf(
                MainMoreMenuAction.RestartService,
                MainMoreMenuAction.DeleteAll,
                MainMoreMenuAction.DeleteDuplicate,
                MainMoreMenuAction.LocateSelected,
                MainMoreMenuAction.TestAll,
                MainMoreMenuAction.TestAllRealPing,
                MainMoreMenuAction.UpdateSubscriptions,
                MainMoreMenuAction.UpdateSubscriptionsMore,
            ),
            MainImportMenu.moreMenuActions(),
        )
    }

    @Test
    fun serverMenuContainsOnlyEditAndDelete() {
        val expected = listOf(
            ServerMenuAction.Edit,
            ServerMenuAction.Delete,
        )
        assertEquals(expected, serverMenuActions())
    }
}
