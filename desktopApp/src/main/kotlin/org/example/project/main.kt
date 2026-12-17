package org.example.project

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.extensions.compose.lifecycle.LifecycleController
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import io.github.vinceglb.filekit.FileKit
import javax.swing.SwingUtilities
import org.example.project.component.RootComponentImpl

fun main() {
    // Инициализация FileKit ДО создания корневого компонента:
    // appId определяет папку данных приложения на десктопе
    FileKit.init(appId = "KotlinProject")

    val lifecycle = LifecycleRegistry()
    val rootComponent = runOnUiThread {
        RootComponentImpl(
            platform = JVMPlatform(),
            componentContext = DefaultComponentContext(lifecycle = lifecycle),
        )
    }
    application {
        val windowState = rememberWindowState()
        LifecycleController(lifecycle, windowState)
        Window(
            state = windowState,
            onCloseRequest = ::exitApplication,
            title = "ВГТУ Инфо",
        ) {
            App(rootComponent)
        }
    }
}

fun <T> runOnUiThread(block: () -> T): T {
    if (SwingUtilities.isEventDispatchThread()) return block()
    var result: T? = null
    var error: Throwable? = null
    SwingUtilities.invokeAndWait {
        try { result = block() } catch (t: Throwable) { error = t }
    }
    error?.let { throw it }
    @Suppress("UNCHECKED_CAST")
    return result as T
}