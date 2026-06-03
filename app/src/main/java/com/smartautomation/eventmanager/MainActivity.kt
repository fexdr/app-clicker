package com.smartautomation.eventmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.smartautomation.eventmanager.data.SampleDataSeeder
import com.smartautomation.eventmanager.data.repository.SessionRepository
import com.smartautomation.eventmanager.domain.engine.WorkflowEngine
import com.smartautomation.eventmanager.domain.model.SessionState
import com.smartautomation.eventmanager.service.AutomationForegroundService
import com.smartautomation.eventmanager.ui.navigation.AppNavHost
import com.smartautomation.eventmanager.ui.theme.SmartAutomationTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var sampleDataSeeder: SampleDataSeeder
    @Inject lateinit var sessionRepository: SessionRepository
    @Inject lateinit var workflowEngine: WorkflowEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            sampleDataSeeder.seedIfEmpty()
            recoverSessionIfNeeded()
        }
        setContent {
            SmartAutomationTheme {
                AppNavHost()
            }
        }
    }

    private suspend fun recoverSessionIfNeeded() {
        val saved = sessionRepository.observeSession().first()
        if (saved.state == SessionState.RUNNING || saved.state == SessionState.PAUSED) {
            AutomationForegroundService.start(this)
        }
    }
}
