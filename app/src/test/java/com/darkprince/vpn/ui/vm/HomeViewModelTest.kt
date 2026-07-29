package com.darkprince.vpn.ui.vm

import app.cash.turbine.test
import com.darkprince.vpn.data.repo.SubscriptionRepository
import com.darkprince.vpn.data.repo.AuthRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val subscriptionRepo = mockk<SubscriptionRepository>()
    private val authRepo = mockk<AuthRepository>()
    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is loading`() = runTest {
        coEvery { subscriptionRepo.getSubscription() } returns null
        coEvery { authRepo.isLoggedIn() } returns true

        viewModel = HomeViewModel(subscriptionRepo, authRepo)

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.loading).isTrue()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `load servers successfully`() = runTest {
        val servers = listOf(
            ProxyProfile(protocol = "vless", name = "Server1", host = "s1.com", port = 443, uuid = "u1"),
            ProxyProfile(protocol = "trojan", name = "Server2", host = "s2.com", port = 443, password = "p")
        )
        coEvery { subscriptionRepo.getServers() } returns servers
        coEvery { authRepo.isLoggedIn() } returns true

        viewModel = HomeViewModel(subscriptionRepo, authRepo)
        viewModel.loadServers()

        viewModel.uiState.test {
            skipItems(1) // пропускаем loading
            val state = awaitItem()
            assertThat(state.loading).isFalse()
            assertThat(state.servers).hasSize(2)
            assertThat(state.servers[0].name).isEqualTo("Server1")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `load servers shows error on failure`() = runTest {
        coEvery { subscriptionRepo.getServers() } throws Exception("Network error")
        coEvery { authRepo.isLoggedIn() } returns true

        viewModel = HomeViewModel(subscriptionRepo, authRepo)
        viewModel.loadServers()

        viewModel.uiState.test {
            skipItems(1)
            val state = awaitItem()
            assertThat(state.error).isEqualTo("Network error")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `select server updates state`() = runTest {
        coEvery { subscriptionRepo.getServers() } returns listOf(
            ProxyProfile(protocol = "vless", name = "S1", host = "s1.com", port = 443, uuid = "u1"),
            ProxyProfile(protocol = "vless", name = "S2", host = "s2.com", port = 443, uuid = "u2")
        )
        coEvery { authRepo.isLoggedIn() } returns true

        viewModel = HomeViewModel(subscriptionRepo, authRepo)
        viewModel.loadServers()
        viewModel.selectServer(1)

        viewModel.uiState.test {
            skipItems(2) // loading + loaded
            val state = awaitItem()
            assertThat(state.selectedServer).isEqualTo(1)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `ping servers updates ping map`() = runTest {
        val servers = listOf(
            ProxyProfile(protocol = "vless", name = "S1", host = "s1.com", port = 443, uuid = "u1")
        )
        coEvery { subscriptionRepo.getServers() } returns servers
        coEvery { authRepo.isLoggedIn() } returns true
        coEvery { subscriptionRepo.pingServer(any()) } returns 42L

        viewModel = HomeViewModel(subscriptionRepo, authRepo)
        viewModel.loadServers()
        viewModel.pingAllServers()

        viewModel.uiState.test {
            skipItems(2)
            val state = awaitItem()
            assertThat(state.pings).isNotEmpty()
            assertThat(state.pings[0]).isEqualTo(42L)
            cancelAndIgnoreRemainingEvents()
        }
    }
}