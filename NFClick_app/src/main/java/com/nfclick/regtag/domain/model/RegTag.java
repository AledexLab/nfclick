package com.nfclick.regtag.domain.model;

import com.nfclick.regtag.domain.exception.InvalidRegTagException;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

public class RegTag {
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[1-9]\\d{7,14}$");

    private final Long reg_tag_id;
    private final String tag_uid;
    private final String user_email;
    private final String user_phone;
    private final LocalDateTime registration_date;

    // чтобы зарегать
    public RegTag(String tag_uid, String user_email, String user_phone) {
        if (tag_uid == null || tag_uid.isBlank()) {
            throw new InvalidRegTagException("tag_uid", "Tag UID is empty!");
        }
        if (user_email == null || user_email.isBlank() || !EMAIL.matcher(user_email.trim()).matches()) {
            throw new InvalidRegTagException("user_email", "Invalid user email!");
        }
        // убираем пробелы, дефисы и скобки: "+358 40 123 4567" -> "+358401234567"
        String phone = user_phone == null ? null : user_phone.replaceAll("[\\s\\-()]", "");
        // БЫЛО: PHONE.matches() без "!" - валидные номера отклонялись
        if (phone == null || phone.isBlank() || !PHONE.matcher(phone).matches()) {
            throw new InvalidRegTagException("user_phone", "Invalid user phone number!");
        }

        this.reg_tag_id = null;
        this.tag_uid = tag_uid.trim();
        this.user_email = user_email.trim();
        this.user_phone = phone;
        this.registration_date = LocalDateTime.now();
    }

    //для получения из бд
    public RegTag(Long reg_tag_id, String tag_uid, String user_email, String user_phone, LocalDateTime registration_date) {
        this.reg_tag_id = reg_tag_id;
        this.tag_uid = tag_uid;
        this.user_email = user_email;
        this.user_phone = user_phone;
        this.registration_date = registration_date;
    }

    public Long getRegTagId() { return reg_tag_id; }
    public String getTagUid() { return tag_uid; }
    public String getUserEmail() { return user_email; }
    public String getUserPhone() { return user_phone; }
    public LocalDateTime getRegistrationDate() { return registration_date; }
}
