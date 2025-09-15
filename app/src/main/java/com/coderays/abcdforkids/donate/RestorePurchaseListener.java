package com.coderays.abcdforkids.donate;


public interface RestorePurchaseListener {
    void RestorePurchaseSuccess();
    void RestorePurchaseFailure();
    void RestorePurchaseError();

    void restoreNoItemAvailable();
}
