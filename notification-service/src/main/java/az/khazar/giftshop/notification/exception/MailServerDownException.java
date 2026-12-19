package az.khazar.giftshop.notification.exception;

public class MailServerDownException extends RuntimeException {

    public MailServerDownException(String email) {
        super("Mail server is not available for " + email);
    }
}
