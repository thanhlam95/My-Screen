package com.sdk.billing

class PurchaseItem {
    var idPurchase: String
    var idPromotion: String? = null
    var typePurchase: Int

    constructor(itemId: String, type: Int) {
        this.idPurchase = itemId
        this.typePurchase = type
    }

    constructor(itemId: String, trialId: String?, type: Int) {
        this.idPurchase = itemId
        this.idPromotion = trialId
        this.typePurchase = type
    }
}
