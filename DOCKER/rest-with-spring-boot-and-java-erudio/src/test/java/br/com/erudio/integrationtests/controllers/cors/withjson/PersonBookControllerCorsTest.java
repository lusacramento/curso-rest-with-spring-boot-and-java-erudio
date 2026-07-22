package br.com.erudio.integrationtests.controllers.cors.withjson;

import br.com.erudio.config.TestConfigs;
import br.com.erudio.integrationtests.dto.PersonBookDTO;
import br.com.erudio.integrationtests.dto.BookDTO;
import br.com.erudio.integrationtests.dto.security.TokenDTO;
import br.com.erudio.integrationtests.mocks.PersonBookMock;
import br.com.erudio.integrationtests.testcontainers.AbstractIntegrationTest;
import br.com.erudio.utils.auth.Authenticator;
import br.com.erudio.utils.specification.Specification;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PersonBookControllerCorsTest extends AbstractIntegrationTest {

    private static TokenDTO tokenDto;
    private static RequestSpecification validOriginSpecification;
    private static RequestSpecification wrongOriginSpecification;
    private static ObjectMapper objectMapper;
    private static PersonBookDTO person;
    private static final Long bookIdForTest = 1L;

    @BeforeAll
    void setUp() throws JsonProcessingException {
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        objectMapper.configure(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        tokenDto = Authenticator.signin();
        person = PersonBookMock.mockPerson("Male");

        RequestSpecification personSpec = Specification.getSpecification(
                "/api/v1/person",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(personSpec)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(person)
                .when()
                .post()
                .then()
                .statusCode(201)
                .extract()
                .body()
                .asString();

        person = objectMapper.readValue(content, PersonBookDTO.class);
    }

    @Test
    @Order(1)
    @DisplayName("Should allow associating a book to a person with allowed origin")
    void addBookToPerson() throws JsonProcessingException {
        RequestSpecification addSpec = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books/" + bookIdForTest,
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(addSpec)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .put()
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        PersonBookDTO updatedPerson = objectMapper.readValue(content, PersonBookDTO.class);

        assertNotNull(updatedPerson);
        assertNotNull(updatedPerson.getBooks());

        boolean hasAssociatedBook = updatedPerson.getBooks().stream()
                .anyMatch(b -> b.getId().equals(bookIdForTest));

        assertTrue(hasAssociatedBook, "The returned list must contain the newly associated book ID (1L)");
    }

    @Test
    @Order(2)
    @DisplayName("Should block associating a book to a person with forbidden origin")
    void addBookToPersonWithWrongOrigin() {
        RequestSpecification addWrongSpec = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books/" + bookIdForTest,
                TestConfigs.ORIGIN_NOT_ALLOWED,
                tokenDto.getAccessToken()
        ).build();

        given(addWrongSpec)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .put()
                .then()
                .statusCode(403);
    }

    @Test
    @Order(3)
    @DisplayName("Should allow fetching books linked to person with allowed origin")
    void getPersonWithBooks() throws JsonProcessingException {
        validOriginSpecification = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(validOriginSpecification)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();
        
        PersonBookDTO foundPerson = objectMapper.readValue(content, PersonBookDTO.class);

        assertNotNull(foundPerson);
        assertEquals(person.getId(), foundPerson.getId());
        assertNotNull(foundPerson.getBooks());
        assertFalse(foundPerson.getBooks().isEmpty(), "Books collection should not be empty after the PUT execution");

        BookDTO legacyBook = foundPerson.getBooks().stream()
                .filter(b -> b.getId().equals(bookIdForTest))
                .findFirst()
                .orElse(null);

        assertNotNull(legacyBook, "The book with ID 1L must exist within the person's books list");
        assertEquals("Michael C. Feathers", legacyBook.getAuthor());
        assertEquals("Working effectively with legacy code", legacyBook.getTitle());
        assertEquals(49.00, legacyBook.getPrice());
        assertEquals(LocalDate.of(2017, 11, 29), legacyBook.getLaunchDate());
    }

    @Test
    @Order(4)
    @DisplayName("Should block fetching books linked to person with forbidden origin")
    void getPersonWithBooksWithWrongOrigin() {
        wrongOriginSpecification = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books",
                TestConfigs.ORIGIN_NOT_ALLOWED,
                tokenDto.getAccessToken()
        ).build();

        var content = given(wrongOriginSpecification)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get()
                .then()
                .statusCode(403)
                .extract()
                .body()
                .asString();

        assertEquals("Invalid CORS request", content);
    }
}