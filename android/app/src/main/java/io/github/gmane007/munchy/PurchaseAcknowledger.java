package io.github.gmane007.munchy;

import android.content.Context;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.QueryPurchasesParams;

/**
 * Google Play refunds a purchase that is not acknowledged within 3 days. The web game has no
 * server, so the app acknowledges the one-time "unlock" purchase itself: whenever the game talks
 * to Play Billing, this looks for purchases that are paid but not yet acknowledged and
 * acknowledges them.
 */
final class PurchaseAcknowledger {
    private PurchaseAcknowledger() {}

    static void run(Context context) {
        final BillingClient client = BillingClient.newBuilder(context.getApplicationContext())
                .setListener((result, purchases) -> { })
                .enablePendingPurchases(PendingPurchasesParams.newBuilder()
                        .enableOneTimeProducts().build())
                .build();
        client.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult setup) {
                if (setup.getResponseCode() != BillingClient.BillingResponseCode.OK) {
                    client.endConnection();
                    return;
                }
                client.queryPurchasesAsync(QueryPurchasesParams.newBuilder()
                        .setProductType(BillingClient.ProductType.INAPP).build(),
                        (result, purchases) -> {
                            if (purchases != null) {
                                for (Purchase p : purchases) {
                                    if (p.getPurchaseState() == Purchase.PurchaseState.PURCHASED
                                            && !p.isAcknowledged()) {
                                        client.acknowledgePurchase(AcknowledgePurchaseParams
                                                .newBuilder()
                                                .setPurchaseToken(p.getPurchaseToken()).build(),
                                                r -> { });
                                    }
                                }
                            }
                        });
            }

            @Override
            public void onBillingServiceDisconnected() { }
        });
    }
}
