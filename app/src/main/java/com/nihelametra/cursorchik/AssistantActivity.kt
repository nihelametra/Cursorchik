package com.nihelametra.cursorchik

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.nihelametra.cursorchik.service.ServiceSignals

class AssistantActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null && intent.action == Intent.ACTION_ASSIST &&
            getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_ASSISTANT)
        ) {
            if (ServiceSignals.serviceEnabled.value) {
                ServiceSignals.assistantRequests.tryEmit(Unit)
            } else {
                Toast.makeText(this, R.string.first_turn_on_the_service, Toast.LENGTH_SHORT).show()
            }
        }
        finish()
    }
}
