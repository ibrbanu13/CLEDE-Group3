package src;

public class IdUtil {
    public static int numericPart(String id, char prefix, String kind) {
        if (id == null || id.length() < 2 || id.charAt(0) != prefix)
            throw new CledeException("Invalid " + kind + " ID: " + id);

        String digits = id.substring(1);
        for (int i = 0; i < digits.length(); i++) {
            if (!Character.isDigit(digits.charAt(i)))
                throw new CledeException("Invalid " + kind + " ID: " + id);
        }

        try {
            return Integer.parseInt(id.substring(1));
        } catch (NumberFormatException e) {
            throw new CledeException("Invalid " + kind + " ID: " + id);
        }
    }
}