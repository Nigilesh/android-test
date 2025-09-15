package com.coderays.abcdforkids.alarm;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.Dialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.view.WindowManager;
import android.widget.TextView;

import java.util.Calendar;

import static android.content.Context.ALARM_SERVICE;

import androidx.appcompat.widget.AppCompatButton;
import androidx.preference.PreferenceManager;

import com.coderays.abcdforkids.R;


public class AlarmOperation {

    Context ctx;

    public AlarmOperation(Context context) {
        this.ctx = context;
    }


    @SuppressLint("ScheduleExactAlarm")
    private void SetAlarm() {

        Calendar alarmTime = Calendar.getInstance();

        alarmTime.set(Calendar.HOUR_OF_DAY, 18);
        alarmTime.set(Calendar.MINUTE, 0);
        alarmTime.set(Calendar.SECOND, 0);

        Intent alarmIntent = new Intent(ctx, AlarmReceiver.class);
        alarmIntent.setAction("SCHEDULE_ALARM");

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                ctx,
                0,
                alarmIntent,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_IMMUTABLE : PendingIntent.FLAG_UPDATE_CURRENT
        );

        AlarmManager alarmManager = (AlarmManager) ctx.getSystemService(ALARM_SERVICE);
        long time = alarmTime.getTimeInMillis() + (24 * 60 * 60 * 1000 * 2);

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent);
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, time, pendingIntent);
        }

       /* if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent);
        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M){
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, time, pendingIntent);
        }*/


    }

    public void ResetAlarm() {
//        Log.e("CANCEL","CANCELLING");
        Intent alarmIntent = new Intent(ctx, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(ctx, 0, alarmIntent, Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_IMMUTABLE : PendingIntent.FLAG_UPDATE_CURRENT);
        AlarmManager alarmManager = (AlarmManager) ctx.getSystemService(ALARM_SERVICE);
        alarmManager.cancel(pendingIntent);
        SetAlarm();

    }

    public void OpenAlarmRemainderDialog() {

        if (ctx instanceof Activity) {
            Activity activity = (Activity) ctx;
            if (activity != null && !activity.isFinishing()) {
                SharedPreferences defaultSharedPreference = PreferenceManager.getDefaultSharedPreferences(ctx);
                boolean appView = defaultSharedPreference.getBoolean("ENGLISH_VIEW", false);
                boolean alarmReminderPermission = defaultSharedPreference.getBoolean("CAN_SHOW_ALARM_PERSION_DIALOG", false);

                AlarmManager alarmManager = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms() && !alarmReminderPermission) {

                    Dialog dialog = new Dialog(ctx);
                    dialog.setContentView(R.layout.alarm_permission_dialog);
                    TextView dialog_title = dialog.findViewById(R.id.dialog_title);
                    dialog_title.setText(R.string.alarm_permission_title_en);
                    TextView dialog_desc = dialog.findViewById(R.id.dialog_desc);
                    dialog_desc.setText(R.string.alarm_permission_desc_en);
                    AppCompatButton positive_btn = dialog.findViewById(R.id.dialog_positive);
                    positive_btn.setText(R.string.alarm_permission_enable_btn_en);
                    AppCompatButton negative_btn = dialog.findViewById(R.id.dialog_negative);
                    negative_btn.setText(R.string.alarm_permission_cancel_btn_en);
                    negative_btn.setTextColor(R.color.black_ash);
                    positive_btn.setOnClickListener(v -> {
                        try {
                            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                            ctx.startActivity(intent);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        dialog.dismiss();
                    });
                    negative_btn.setOnClickListener(v -> dialog.dismiss());
                    FitDialogWindow(dialog);

                    defaultSharedPreference.edit().putBoolean("CAN_SHOW_ALARM_PERSION_DIALOG", true).apply();
                }
            }
        }
    }

    public void FitDialogWindow(Dialog dialog) {
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
}
