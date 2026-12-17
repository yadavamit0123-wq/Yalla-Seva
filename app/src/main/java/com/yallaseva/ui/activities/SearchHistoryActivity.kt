package com.yallaseva.ui.activities

import android.os.Bundle
import com.yallaseva.databinding.ActivitySearchHistoryBinding
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.ProviderSearchApi

class SearchHistoryActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivitySearchHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.tvHistoryBack.setOnClickListener { finish() }
        val token = SharedPreferencesHelper.getInstance(this).getString("KeyToken", "")
        ProviderSearchApi.history(this, token) { res ->
            val data = res?.data
            val text = StringBuilder()
            text.append("Searches\n")
            val searches = data?.searches ?: arrayListOf()
            if (searches.isEmpty()) text.append("No search yet\n")
            searches.forEach { row ->
                text.append("\n")
                text.append(row.createdAt ?: "")
                text.append("\n")
                text.append(row.categoryName ?: "Service")
                text.append(" · ")
                text.append(row.chargeType ?: "first")
                text.append(" · ")
                text.append(if (row.area.isNullOrBlank()) "Saved location" else row.area)
                text.append(" · ₹")
                text.append(row.charge ?: 0)
                text.append("\n")
                row.providers?.forEach { provider ->
                    text.append(provider.name ?: "Provider")
                    text.append("  ")
                    text.append(provider.mobile ?: "")
                    text.append("\n")
                }
            }
            text.append("\nCalls\n")
            val contacts = data?.contacts ?: arrayListOf()
            if (contacts.isEmpty()) text.append("No call yet\n")
            contacts.forEach { row ->
                text.append("\n")
                text.append(row.createdAt ?: "")
                text.append("\n")
                text.append(row.providerName ?: "Provider")
                text.append("  ")
                text.append(row.mobile ?: "")
                text.append("\nLead ")
                text.append(row.leadId ?: "")
                if (!row.area.isNullOrBlank()) {
                    text.append("\n")
                    text.append(row.area)
                }
                text.append("\n")
            }
            binding.tvHistory.text = text.toString()
        }
    }
}
