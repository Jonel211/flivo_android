package com.flivo.android

import android.content.Context
import com.flivo.core.data.DebtsStore
import com.flivo.core.data.NotificationsBadgeStore
import com.flivo.core.data.PaymentsStore
import com.flivo.core.data.ProfileStore
import com.flivo.core.network.ApiClient
import com.flivo.core.network.AuthService
import com.flivo.core.network.DebtsService
import com.flivo.core.network.PaymentService
import com.flivo.core.network.ProfileService
import com.flivo.core.network.SessionStorage
import com.flivo.core.network.StoreLinkService
import com.flivo.core.network.SummaryService

class AppContainer(context: Context) {
    val sessionStorage = SessionStorage(context)
    val apiClient = ApiClient(sessionStorage)

    val authService = AuthService(apiClient)
    val summaryService = SummaryService(apiClient)
    val debtsService = DebtsService(apiClient)
    val paymentService = PaymentService(apiClient)
    val profileService = ProfileService(apiClient)
    val storeLinkService = StoreLinkService(apiClient)

    val profileStore = ProfileStore(context, sessionStorage, profileService)
    val debtsStore = DebtsStore(debtsService, summaryService)
    val paymentsStore = PaymentsStore(paymentService)
    val badgeStore = NotificationsBadgeStore(context, sessionStorage, debtsService)
}
