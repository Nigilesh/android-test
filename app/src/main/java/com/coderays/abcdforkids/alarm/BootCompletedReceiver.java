package com.coderays.abcdforkids.alarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;



public class BootCompletedReceiver extends BroadcastReceiver {

	// ==============================================================================

	@Override
	public void onReceive(Context context, Intent intent) {
//		Log.e("BroadcastReceiver", "BroadcastReceiver");

		if ("android.intent.action.QUICKBOOT_POWERON".equalsIgnoreCase(intent.getAction()) ||
				"android.intent.action.BOOT_COMPLETED".equalsIgnoreCase(intent.getAction()) ||
				"android.intent.action.DATE_CHANGED".equalsIgnoreCase(intent.getAction()) ||
				"android.intent.action.REBOOT".equalsIgnoreCase(intent.getAction()))
		{
//			Log.e("DATA_BOOT","RECEIVED");
			AlarmOperation alarmOperation = new AlarmOperation(context);
			alarmOperation.ResetAlarm();

		}

	}
}
