package digital.zeppelinlabs.contacts.contact.service;

import digital.zeppelinlabs.contacts.contact.dto.ContactRequest;
import digital.zeppelinlabs.contacts.contact.dto.ContactResponse;
import digital.zeppelinlabs.contacts.contact.entity.Contact;
import digital.zeppelinlabs.contacts.contact.exception.ContactNotFoundException;
import digital.zeppelinlabs.contacts.contact.exception.DuplicateEmailException;
import digital.zeppelinlabs.contacts.contact.repository.ContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ContactService {

    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
    }

    public List<ContactResponse> findAll() {
        return repository.findAll().stream()
                .map(ContactResponse::from)
                .toList();
    }

    public ContactResponse findById(Long id) {
        return ContactResponse.from(getContact(id));
    }

    @Transactional
    public ContactResponse create(ContactRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }

        Contact contact = new Contact(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phone(),
                request.address()
        );
        return ContactResponse.from(repository.save(contact));
    }

    @Transactional
    public ContactResponse update(Long id, ContactRequest request) {
        Contact contact = getContact(id);
        if (repository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateEmailException(request.email());
        }

        contact.setFirstName(request.firstName());
        contact.setLastName(request.lastName());
        contact.setEmail(request.email());
        contact.setPhone(request.phone());
        contact.setAddress(request.address());

        return ContactResponse.from(repository.save(contact));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getContact(id));
    }

    private Contact getContact(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));
    }
}
