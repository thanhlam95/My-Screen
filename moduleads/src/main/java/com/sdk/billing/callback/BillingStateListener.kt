package com.sdk.billing.callback

interface BillingStateListener {
    fun onProductPurchased(productId: String?, transactionDetails: String?)
    fun displayErrorMessage(errorMsg: String?)
    fun onUserCancelBilling()
    fun onUpdateFinished()
}
