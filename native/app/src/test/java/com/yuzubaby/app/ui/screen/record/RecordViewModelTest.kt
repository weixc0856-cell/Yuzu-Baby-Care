package com.yuzubaby.app.ui.screen.record

import com.yuzubaby.app.data.db.entity.BabyCareRecordEntity
import com.yuzubaby.app.data.model.RecordType
import com.yuzubaby.app.data.repository.RecordRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RecordViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // --- save() validation ---

    @Test
    fun `save sets saveError when endTime equals startTime`() {
        val repo = mockk<RecordRepository>(relaxed = true)
        val vm = RecordViewModel(repo)
        vm.setType(RecordType.FEED)
        vm.setStartTime(1000L)
        vm.setEndTime(1000L)
        vm.save()
        testDispatcher.scheduler.advanceUntilIdle()
        val state = vm.state.value
        assertNotNull(state.saveError)
        assertEquals(false, state.isSaving)
    }

    @Test
    fun `save sets saveError when endTime before startTime`() {
        val repo = mockk<RecordRepository>(relaxed = true)
        val vm = RecordViewModel(repo)
        vm.setType(RecordType.FEED)
        vm.setStartTime(2000L)
        vm.setEndTime(1000L)
        vm.save()
        testDispatcher.scheduler.advanceUntilIdle()
        val state = vm.state.value
        assertNotNull(state.saveError)
        assertEquals(false, state.isSaving)
    }

    @Test
    fun `save proceeds when endTime is null`() {
        val repo = mockk<RecordRepository>(relaxed = true)
        val vm = RecordViewModel(repo)
        vm.setType(RecordType.FEED)
        vm.setStartTime(1000L)
        vm.save()
        testDispatcher.scheduler.advanceUntilIdle()
        val state = vm.state.value
        assertNull(state.saveError)
    }

    // --- save() catch block ---

    @Test
    fun `save catches repository exception and sets saveError`() {
        val repo = mockk<RecordRepository> {
            coEvery { insert(any()) } throws RuntimeException("DB failure")
        }
        val vm = RecordViewModel(repo)
        vm.setType(RecordType.FEED)
        vm.save()
        testDispatcher.scheduler.advanceUntilIdle()
        val state = vm.state.value
        assertNotNull(state.saveError)
        assertTrue(state.saveError!!.contains("DB failure"))
        assertEquals(false, state.isSaving)
    }

    // --- SLEEP type auto-sync ---

    @Test
    fun `setEndTime for SLEEP recalculates amount`() {
        val repo = mockk<RecordRepository>(relaxed = true)
        val vm = RecordViewModel(repo)
        vm.setType(RecordType.SLEEP)
        vm.setStartTime(0L)
        vm.setEndTime(3600000L)
        assertEquals("1", vm.state.value.amount)
    }

    @Test
    fun `setAmount for SLEEP with positive hours syncs endTime`() {
        val repo = mockk<RecordRepository>(relaxed = true)
        val vm = RecordViewModel(repo)
        vm.setType(RecordType.SLEEP)
        vm.setStartTime(0L)
        vm.setAmount("2.5")
        assertEquals(9000000L, vm.state.value.endTime)
    }

    @Test
    fun `setStartTime for SLEEP with amount syncs endTime`() {
        val repo = mockk<RecordRepository>(relaxed = true)
        val vm = RecordViewModel(repo)
        vm.setType(RecordType.SLEEP)
        vm.setStartTime(0L)
        vm.setAmount("1")
        vm.setStartTime(3600000L)
        assertEquals(7200000L, vm.state.value.endTime)
    }

    @Test
    fun `setStartTime for non-SLEEP passes through unchanged`() {
        val repo = mockk<RecordRepository>(relaxed = true)
        val vm = RecordViewModel(repo)
        vm.setType(RecordType.FEED)
        vm.setStartTime(1000L)
        vm.setStartTime(2000L)
        assertNull(vm.state.value.endTime)
        assertEquals(2000L, vm.state.value.startTime)
    }

    @Test
    fun `setAmount for SLEEP with zero does not change endTime`() {
        val repo = mockk<RecordRepository>(relaxed = true)
        val vm = RecordViewModel(repo)
        vm.setType(RecordType.SLEEP)
        vm.setStartTime(1000L)
        vm.setEndTime(2000L)
        vm.setAmount("0")
        assertEquals(2000L, vm.state.value.endTime)
    }

    // --- delete() failure path ---

    @Test
    fun `delete catches exception and sets saveError`() {
        val existing = BabyCareRecordEntity(
            id = "test-id",
            type = "FEED",
            startTime = 1000L,
            createdAt = 1000L,
            updatedAt = 1000L
        )
        val repo = mockk<RecordRepository> {
            coEvery { getById("test-id") } returns existing
            coEvery { delete(any()) } throws RuntimeException("Delete failed")
        }
        val vm = RecordViewModel(repo)
        // Load a record so existingRecordId is set
        vm.loadRecord("test-id")
        testDispatcher.scheduler.advanceUntilIdle()
        vm.delete()
        testDispatcher.scheduler.advanceUntilIdle()
        val state = vm.state.value
        assertNotNull(state.saveError)
        assertTrue(state.saveError!!.contains("Delete failed"))
    }
}
