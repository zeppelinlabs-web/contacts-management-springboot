package digital.zeppelinlabs.contacts.contact.dto;

import digital.zeppelinlabs.contacts.contact.entity.Contact;

public record ContactResponse(Long id, String firstName, String lastName, String email, String phone, String address) {
    public static ContactResponse from(Contact contact) {
        return new ContactResponse(contact.getId(), contact.getFirstName(), contact.getLastName(),
                contact.getEmail(), contact.getPhone(), contact.getAddress());
    }
}
