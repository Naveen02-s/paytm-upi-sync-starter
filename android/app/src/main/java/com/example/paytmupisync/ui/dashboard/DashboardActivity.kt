package com.example.paytmupisync.ui.dashboard

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.paytmupisync.PaytmUpiSyncApp
import com.example.paytmupisync.data.model.TransactionDto
import com.example.paytmupisync.databinding.ActivityDashboardBinding
import com.example.paytmupisync.ui.auth.AuthActivity
import com.example.paytmupisync.ui.common.TransactionAdapter
import com.example.paytmupisync.ui.privacy.PrivacyPolicyActivity
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding
    private val adapter = TransactionAdapter()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    private val viewModel: DashboardViewModel by viewModels {
        val container = (application as PaytmUpiSyncApp).appContainer
        DashboardViewModelFactory(
            authRepository = container.authRepository,
            transactionRepository = container.transactionRepository,
            sessionManager = container.sessionManager,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.transactionList.layoutManager = LinearLayoutManager(this)
        binding.transactionList.adapter = adapter

        binding.dailyChip.setOnClickListener { viewModel.setRange("daily") }
        binding.monthlyChip.setOnClickListener { viewModel.setRange("monthly") }
        binding.swipeRefreshButton.setOnClickListener { viewModel.refresh() }
        binding.logoutButton.setOnClickListener { viewModel.logout() }
        binding.privacyButton.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }
        binding.deleteAccountButton.setOnClickListener {
            showDeleteAccountDialog()
        }
        binding.notificationAccessButton.setOnClickListener {
            showNotificationDisclosureDialog()
        }

        requestNotificationPermissionIfNeeded()

        viewModel.transactions.observe(this) { transactions ->
            adapter.submitList(transactions)
            binding.emptyText.visibility = if (transactions.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }

        viewModel.summary.observe(this) { summary ->
            binding.totalAmountText.text = "Rs. %.2f".format(summary?.totalAmount ?: 0.0)
            binding.totalCountText.text = "${summary?.totalCount ?: 0} payments"
        }

        viewModel.events.observe(this) { event ->
            when (event) {
                is DashboardEvent.ShowError -> Toast.makeText(this, event.message, Toast.LENGTH_LONG).show()
                is DashboardEvent.ShowTransactionAlert -> showRealtimeNotification(event.transaction)
                DashboardEvent.LoggedOut -> {
                    startActivity(Intent(this, AuthActivity::class.java))
                    finish()
                }
            }
        }

        viewModel.loadInitialData()
    }

    private fun showRealtimeNotification(transaction: TransactionDto) {
        val container = (application as PaytmUpiSyncApp).appContainer
        container.notificationHelper.showPaymentReceived(
            title = "Payment received",
            body = "Rs. %.2f from %s".format(transaction.amount, transaction.senderName),
        )
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun showNotificationDisclosureDialog() {
        AlertDialog.Builder(this)
            .setTitle("Enable payment detection")
            .setMessage(
                "This app reads Paytm payment notifications to detect sender name, amount, transaction reference, and timestamp, then syncs those payment events to your signed-in devices. The app should only be enabled if you want this background detection feature."
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("I understand") { _, _ ->
                val container = (application as PaytmUpiSyncApp).appContainer
                container.sessionManager.setNotificationCollectionEnabled(true)
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
            .show()
    }

    private fun showDeleteAccountDialog() {
        AlertDialog.Builder(this)
            .setTitle("Delete account")
            .setMessage("This deletes your account and synced transaction history from the backend.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                val container = (application as PaytmUpiSyncApp).appContainer
                lifecycleScope.launch {
                    val result = container.authRepository.deleteAccount()
                    if (result.isSuccess) {
                        container.sessionManager.setNotificationCollectionEnabled(false)
                        startActivity(Intent(this@DashboardActivity, AuthActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(
                            this@DashboardActivity,
                            result.exceptionOrNull()?.message ?: "Failed to delete account",
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                }
            }
            .show()
    }
}
