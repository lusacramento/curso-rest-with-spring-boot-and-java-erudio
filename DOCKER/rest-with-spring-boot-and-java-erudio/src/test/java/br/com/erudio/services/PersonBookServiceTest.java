package br.com.erudio.services;

import br.com.erudio.data.dto.PersonBookDTO;
import br.com.erudio.model.Book;
import br.com.erudio.model.Person;
import br.com.erudio.repository.BookRepository;
import br.com.erudio.repository.PersonRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonBookServiceTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private PersonBookService personBookService;

    private Person person;
    private Book book;

    @BeforeEach
    void setUp() {
        
        person = new Person();
        person.setId(1L);
        person.setFirstName("John");
        person.setBooks(new ArrayList<>());

        book = new Book();
        book.setId(10L);
        book.setTitle("Spring Boot Guide");
    }

    @Test
    @DisplayName("Should add book to person when association does not exist")
    void addBookToPersonSuccess() {
        
        when(personRepository.findByIdWithBooks(1L)).thenReturn(Optional.of(person));
        when(bookRepository.findById(10L)).thenReturn(Optional.of(book));
        when(personRepository.save(person)).thenReturn(person);

        assertDoesNotThrow(() -> personBookService.addBookToPerson(1L, 10L));

        assertEquals(1, person.getBooks().size());
        assertTrue(person.getBooks().contains(book));
        assertEquals(10L, person.getBooks().get(0).getId());
        verify(personRepository, times(1)).save(person);
    }

    @Test
    @DisplayName("Should not duplicate book when it is already associated to the person")
    void addBookToPersonWhenAlreadyAssociated() {
        
        person.getBooks().add(book);
        when(personRepository.findByIdWithBooks(1L)).thenReturn(Optional.of(person));
        when(bookRepository.findById(10L)).thenReturn(Optional.of(book));

        personBookService.addBookToPerson(1L, 10L);

        assertEquals(1, person.getBooks().size());
        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    @DisplayName("Should throw EntityNotFoundException when person id is invalid on add")
    void addBookToPersonWithInvalidPersonId() {
        
        when(personRepository.findByIdWithBooks(99L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            personBookService.addBookToPerson(99L, 10L);
        });

        assertEquals("Pessoa não encontrada com o ID: 99", exception.getMessage());
        verify(bookRepository, never()).findById(anyLong());
        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    @DisplayName("Should remove book from person when association exists")
    void removeBookFromPersonSuccess() {
        
        person.getBooks().add(book);
        when(personRepository.findByIdWithBooks(1L)).thenReturn(Optional.of(person));
        when(bookRepository.findById(10L)).thenReturn(Optional.of(book));
        when(personRepository.save(person)).thenReturn(person);

        assertDoesNotThrow(() -> personBookService.removeBookFromPerson(1L, 10L));

        assertTrue(person.getBooks().isEmpty());
        verify(personRepository, times(1)).save(person);
    }

    @Test
    @DisplayName("Should do nothing when trying to remove a book that is not associated")
    void removeBookFromPersonWhenNotAssociated() {
        
        when(personRepository.findByIdWithBooks(1L)).thenReturn(Optional.of(person));
        when(bookRepository.findById(10L)).thenReturn(Optional.of(book));

        personBookService.removeBookFromPerson(1L, 10L);

        assertTrue(person.getBooks().isEmpty());
        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    @DisplayName("Should fetch person with books and add HATEOAS links successfully")
    void findPersonWithBooksSuccess() {
        
        person.getBooks().add(book);
        when(personRepository.findByIdWithBooks(1L)).thenReturn(Optional.of(person));
        
        PersonBookDTO dto = new PersonBookDTO();
        dto.setId(1L);
        dto.setFirstName("John");
        dto.add(org.springframework.hateoas.Link.of("http://localhost/api/personbook/1").withSelfRel());
        dto.add(org.springframework.hateoas.Link.of("http://localhost/api/personbook/1/10").withRel("addBookToPerson"));
        dto.add(org.springframework.hateoas.Link.of("http://localhost/api/personbook/1/10").withRel("removeBookFromPerson"));

        try (MockedStatic<br.com.erudio.mapper.ObjectMapper> mockedMapper = Mockito.mockStatic(br.com.erudio.mapper.ObjectMapper.class)) {
            mockedMapper.when(() -> br.com.erudio.mapper.ObjectMapper.parseObject(person, PersonBookDTO.class))
                    .thenReturn(dto);

            PersonBookDTO result = personBookService.findPersonWithBooks(1L);

            assertNotNull(result);
            assertEquals(1L, result.getId());
            assertFalse(result.getLinks().isEmpty(), "HATEOAS links should be populated");
            assertTrue(result.getLink("self").isPresent());
            assertTrue(result.getLink("addBookToPerson").isPresent());
            assertTrue(result.getLink("removeBookFromPerson").isPresent());

            verify(personRepository, times(1)).findByIdWithBooks(1L);
        }
    }
}