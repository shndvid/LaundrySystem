/**
 * A registered laundry customer. The constructor validates the name and
 * phone number, so every Customer has valid details.
 */
public class Customer {

    private static final String NAME_PATTERN = "[A-Za-z ]+";
    private static final String PHONE_PATTERN = "09[0-9]{9}";

    private final String name;
    private final String phone;

    public Customer(String name, String phone) {
        if (!isValidName(name)) {
            throw new IllegalArgumentException(
                "Invalid name! Use letters A-Z only. Numbers and punctuation are not allowed."
            );
        }

        if (!isValidPhone(phone)) {
            throw new IllegalArgumentException(
                "Invalid contact number! It must start with 09 and contain exactly 11 digits."
            );
        }

        this.name = name.trim();
        this.phone = phone;
    }

    /** Letters A-Z and spaces only. Leading and trailing spaces are ignored. */
    public static boolean isValidName(String name) {
        return name != null && name.trim().matches(NAME_PATTERN);
    }

    /** Starts with 09 and has exactly 11 digits, e.g. 09123456789. */
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches(PHONE_PATTERN);
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}
