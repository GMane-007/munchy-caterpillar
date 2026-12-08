package io.github.gmane007.munchy;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.browser.trusted.TrustedWebActivityCallbackRemote;

import com.google.androidbrowserhelper.playbilling.digitalgoods.DigitalGoodsRequestHandler;
import com.google.androidbrowserhelper.trusted.ExtraCommandHandler;

public class DelegationService extends
        com.google.androidbrowserhelper.trusted.DelegationService {
    @Override
    public void onCreate() {
        super.onCreate();
        final DigitalGoodsRequestHandler billing =
                new DigitalGoodsRequestHandler(getApplicationContext());
        // Pass every Digital Goods call to Play Billing as usual. When the game lists purchases
        // (it does this at start-up and straight after a purchase), also acknowledge any new
        // purchase so Google Play does not refund it.
        registerExtraCommandHandler(new ExtraCommandHandler() {
            @NonNull
            @Override
            public Bundle handleExtraCommand(Context context, String commandName, Bundle args,
                    @Nullable TrustedWebActivityCallbackRemote callback) {
                if ("listPurchases".equals(commandName)) {
                    PurchaseAcknowledger.run(context);
                }
                return billing.handleExtraCommand(context, commandName, args, callback);
            }
        });
    }
}
