package br.com.erudio.integrationtests.controllers.withjson;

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
class PersonBookControllerJsonTest extends AbstractIntegrationTest {

    private TokenDTO tokenDto;
    private RequestSpecification specification;
    private ObjectMapper objectMapper;
    private PersonBookDTO person;
    private final Long bookIdForTest = 1L; 

    @BeforeAll
    void setUp() throws JsonProcessingException {
        tokenDto = new TokenDTO();

        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules(); 
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        person = PersonBookMock.mockPerson("Male");
        tokenDto = Authenticator.signin();

        RequestSpecification setupSpec = Specification.getSpecification(
                "/api/v1/person",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(setupSpec)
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
    @DisplayName("Should fetch person with empty books list initially")
    void getPersonWithBooksInitiallyTest() throws JsonProcessingException {
        specification = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(specification)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .extract()
                .body()
                .asString();

        PersonBookDTO foundPerson = objectMapper.readValue(content, PersonBookDTO.class);

        assertNotNull(foundPerson.getId());
        assertEquals(person.getId(), foundPerson.getId());
        assertEquals(person.getFirstName(), foundPerson.getFirstName());
        assertEquals(person.getLastName(), foundPerson.getLastName());
        assertTrue(foundPerson.getBooks().isEmpty(), "Books list should be empty before association");
    }

    @Test
    @Order(2)
    @DisplayName("Should link a book to the person successfully")
    void addBookToPersonTest() throws JsonProcessingException {
        
        RequestSpecification linkSpec = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books/" + bookIdForTest,
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(linkSpec)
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
        assertFalse(updatedPerson.getBooks().isEmpty());

        BookDTO linkedBook = updatedPerson.getBooks().stream()
                .filter(b -> b.getId().equals(bookIdForTest))
                .findFirst()
                .orElse(null);

        assertNotNull(linkedBook, "The linked book should be present in the PUT return payload");
        assertEquals("Michael C. Feathers", linkedBook.getAuthor());
        assertEquals("Working effectively with legacy code", linkedBook.getTitle());
    }

    @Test
    @Order(3)
    @DisplayName("Should fetch person containing the newly linked book")
    void getPersonWithBooksAfterLinkTest() throws JsonProcessingException {
        
        var content = given(specification)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .extract()
                .body()
                .asString();

        PersonBookDTO foundPerson = objectMapper.readValue(content, PersonBookDTO.class);

        assertNotNull(foundPerson.getId());
        assertEquals(person.getId(), foundPerson.getId());
        assertEquals(person.getFirstName(), foundPerson.getFirstName());
        assertNotNull(foundPerson.getBooks());
        assertEquals(1, foundPerson.getBooks().size());

        BookDTO legacyBook = foundPerson.getBooks().get(0);
        assertEquals(1L, legacyBook.getId());
        assertEquals("Michael C. Feathers", legacyBook.getAuthor());
        assertEquals("Working effectively with legacy code", legacyBook.getTitle());
        assertEquals(49.00, legacyBook.getPrice());
        assertEquals(LocalDate.of(2017, 11, 29), legacyBook.getLaunchDate());
    }

    @Test
    @Order(4)
    @DisplayName("Should remove the book link from person successfully")
    void removeBookFromPersonTest() throws JsonProcessingException {
        RequestSpecification unlinkSpec = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books/" + bookIdForTest,
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(unlinkSpec)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .delete()
                .then()
                .statusCode(204) 
                .extract()
                .body()
                .asString();

        
        if (content != null && !content.isBlank()) {
            PersonBookDTO unlinkedPerson = objectMapper.readValue(content, PersonBookDTO.class);
            assertNotNull(unlinkedPerson.getBooks());
            assertTrue(unlinkedPerson.getBooks().isEmpty(), "Books list should be empty on the DELETE response payload");
        }

        
        var finalContent = given(specification)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        PersonBookDTO checkPerson = objectMapper.readValue(finalContent, PersonBookDTO.class);
        assertTrue(checkPerson.getBooks().isEmpty(), "The person's book list should be verified as empty in the database");
    }
}