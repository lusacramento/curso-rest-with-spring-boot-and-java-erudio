package br.com.erudio.repository;

import br.com.erudio.integrationtests.testcontainers.AbstractIntegrationTest;
import br.com.erudio.model.Book;
import br.com.erudio.model.Person;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.annotation.Rollback;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(Lifecycle.PER_CLASS) 
class PersonRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    PersonRepository repository;

    @Autowired
    BookRepository bookRepository; 

    private Person person;
    private Book book1;
    private Book book2;

    @BeforeAll
    void setUp() {
        
        book1 = new Book();
        book1.setAuthor("Author One");
        book1.setTitle("Spring Boot Advanced");
        book1.setLaunchDate(LocalDate.now());
        book1.setPrice(89.90);
        book1 = bookRepository.save(book1);

        book2 = new Book();
        book2.setAuthor("Author Two");
        book2.setTitle("Nuxt 3 Fundamentals");
        book2.setLaunchDate(LocalDate.now());
        book2.setPrice(59.90);
        book2 = bookRepository.save(book2);

        person = new Person();
        person.setFirstName("Danilo");
        person.setLastName("Silva");
        person.setAddress("Minas Gerais, Brazil");
        person.setGender("Male");
        person.setEnabled(true);
        person.setBooks(new ArrayList<>());

        person.getBooks().add(book1);
        person.getBooks().add(book2);

        person = repository.save(person);
    }

    @Order(1)
    @Test
    void findByName() {
        Pageable pageable = PageRequest.of(
                0,
                12,
                Sort.by(Sort.Direction.ASC, "firstName")
        );

        
        var foundPerson = repository.findByName("iko", pageable).getContent().getFirst();

        assertNotNull(foundPerson);
        assertNotNull(foundPerson.getId());
        assertEquals("Nikola", foundPerson.getFirstName());
        assertEquals("Tesla", foundPerson.getLastName());
        assertEquals("Smiljan - Croatia", foundPerson.getAddress());
        assertEquals("Male", foundPerson.getGender());
        assertTrue(foundPerson.getEnabled());
        assertEquals("https://pub.erudio.com.br/meus-cursos", foundPerson.getProfileUrl());
        assertEquals("https://raw.githubusercontent.com/leandrocgsi/rest-with-spring-boot-and-java-erudio/refs/heads/main/photos/00_some_person.jpg", foundPerson.getPhotoUrl());
    }

    @Order(2)
    @Test
    @Transactional
    @Rollback(false)
    void disablePerson() {
        Long id = person.getId(); 

        repository.disablePerson(id);

        var result = repository.findById(id);

        assertTrue(result.isPresent());
        assertNotNull(result.get().getId());
        assertNotNull(person.getId());

        assertEquals(person.getId(), result.get().getId());
        assertEquals(person.getFirstName(), result.get().getFirstName());
        assertEquals(person.getLastName(), result.get().getLastName());
        assertEquals(person.getAddress(), result.get().getAddress());
        assertEquals(person.getGender(), result.get().getGender());
        assertFalse(result.get().getEnabled());
    }

    @Order(3)
    @Test
    @DisplayName("Should find person with all associated books using a single JOIN FETCH query")
    void findByIdWithBooksSuccess() {
        
        Optional<Person> result = repository.findByIdWithBooks(person.getId());

        assertTrue(result.isPresent(), "Person should be found");
        Person foundPerson = result.get();

        assertEquals("Danilo", foundPerson.getFirstName());
        assertNotNull(foundPerson.getBooks(), "Books list should not be null");
        assertEquals(2, foundPerson.getBooks().size(), "Person should have exactly 2 books linked");

        assertTrue(foundPerson.getBooks().stream().anyMatch(b -> b.getTitle().equals("Spring Boot Advanced")));
        assertTrue(foundPerson.getBooks().stream().anyMatch(b -> b.getTitle().equals("Nuxt 3 Fundamentals")));
    }

    @Order(4)
    @Test
    @DisplayName("Should return empty optional when person ID does not exist")
    void findByIdWithBooksNotFound() {
        
        Optional<Person> result = repository.findByIdWithBooks(999999999L);

        assertTrue(result.isEmpty(), "Optional should be empty for non-existing ID");
    }
}
