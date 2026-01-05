package com.tgpay.smslistener;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.telephony.SmsMessage;
import android.util.Log;

public class SmsReceiver extends BroadcastReceiver {
    private static final String TAG = "SmsReceiver";
    private static final String SERVER_URL = "https://mon-serveur.com/sms";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals("android.provider.Telephony.SMS_RECEIVED")) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                Object[] pdus = (Object[]) bundle.get("pdus");
                if (pdus != null) {
                    for (Object pdu : pdus) {
                        SmsMessage smsMessage;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            String format = bundle.getString("format");
                            smsMessage = SmsMessage.createFromPdu((byte[]) pdu, format);
                        } else {
                            smsMessage = SmsMessage.createFromPdu((byte[]) pdu);
                        }

                        String messageBody = smsMessage.getMessageBody();
                        String sender = smsMessage.getOriginatingAddress();

                        Log.d(TAG, "SMS reçu de: " + sender);
                        Log.d(TAG, "Contenu: " + messageBody);

                        // Parser le SMS
                        SmsParser parser = new SmsParser();
                        SmsData smsData = parser.parse(messageBody, sender);

                        if (smsData != null) {
                            // Envoyer au serveur
                            new SmsSender(SERVER_URL).send(smsData, new SmsSender.Callback() {
                                @Override
                                public void onSuccess() {
                                    Log.d(TAG, "SMS envoyé au serveur avec succès");
                                }

                                @Override
                                public void onError(String error) {
                                    Log.e(TAG, "Erreur envoi SMS: " + error);
                                }
                            });
                        }
                    }
                }
            }
        }
    }
}

