package service;

/** Pure input checks. The GUI calls these and shows the returned message with JOptionPane. */
public class InputValidator {

    public static boolean isBlank(String s) {
        return s == null || s.trim().length() == 0;
    }

    public static boolean isValidEmail(String s) {
        if (isBlank(s)) {
            return false;
        }
        int at = s.indexOf('@');
        int dot = s.lastIndexOf('.');
        return at > 0 && dot > at + 1 && dot < s.length() - 1 && s.indexOf(' ') < 0;
    }

    public static boolean isValidPhone(String s) {
        if (isBlank(s) || s.length() < 10 || s.length() > 15) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** Format yyyy-MM-dd with a month 1-12 and a day 1-31. */
    public static boolean isValidDate(String s) {
        if (s == null || s.length() != 10 || s.charAt(4) != '-' || s.charAt(7) != '-') {
            return false;
        }
        for (int i = 0; i < 10; i++) {
            if (i != 4 && i != 7 && !Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        int month = Integer.parseInt(s.substring(5, 7));
        int day = Integer.parseInt(s.substring(8, 10));
        return month >= 1 && month <= 12 && day >= 1 && day <= 31;
    }

    /** Returns an error text, or null when the date is fine. */
    public static String checkDate(String label, String s) {
        if (isBlank(s)) {
            return label + " must not be empty.";
        }
        if (!isValidDate(s.trim())) {
            return label + " must be written as yyyy-MM-dd (for example 2026-11-23).";
        }
        return null;
    }

    public static String checkRegistration(String name, String email, String phone, String password) {
        if (isBlank(name) || isBlank(email) || isBlank(phone) || isBlank(password)) {
            return "Please fill in name, e-mail, phone and password.";
        }
        if (!isValidEmail(email.trim())) {
            return "The e-mail address is not valid (example: ali@mail.com).";
        }
        if (!isValidPhone(phone.trim())) {
            return "The phone number must have 10 to 15 digits (digits only).";
        }
        if (password.length() < 6) {
            return "The password must have at least 6 characters.";
        }
        return null;
    }
}
