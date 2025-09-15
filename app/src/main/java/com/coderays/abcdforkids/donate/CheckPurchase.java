package com.coderays.abcdforkids.donate;

import static com.coderays.abcdforkids.utils.CommonUtilities.APP_DONATION;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.PreferenceManager;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchaseHistoryRecord;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryPurchaseHistoryParams;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.coderays.abcdforkids.utils.AppDetails;
import com.coderays.abcdforkids.utils.NetworkUtil;
import com.coderays.abcdforkids.utils.SingleTonNetworkRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by crays1 on 22/07/17.
 */

public class CheckPurchase {

    //  static final String TAG = "Hindi for Kids";
    private final Context context;
    private BillingClient mBillingClient;
    private SharedPreferences pref;
    static final String SKU_PREMIUM = "remove_ads";
    private RestorePurchaseListener restorePurchaseListener = null;


    public CheckPurchase(Context ctx) {
        context = ctx;
    }

    public void InitPurchaseValidation() {
        //   Log.e("purchase","initpurchase validation");
        pref = PreferenceManager.getDefaultSharedPreferences(context);
        long lastPurchaseValidatedTime = pref.getLong("LAST_PURCHASE_VALIDATED_TIME", 0);
        if (lastPurchaseValidatedTime == 0) {
            pref.edit().putLong("LAST_PURCHASE_VALIDATED_TIME", System.currentTimeMillis()).apply();
        }
        long MinsCheckBefore = System.currentTimeMillis() - lastPurchaseValidatedTime;

        if (MinsCheckBefore >= 3600000 * 24 * 3) {  //3600000-->1 hour in millisecond 24-->hour 3-->days

            mBillingClient = BillingClient.newBuilder(context).setListener((billingResult, list) -> {

            }).enablePendingPurchases().build();
            mBillingClient.startConnection(billingClientStateListener);

        }
    }

    public void ValidatePurchase() {

        if (mBillingClient != null) {

            QueryPurchaseHistoryParams queryPurchaseHistoryParams =
                    QueryPurchaseHistoryParams.newBuilder()
                            .setProductType(BillingClient.ProductType.INAPP)
                            .build();

            mBillingClient.queryPurchaseHistoryAsync(queryPurchaseHistoryParams, (billingResult, skuDetailsList) -> {

                if (skuDetailsList != null && !skuDetailsList.isEmpty()) {
                    int productIndex = 0;
                    int purchaseIndex = 0;
                    JSONArray purchaseDetailsArray = new JSONArray();
                    JSONArray productsDetailsArray = new JSONArray();

                    if (!pref.getBoolean("IS_DONATED", false)) {
                        //  Log.e("purchaseDetailsArray",purchaseDetailsArray.toString());
                        pref.edit().putBoolean("CAN_REPOST_DONATION", true).apply();
                        pref.edit().putBoolean("POST_DONATION_TO_SERVER", false).apply();
                    }

                    //billing library updating 4.0 to change the getsku() to getskus()
                    for (PurchaseHistoryRecord purchase : skuDetailsList) {

                        try {
                            purchaseDetailsArray.put(purchaseIndex, new JSONObject(purchase.getOriginalJson()));
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        for (String sku : purchase.getProducts()) {
                            if (sku.equalsIgnoreCase(SKU_PREMIUM)) {
                                pref.edit().putBoolean("IS_PREMIUM", true).apply();
                            } else {
                                pref.edit().putBoolean("IS_DONATED", true).apply();
                            }
                            try {
                                productsDetailsArray.put(productIndex, sku);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            productIndex++;
                        }

                        purchaseIndex++;
                    }

                    pref.edit().putString("DONATION_PURCHASED_JSON", purchaseDetailsArray.toString()).apply();
                    pref.edit().putString("DONATION_PRODUCT_ID", productsDetailsArray.toString()).apply();
                    if (restorePurchaseListener != null) {
                        restorePurchaseListener.RestorePurchaseSuccess();
                    }
                } else {
                    restorePurchaseListener.restoreNoItemAvailable();
                }


                if (pref.getBoolean("IS_DONATED", false) && !pref.getBoolean("POST_DONATION_TO_SERVER", false)) {
                    String NetworkStatus = NetworkUtil.getConnectivityStatusString(context.getApplicationContext());
                    if (NetworkStatus.equalsIgnoreCase("ONLINE")) {
                        //  Log.e("postDonatedDetails","postDonatedDetails");
                        if (!pref.getString("appInstallId", "0").equalsIgnoreCase("0")) {
                            postDonatedDetails();
                        }
                    }
                }
                pref.edit().putLong("LAST_PURCHASE_CHECKED_DATE", System.currentTimeMillis()).apply();

            });
        }

    }

    private BillingClientStateListener billingClientStateListener = new BillingClientStateListener() {
        @Override
        public void onBillingSetupFinished(BillingResult billingResult) {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
//                System.out.println("RESPONSE_CODE " + responseCode);
                if (mBillingClient != null) {
                    // The billing client is ready. You can query purchases here.
                    ValidatePurchase();
                }
            }
        }

        @Override
        public void onBillingServiceDisconnected() {

        }
    };

    public void ClearPurchaseListener() {
        if (mBillingClient != null) {
            mBillingClient.endConnection();
            mBillingClient = null;
            billingClientStateListener = null;
        }
    }

    void complain(String message) {
        //   Log.e(TAG, "**** TrivialDrive Error: " + message);

    }

    private void postDonatedDetails() {


        //Log.e("URL ",URL);
        StringRequest stringRequest = new StringRequest(Request.Method.POST, APP_DONATION,

                response -> {
                    if (response != null) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            if (jsonObject.getString("status").equalsIgnoreCase("S")) {
                                pref.edit().putBoolean("POST_DONATION_TO_SERVER", true).apply();
                            } else {
                                pref.edit().putBoolean("POST_DONATION_TO_SERVER", false).apply();
                            }
                        } catch (Exception e) {
                            pref.edit().putBoolean("POST_DONATION_TO_SERVER", false).apply();
                            e.printStackTrace();
                        }
                    } else {
                        pref.edit().putBoolean("POST_DONATION_TO_SERVER", false).apply();
                    }

                }, error -> pref.edit().putBoolean("POST_DONATION_TO_SERVER", false).apply()) {

            @Override
            protected Map<String, String> getParams() {
                AppDetails appDetails = new AppDetails(context);
                Map<String, String> params = new HashMap<>();
                params.put("appDetails", appDetails.getAppDetails());
                params.put("purchaseDetails", appDetails.getAppDonationDetails());
                params.put("productDetails", appDetails.getAppDonatedPId());
                params.put("rePost", pref.getBoolean("CAN_REPOST_DONATION", false) ? "Y" : "N");
                return params;

            }

        };

        SingleTonNetworkRequest.getInstance(context).addToRequestQueue(stringRequest, "DONATION");
    }

    public void RestorePurchaseListener(RestorePurchaseListener listener) {
        this.restorePurchaseListener = listener;

    }

    public void restorePurchaseValidation() {
        pref = PreferenceManager.getDefaultSharedPreferences(context);
        mBillingClient = BillingClient.newBuilder(context).setListener((billingResult, list) -> {
        }).enablePendingPurchases().build();
        mBillingClient.startConnection(billingClientStateListener);
    }

}