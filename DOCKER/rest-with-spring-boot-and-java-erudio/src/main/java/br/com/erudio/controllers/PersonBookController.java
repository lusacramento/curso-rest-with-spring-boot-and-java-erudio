package br.com.erudio.controllers;

import br.com.erudio.controllers.docs.PersonBookControllerDocs;
import br.com.erudio.data.dto.PersonBookDTO;
import br.com.erudio.services.PersonBookService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/person/{personId}/books")
@Tag(name = "Person Books", description = "Endpoints for Managing Book Associations with People")
public class PersonBookController implements PersonBookControllerDocs {

    @Autowired
    private PersonBookService personBookService;

    @GetMapping
    @Override
    public ResponseEntity<PersonBookDTO> getPersonWithBooks(@PathVariable("personId") Long personId) {
        PersonBookDTO person = personBookService.findPersonWithBooks(personId);
        return ResponseEntity.ok(person);
    }

    @PutMapping("/{bookId}")
    @Override
    public ResponseEntity<PersonBookDTO> addBookToPerson(
            @PathVariable("personId") Long personId,
            @PathVariable("bookId") Long bookId) {

        PersonBookDTO person = personBookService.addBookToPerson(personId, bookId);
        return ResponseEntity.ok(person);
    }

    @DeleteMapping("/{bookId}")
    @Override
    public ResponseEntity<Void> removeBookFromPerson(
            @PathVariable("personId") Long personId,
            @PathVariable("bookId") Long bookId) {

        personBookService.removeBookFromPerson(personId, bookId);
        return ResponseEntity.noContent().build();
    }
}
