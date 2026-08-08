package digital.zeppelinlabs.contacts.contact.controller;

import digital.zeppelinlabs.contacts.contact.dto.ContactRequest;
import digital.zeppelinlabs.contacts.contact.dto.ContactResponse;
import digital.zeppelinlabs.contacts.contact.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {
    private final ContactService service;
    public ContactController(ContactService service) { this.service = service; }

    @GetMapping public List<ContactResponse> getAll() { return service.findAll(); }
    @GetMapping("/{id}") public ContactResponse getById(@PathVariable Long id) { return service.findById(id); }
    @PostMapping public ResponseEntity<ContactResponse> create(@Valid @RequestBody ContactRequest request) {
        ContactResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/contacts/" + response.id())).body(response);
    }
    @PutMapping("/{id}") public ContactResponse update(@PathVariable Long id, @Valid @RequestBody ContactRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id); return ResponseEntity.noContent().build();
    }
}
