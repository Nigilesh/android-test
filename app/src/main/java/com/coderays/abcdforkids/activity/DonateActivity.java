package com.coderays.abcdforkids.activity;

import static com.coderays.abcdforkids.utils.CommonUtilities.APP_DONATION;

import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.preference.PreferenceManager;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.coderays.abcdforkids.R;
import com.coderays.abcdforkids.donate.Security;
import com.coderays.abcdforkids.utils.AppDetails;
import com.coderays.abcdforkids.utils.NetworkUtil;
import com.coderays.abcdforkids.utils.SingleTonNetworkRequest;
import com.google.common.collect.ImmutableList;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DonateActivity extends AppCompatActivity {

    private static final String[] SKU_CONSUMABLE = {"remove_ads"};
    List<ProductDetails> skuDetailsArray;
    private BillingClient mBillingClient;

    private boolean isNetworkAvailable = false;

    public void HideStatusBar() {
        // this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        View decorView = this.getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN;
        decorView.setSystemUiVisibility(uiOptions);
    }

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        HideStatusBar();
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.buypro_layout);


        if (mBillingClient == null) {
            mBillingClient = BillingClient.newBuilder(this).setListener(purchasesUpdatedListener).enablePendingPurchases().build();
            mBillingClient.startConnection(billingClientStateListener);
        }

        TextView close_dialog = findViewById(R.id.close_dialog);
        close_dialog.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        Button removeAds = findViewById(R.id.removeAds);

        removeAds.setOnClickListener(v -> {

            isNetworkAvailable = NetworkUtil.getConnectivityStatusString(this).equalsIgnoreCase("ONLINE");

            if (isNetworkAvailable) {
                PayAmount();
            } else {
                Toast.makeText(this, "No Internet Connection", Toast.LENGTH_SHORT).show();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, onBackPressedCallback);


    }

    OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            DonateActivity.this.finish();
        }
    };

    BillingClientStateListener billingClientStateListener = new BillingClientStateListener() {

        @Override
        public void onBillingSetupFinished(BillingResult billingResult) {

            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                if (mBillingClient != null) {
                    // The billing client is ready. You can query purchases here.
                    //   Log.e("onBillingSetupFinished","querySkuDetailsAsync");
                    GetInAppItemsDetails();

                }

            }

        }

        @Override
        public void onBillingServiceDisconnected() {

        }
    };

    public void GetInAppItemsDetails() {
        List<String> skuList = new ArrayList<>();
        skuList.add(SKU_CONSUMABLE[0]);


        ArrayList<QueryProductDetailsParams.Product> productList = new ArrayList<>();
        for (String sku : skuList) {
            productList.add(QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(sku)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build());
        }

        QueryProductDetailsParams queryProductDetailsParams =
                QueryProductDetailsParams.newBuilder()
                        .setProductList(productList)
                        .build();

        mBillingClient.queryProductDetailsAsync(queryProductDetailsParams, (billingResult, skuDetailsList) -> {

            //  Log.e("querySkuDetailsAsync","querySkuDetailsAsync");
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && skuDetailsList != null) {
                skuDetailsArray = skuDetailsList;
                JSONArray purchaseDetailArray = new JSONArray();
                int index = 0;
                for (ProductDetails skuDetails : skuDetailsList) {
                    JSONObject purchaseDetails = new JSONObject();
                    try {

                        purchaseDetails.put("productId", skuDetails.getProductId());
                        purchaseDetails.put("price", Objects.requireNonNull(skuDetails.getOneTimePurchaseOfferDetails()).getFormattedPrice());
                        purchaseDetails.put("title", skuDetails.getTitle());
                        purchaseDetails.put("description", skuDetails.getDescription());
                        purchaseDetails.put("type", skuDetails.getProductType());
                        purchaseDetails.put("priceCurrencyCode", skuDetails.getOneTimePurchaseOfferDetails().getPriceCurrencyCode());
                        purchaseDetailArray.put(index, purchaseDetails);
                        //  Log.e("purchase",String.valueOf(purchaseDetailArray));
                        index++;
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
                if (purchaseDetailArray.length() != 0) {
                    Bundle bundle = new Bundle();
                    bundle.putString("inAppDetails", purchaseDetailArray.toString());
                }
            }
        });
    }

    PurchasesUpdatedListener purchasesUpdatedListener = (billingResult, purchases) -> {

//            System.out.println("PURCHASE_DETAILS " + responseCode);
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {//OK = 0;

            for (Purchase p : purchases) {
                acknowledgePurchase(p);
            }

        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {//ITEM_ALREADY_OWNED = 7;
            PaymentRestoreDialog();
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.ITEM_NOT_OWNED) {//ITEM_NOT_OWNED = 8;
            PaymentFailed();
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.BILLING_UNAVAILABLE) {//BILLING_UNAVAILABLE = 3;
            PaymentFailed();
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.ITEM_UNAVAILABLE) {//ITEM_UNAVAILABLE = 4;
            PaymentFailed();
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {//USER_CANCELED = 1;
            PaymentFailed();
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.ERROR) {// ERROR = 6;
            PaymentFailed();
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.DEVELOPER_ERROR) {//DEVELOPER_ERROR = 5;
            PaymentFailed();
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED) {//FEATURE_NOT_SUPPORTED = -2;
            PaymentFailed();
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.SERVICE_DISCONNECTED) {//SERVICE_DISCONNECTED = -1;
            PaymentFailed();
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE) {//SERVICE_UNAVAILABLE = 2;
            PaymentFailed();
        }
    };

    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == android.R.id.home) {
            this.finish();
        }
        return (super.onOptionsItemSelected(menuItem));
    }

    public void PayAmount() {

        if (mBillingClient.isReady()) {
            LaunchBillingActivityByPrice();
        } else {
            Toast.makeText(this, getResources().getString(R.string.try_again), Toast.LENGTH_SHORT).show();
            mBillingClient.startConnection(billingClientStateListener);
        }
    }

    public void LaunchBillingActivityByPrice() {
        if (skuDetailsArray != null) {
            //private ProgressBar purchaseProgress;
            String packName = SKU_CONSUMABLE[0];
            LaunchBillingActivity(skuDetailsArray.get(0));
        }
    }

    private void LaunchBillingActivity(ProductDetails productId) {

        // Toast.makeText(getApplicationContext(), String.valueOf(productIndex + " " + productId), Toast.LENGTH_SHORT).show();

        BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder().setProductDetailsParamsList(ImmutableList.of(BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productId)
                .build())).build();

        mBillingClient.launchBillingFlow(this, billingFlowParams);

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBillingClient != null) {
            mBillingClient.endConnection();
            mBillingClient = null;
            purchasesUpdatedListener = null;
            billingClientStateListener = null;
        }
    }

    private void postDonatedDetails() {

        final SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(DonateActivity.this);

        //Log.e("URL ",URL);
        StringRequest stringRequest = new StringRequest(Request.Method.POST, APP_DONATION,

                response -> {
                    if (response != null) {

                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            if (jsonObject.getString("status").equalsIgnoreCase("S")) {
                                preferences.edit().putBoolean("POST_DONATION_TO_SERVER", true).apply();
                            } else {
                                preferences.edit().putBoolean("POST_DONATION_TO_SERVER", false).apply();
                            }
                        } catch (Exception e) {
                            preferences.edit().putBoolean("POST_DONATION_TO_SERVER", false).apply();
                            e.printStackTrace();
                        }
                    } else {
                        preferences.edit().putBoolean("POST_DONATION_TO_SERVER", false).apply();
                    }

                }, error -> preferences.edit().putBoolean("POST_DONATION_TO_SERVER", false).apply()) {

            @Override
            protected Map<String, String> getParams() {
                AppDetails appDetails = new AppDetails(DonateActivity.this);
                Map<String, String> params = new HashMap<>();
                params.put("appDetails", appDetails.getAppDetails());
                params.put("purchaseDetails", appDetails.getAppDonationDetails());
                params.put("productDetails", appDetails.getAppDonatedPId());
                params.put("rePost", preferences.getBoolean("CAN_REPOST_DONATION", false) ? "Y" : "N");
                return params;
            }

        };

        SingleTonNetworkRequest.getInstance(this).addToRequestQueue(stringRequest, "DONATION");
    }

    public void PaymentFailed() {
        if (!isFinishing()) {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);

            alertDialog.setIcon(R.mipmap.ic_launcher);
            // Setting Dialog Title
            alertDialog.setTitle("ABCD for Kids - Cartoon Pack");

            // Setting Dialog Message
            alertDialog.setMessage("Payment process has been cancelled, Make payment to Remove Ads from the Application");

            alertDialog.setPositiveButton("OK", (dialog, id) -> onBackPressed());

            AlertDialog aDialog = alertDialog.create();
            aDialog.show();
            Button pbutton = aDialog.getButton(DialogInterface.BUTTON_POSITIVE);
            pbutton.setTextColor(ContextCompat.getColor(DonateActivity.this, R.color.colorPrimaryDark));
            Button nbutton = aDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
            nbutton.setTextColor(ContextCompat.getColor(DonateActivity.this, R.color.colorPrimaryDark));
        }
    }

    public void PaymentSuccessDialog() {
        if (!isFinishing()) {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(DonateActivity.this);
            // Setting Dialog Title
            alertDialog.setIcon(R.mipmap.ic_launcher);
            alertDialog.setTitle("ABCD for Kids - Cartoon Pack");
            // Setting Dialog Message
            alertDialog.setMessage("Thanks for purchasing");
            // Setting Icon to Dialog
            alertDialog.setPositiveButton("OK", (dialog, id) -> {
                dialog.dismiss();
                setResult(RESULT_OK);
                getOnBackPressedDispatcher().onBackPressed();
            });

            AlertDialog aDialog = alertDialog.create();
            // Showing Alert Message
            aDialog.show();
            Button pbutton = aDialog.getButton(DialogInterface.BUTTON_POSITIVE);
            pbutton.setTextColor(ContextCompat.getColor(DonateActivity.this, R.color.colorPrimaryDark));
            Button nbutton = aDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
            nbutton.setTextColor(ContextCompat.getColor(DonateActivity.this, R.color.colorPrimaryDark));
        }
    }

    public void PaymentRestoreDialog() {

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(DonateActivity.this);
        preferences.edit().putBoolean("IS_PREMIUM", true).apply();

        if (!isFinishing()) {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(DonateActivity.this);
            alertDialog.setTitle("ABCD for kids - Cartoon Pack"); // set title
            alertDialog.setIcon(R.mipmap.ic_launcher);

            // set dialog message
            alertDialog.setMessage("Your previous purchase has been restored successfully!")
                    .setCancelable(false)
                    .setPositiveButton("OK", (dialog, id) -> {
                        // if this button is clicked, close
                        // current activity
                        dialog.dismiss();
                        setResult(RESULT_OK);
                        getOnBackPressedDispatcher().onBackPressed();
                    });
            AlertDialog aDialog = alertDialog.create();
            aDialog.show();
            Button pbutton = aDialog.getButton(DialogInterface.BUTTON_POSITIVE);
            pbutton.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
            Button nbutton = aDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
            nbutton.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
        }
    }

    private boolean isSignatureValid(Purchase purchase) {

        return Security.verifyPurchase(Security.BASE_64_ENCODED_PUBLIC_KEY, purchase.getOriginalJson(), purchase.getSignature());
    }

    public void acknowledgePurchase(final Purchase purchaseDetails) {
        if (purchaseDetails.getPurchaseState() == Purchase.PurchaseState.PURCHASED && isSignatureValid(purchaseDetails)) {
            //This is for Consumable product
            AcknowledgePurchaseParams acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchaseDetails.getPurchaseToken())
                    .build();
            mBillingClient.acknowledgePurchase(acknowledgePurchaseParams, billingResult -> {

                if (billingResult != null) {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {

                        if (purchaseDetails != null) {
                            try {

                                SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(DonateActivity.this);
                                try {

                                    if (purchaseDetails != null) {

                                        JSONArray purchaseDetailsArray = new JSONArray();
                                        purchaseDetailsArray.put(0, new JSONObject(purchaseDetails.getOriginalJson()));
                                        JSONArray productsDetailsArray = new JSONArray();
                                        productsDetailsArray.put(0, purchaseDetails.getSkus());
                                        preferences.edit().putBoolean("CAN_REPOST_DONATION", false).apply();
                                        preferences.edit().putBoolean("IS_PREMIUM", true).apply();
                                        preferences.edit().putString("DONATION_PURCHASED_JSON", purchaseDetailsArray.toString()).apply();
                                        preferences.edit().putString("DONATION_PRODUCT_ID", productsDetailsArray.toString()).apply();
                                        //      ChangeSkuAsConsumable(purchaseDetails.getPurchaseToken());

                                        if (!preferences.getString("appInstallId", "0").equalsIgnoreCase("0")) {
                                            postDonatedDetails();
                                        }
                                    }

                                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                                        @Override
                                        public void run() {
                                            PaymentSuccessDialog();
                                        }
                                    });

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            setResult(RESULT_OK);
                            getOnBackPressedDispatcher().onBackPressed();
                        }

                    } else {
                        setResult(RESULT_OK);
                        getOnBackPressedDispatcher().onBackPressed();
                    }
                } else {
                    setResult(RESULT_OK);
                    getOnBackPressedDispatcher().onBackPressed();
                }


            });

        }
    }

}
