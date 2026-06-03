package com.smartautomation.eventmanager.game

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityNodeInfo
import com.smartautomation.eventmanager.automation.AutomationAccessibilityService
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun launchApp(packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return true
    }

    /**
     * Restart pattern: returns to home then relaunches. Force-stop requires system permission on modern Android.
     */
    fun restartApp(packageName: String): Boolean {
        val home = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(home)
        Thread.sleep(400)
        return launchApp(packageName)
    }

    fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
}

interface PopupDetector {
    fun onWindowEvent(root: AccessibilityNodeInfo?)
    fun findDismissTargets(root: AccessibilityNodeInfo?): List<AccessibilityNodeInfo>
}

class PopupDetectorImpl : PopupDetector {
    private val dismissKeywords = listOf("close", "dismiss", "ok", "cancel", "skip")

    override fun onWindowEvent(root: AccessibilityNodeInfo?) = Unit

    override fun findDismissTargets(root: AccessibilityNodeInfo?): List<AccessibilityNodeInfo> {
        if (root == null) return emptyList()
        val results = mutableListOf<AccessibilityNodeInfo>()
        traverse(root, results)
        return results
    }

    private fun traverse(node: AccessibilityNodeInfo, out: MutableList<AccessibilityNodeInfo>) {
        val text = (node.text?.toString() ?: node.contentDescription?.toString() ?: "")
            .lowercase()
        if (node.isClickable && dismissKeywords.any { text.contains(it) }) {
            out.add(node)
        }
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { traverse(it, out) }
        }
    }
}

class PopupCloser @Inject constructor() {
    /**
     * MVP stub: performs click on first dismiss target when accessibility service is active.
     */
    fun closePopups(): Boolean {
        val service = AutomationAccessibilityService.instance ?: return false
        val targets = service.scanPopups()
        val target = targets.firstOrNull() ?: return false
        return target.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }
}
