package com.coderays.abcdforkids.alarm;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.util.Log;

import androidx.preference.PreferenceManager;
import androidx.core.app.NotificationCompat;
import androidx.core.app.TaskStackBuilder;
import androidx.core.content.ContextCompat;

import com.coderays.abcdforkids.R;
import com.coderays.abcdforkids.activity.MainActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class AlarmReceiver extends BroadcastReceiver {


    @Override
    public void onReceive(Context context, Intent intent) {

        try {

            SharedPreferences mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
            boolean notifyEnable = mSharedPreferences.getBoolean("NOTIFICATION", true);
            String id1 = "com.coderays.abcdforkids";
            CharSequence name1 = "Offline Notification";
            NotificationChannel nChannel;

            if (notifyEnable) {

                List<NotificationMessage> list = new ArrayList<>();
                list.add(new NotificationMessage("Time to teach alphabets.", "ALPHABETS"));
                list.add(new NotificationMessage("Time to teach animals.", "ANIMALS"));
                list.add(new NotificationMessage("Time to teach shapes.", "SHAPES"));
                list.add(new NotificationMessage("Time to teach colors.", "COLORS"));
                list.add(new NotificationMessage("Time to teach vehicles.", "VEHICLES"));
                list.add(new NotificationMessage("Time to teach vegetables.", "VEGETABLES"));
                list.add(new NotificationMessage("Time to teach fruits.", "FRUITS"));
                list.add(new NotificationMessage("Time to teach months.", "MONTHS"));
                list.add(new NotificationMessage("Time to teach days.", "DAYS"));
                list.add(new NotificationMessage("Time to teach numbers.", "NUMBERS"));
                list.add(new NotificationMessage("Time to teach sight words.", "SIGHTWORDS"));
                list.add(new NotificationMessage("Time to teach body parts.", "BODYPARTS"));
                list.add(new NotificationMessage("Time to teach solar system.", "SOLARSYSTEM"));
                list.add(new NotificationMessage("Over 260 words to teach in alphabets.", "ALPHABETS"));
                list.add(new NotificationMessage("Teach your kid to know all major colors.", "COLORS"));
                list.add(new NotificationMessage("With Slideshow your kid will enjoy learning ABCD!", "ALPHABETS"));
                list.add(new NotificationMessage("Show Flashcards to your kid by changing settings!", ""));
                list.add(new NotificationMessage("600+ words to learn in this app!", ""));
                list.add(new NotificationMessage("150+ sight words to learn in this app!", "SIGHTWORDS"));
                list.add(new NotificationMessage("Lets start teaching colors to your kids.", "COLORS"));
                list.add(new NotificationMessage("Lets start teaching shapes to your kids.", "SHAPES"));
                list.add(new NotificationMessage("Lets start teaching vehicles to your kids.", "VEHICLES"));
                list.add(new NotificationMessage("Lets start teaching vegetables to your kids.", "VEGETABLES"));
                list.add(new NotificationMessage("Lets start teaching animals to your kids.", "ANIMALS"));
                list.add(new NotificationMessage("Lets start teaching months to your kids.", "MONTHS"));
                list.add(new NotificationMessage("Lets start teaching days to your kids.", "DAYS"));
                list.add(new NotificationMessage("Lets start teaching numbers to your kids.", "NUMBERS"));
                list.add(new NotificationMessage("Lets start teaching fruits to your kids.", "FRUITS"));
                list.add(new NotificationMessage("Lets start teaching body parts to your kids.", "BODYPARTS"));
                list.add(new NotificationMessage("Lets start teaching solar system to your kids.", "SOLARSYSTEM"));
                list.add(new NotificationMessage("Play with alphabets.", "GAMES"));
                list.add(new NotificationMessage("Play with animals.", "GAMES"));
                list.add(new NotificationMessage("Play with shapes.", "GAMES"));
                list.add(new NotificationMessage("Play with colors.", "GAMES"));
                list.add(new NotificationMessage("Play with vehicles.", "GAMES"));
                list.add(new NotificationMessage("Play with vegetables.", "GAMES"));
                list.add(new NotificationMessage("Play with numbers.", "GAMES"));
                list.add(new NotificationMessage("Play with fruits.", "GAMES"));
                list.add(new NotificationMessage("Good Habits to learn.", "GOODHABITS"));
                list.add(new NotificationMessage("Check today's facts.", "FACTS"));

                list.add(new NotificationMessage("Play with birds.", "GAMES"));
                list.add(new NotificationMessage("Lets start teaching birds to your kids.", "BIRDS"));
                list.add(new NotificationMessage("Lets start teaching professions to your kids.", "PROFESSIONS"));
                list.add(new NotificationMessage("Lets start teaching places to your kids.", "PLACES"));
                list.add(new NotificationMessage("Time to teach birds.", "BIRDS"));
                list.add(new NotificationMessage("Time to teach professions.", "PROFESSIONS"));
                list.add(new NotificationMessage("Time to teach places.", "PLACES"));
                Collections.shuffle(list);


                NotificationMessage notificationMessage = list.get(0);
                NotificationCompat.Builder mBuilder;

                Intent in = new Intent(context, MainActivity.class);
                /**in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                in.putExtra("SECTION_ID", notificationMessage.getNotifyTextId());*/

                in.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                in.putExtra("SECTION_ID", "ALPHABETS");

                TaskStackBuilder stackBuilder = TaskStackBuilder.create(context);
                stackBuilder.addParentStack(MainActivity.class);
                stackBuilder.addNextIntent(in);

                PendingIntent pIntent = stackBuilder.getPendingIntent(
                        0,
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_IMMUTABLE : PendingIntent.FLAG_UPDATE_CURRENT
                );


                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                Log.e("OreoVersion","AlarmReceived");
                    int importance = NotificationManager.IMPORTANCE_HIGH;
                    nChannel = new NotificationChannel(id1, name1, importance);
                    NotificationCompat.Builder notificationBuilder1 = new NotificationCompat.Builder(context, id1)
                            .setContentTitle(context.getResources().getString(R.string.app_name))
                            .setContentText(notificationMessage.getNotifyText())
                            .setSmallIcon(R.drawable.notify_icon)
                            .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher))
                            .setAutoCancel(true)
                            .setContentIntent(pIntent)
                            .setShowWhen(true)
                            .setChannelId(id1);
                    NotificationManager oNotificationManager = (NotificationManager) context
                            .getSystemService(Context.NOTIFICATION_SERVICE);

                    try {
                        oNotificationManager.createNotificationChannel(nChannel);
                        oNotificationManager.notify(1, notificationBuilder1.build());
                    } catch (Exception e) {
                        Log.e("NotificationError", "Failed to create notification", e);
                        e.printStackTrace();
                    }

                } else {
//                Log.e("OtherVersion","AlarmReceived");
                    mBuilder = new NotificationCompat.Builder(context)
                            .setSmallIcon(R.drawable.notify_icon)
                            .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher))
                            .setContentTitle(context.getResources().getString(R.string.app_name))
                            .setContentText(notificationMessage.getNotifyText())
                            .setColor(ContextCompat.getColor(context, R.color.colorPrimary))
                            .setStyle(new NotificationCompat.BigTextStyle()
                                    .bigText(notificationMessage.getNotifyText())).setAutoCancel(true);
                    mBuilder.setPriority(Notification.PRIORITY_MAX);
                    mBuilder.setContentIntent(pIntent);
                    NotificationManager mNotificationManager = (NotificationManager) context
                            .getSystemService(Context.NOTIFICATION_SERVICE);
                    try {
                        mNotificationManager.notify(1, mBuilder.build());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }

            }
            AlarmOperation alarmOperation = new AlarmOperation(context);
            alarmOperation.ResetAlarm();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class NotificationMessage {
        String text;
        String id;

        public NotificationMessage(String msg, String mId) {
            text = msg;
            id = mId;
        }

        public String getNotifyText() {
            return text;
        }

        public String getNotifyTextId() {
            return id;
        }
    }


}