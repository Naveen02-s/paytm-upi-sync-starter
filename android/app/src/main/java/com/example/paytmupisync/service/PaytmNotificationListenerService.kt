package com.example.paytmupisync.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.paytmupisync.PaytmUpiSyncApp
import com.example.paytmupisync.data.remote.AppConfig
import com.example.paytmupisync.util.NotificationParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PaytmNotificationListenerService : NotificationListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val packageName = sbn?.packageName ?: return
        if (packageName != AppConfig.PAYTM_PACKAGE) return

        val extras = sbn.notification.extras
        val title = extras.getString("android.title")
        val text = extras.getCharSequence("android.text")?.toString()
        val payment = NotificationParser.parse(title, text) ?: return

        val container = (application as PaytmUpiSyncApp).appContainer
        if (container.sessionManager.getToken().isNullOrBlank()) return
        if (!container.sessionManager.isNotificationCollectionEnabled()) return

        serviceScope.launch {
            container.transactionRepository.ingestPayment(payment)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
