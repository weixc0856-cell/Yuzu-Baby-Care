package com.yuzubaby.app.ui.screen.settings

import android.content.Context
import com.yuzubaby.app.data.repository.RecordRepository
import com.yuzubaby.app.data.repository.SettingsRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `saveBabyInfo catches repository exception and sets saveError`() {
        val settingsRepo = mockk<SettingsRepository> {
            coEvery { saveBabyInfo(any(), any()) } throws RuntimeException("Save failed")
        }
        val recordRepo = mockk<RecordRepository>(relaxed = true)
        val vm = SettingsViewModel(mockk<Context>(relaxed = true), settingsRepo, recordRepo)
        vm.updateBabyName("Test")
        vm.saveBabyInfo()
        testDispatcher.scheduler.advanceUntilIdle()
        val state = vm.state.value
        assertNotNull(state.saveError)
        assertTrue(state.saveError!!.contains("Save failed"))
    }
}
