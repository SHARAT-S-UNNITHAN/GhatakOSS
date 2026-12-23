package com.ghatak.terminal.utils

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.ghatak.terminal.backend.TerminalSession
import com.ghatak.terminal.component.ComponentManager
import com.ghatak.terminal.component.config.NeoPreference
import com.ghatak.terminal.component.font.FontComponent
import com.ghatak.terminal.component.session.SessionComponent
import com.ghatak.terminal.component.session.ShellParameter
import com.ghatak.terminal.component.session.XParameter
import com.ghatak.terminal.component.session.XSession
import com.ghatak.terminal.frontend.session.view.TerminalView
import com.ghatak.terminal.frontend.session.view.TerminalViewClient
import com.ghatak.terminal.frontend.session.view.extrakey.ExtraKeysView

object Terminals {
  fun setupTerminalView(terminalView: TerminalView?, terminalViewClient: TerminalViewClient? = null) {
    terminalView?.textSize = NeoPreference.getFontSize();

    val fontComponent = ComponentManager.getComponent<FontComponent>()
    fontComponent.applyFont(terminalView, null, fontComponent.getCurrentFont())

    if (terminalViewClient != null) {
      terminalView?.setTerminalViewClient(terminalViewClient)
    }
  }

  fun setupExtraKeysView(extraKeysView: ExtraKeysView?) {
    val fontComponent = ComponentManager.getComponent<FontComponent>()
    val font = fontComponent.getCurrentFont()
    fontComponent.applyFont(null, extraKeysView, font)
  }

  fun createSession(context: Context, parameter: ShellParameter): TerminalSession {
    val sessionComponent = ComponentManager.getComponent<SessionComponent>()
    return sessionComponent.createSession(context, parameter)
  }

  fun createSession(activity: AppCompatActivity, parameter: XParameter): XSession {
    val sessionComponent = ComponentManager.getComponent<SessionComponent>()
    return sessionComponent.createSession(activity, parameter)
  }

  fun escapeString(s: String?): String {
    if (s == null) {
      return ""
    }

    val builder = StringBuilder()
    val specialChars = "\"\\$`!"
    builder.append('"')
    val length = s.length
    for (i in 0 until length) {
      val c = s[i]
      if (specialChars.indexOf(c) >= 0) {
        builder.append('\\')
      }
      builder.append(c)
    }
    builder.append('"')
    return builder.toString()
  }
}
