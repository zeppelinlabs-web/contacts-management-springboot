package digital.zeppelinlabs.contacts.contact.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("A contact with email " + email + " already exists");
    }
}
