package br.com.erudio.services;

import br.com.erudio.controllers.PersonBookController;
import br.com.erudio.data.dto.PersonBookDTO;
import br.com.erudio.model.Book;
import br.com.erudio.repository.BookRepository;
import br.com.erudio.repository.PersonRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static br.com.erudio.mapper.ObjectMapper.parseObject;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Service
public class PersonBookService {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private BookRepository bookRepository;

    @Transactional(readOnly = true)
    public PersonBookDTO findPersonWithBooks(Long personId) {
        var entity = personRepository.findByIdWithBooks(personId)
                .orElseThrow(() -> new EntityNotFoundException("Pessoa não encontrada com o ID: " + personId));

        var dto = parseObject(entity, PersonBookDTO.class);
        addHateoasLinks(dto);
        return dto;
    }

    @Transactional
    public PersonBookDTO addBookToPerson(Long personId, Long bookId) {
        var entity = personRepository.findByIdWithBooks(personId)
                .orElseThrow(() -> new EntityNotFoundException("Pessoa não encontrada com o ID: " + personId));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Livro não encontrado com o ID: " + bookId));

        if (!entity.getBooks().contains(book)) {
            entity.getBooks().add(book);
            entity = personRepository.save(entity);
        }

        var dto = parseObject(entity, PersonBookDTO.class);
        addHateoasLinks(dto);
        return dto;
    }

    @Transactional
    public PersonBookDTO removeBookFromPerson(Long personId, Long bookId) {
        var entity = personRepository.findByIdWithBooks(personId)
                .orElseThrow(() -> new EntityNotFoundException("People not found with ID: " + personId));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found with ID: " + bookId));

        if (entity.getBooks().contains(book)) {
            entity.getBooks().remove(book);
            entity = personRepository.save(entity);
        }

        var dto = parseObject(entity, PersonBookDTO.class);
        addHateoasLinks(dto);
        return dto;
    }

    private void addHateoasLinks(PersonBookDTO personDto) {
        personDto.add(linkTo(methodOn(PersonBookController.class).getPersonWithBooks(personDto.getId())).withSelfRel().withType("GET"));
        personDto.add(linkTo(methodOn(PersonBookController.class).addBookToPerson(personDto.getId(), 0L)).withRel("addBookToPerson").withType("PUT"));
        personDto.add(linkTo(methodOn(PersonBookController.class).removeBookFromPerson(personDto.getId(), 0L)).withRel("removeBookFromPerson").withType("DELETE"));
    }
}