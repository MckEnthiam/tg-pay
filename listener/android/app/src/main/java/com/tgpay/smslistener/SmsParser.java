package com.tgpay.smslistener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SmsParser {
    // Patterns pour détecter les SMS Moov/Yas
    // Exemples:
    // Moov: "Vous avez recu 2000 FCFA de 90123456. Solde: ..."
    // Yas: "Reception de 2000 FCFA de 90123456. Solde: ..."
    
    private static final Pattern MOOV_PATTERN = Pattern.compile(
        "(?:recu|reçu)\\s+(\\d+)\\s+FCFA",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    
    private static final Pattern YAS_PATTERN = Pattern.compile(
        "(?:Reception|reception)\\s+de\\s+(\\d+)\\s+FCFA",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    public SmsData parse(String messageBody, String sender) {
        if (messageBody == null || sender == null) {
            return null;
        }

        String provider = null;
        Integer amount = null;

        // Vérifier si c'est un SMS Moov
        if (sender.contains("Moov") || sender.contains("MOOV") || messageBody.toLowerCase().contains("moov")) {
            Matcher matcher = MOOV_PATTERN.matcher(messageBody);
            if (matcher.find()) {
                try {
                    amount = Integer.parseInt(matcher.group(1));
                    provider = "moov";
                } catch (NumberFormatException e) {
                    return null;
                }
            }
        }
        // Vérifier si c'est un SMS Yas
        else if (sender.contains("Yas") || sender.contains("YAS") || messageBody.toLowerCase().contains("yas")) {
            Matcher matcher = YAS_PATTERN.matcher(messageBody);
            if (matcher.find()) {
                try {
                    amount = Integer.parseInt(matcher.group(1));
                    provider = "yas";
                } catch (NumberFormatException e) {
                    return null;
                }
            }
        }

        if (amount != null && provider != null) {
            SmsData data = new SmsData();
            data.amount = amount;
            data.from = sender.replaceAll("[^0-9]", ""); // Extraire seulement les chiffres
            data.provider = provider;
            
            // Format ISO 8601 timestamp
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            data.timestamp = sdf.format(new Date());
            
            return data;
        }

        return null;
    }
}

