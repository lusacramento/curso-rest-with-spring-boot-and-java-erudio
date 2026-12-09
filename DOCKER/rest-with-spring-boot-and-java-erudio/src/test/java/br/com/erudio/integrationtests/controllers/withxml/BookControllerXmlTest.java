package br.com.erudio.integrationtests.controllers.withxml;

import br.com.erudio.config.TestConfigs;
import br.com.erudio.integrationtests.dto.PersonBookDTO;
import br.com.erudio.integrationtests.dto.BookDTO;
import br.com.erudio.integrationtests.dto.security.TokenDTO;
import br.com.erudio.integrationtests.dto.wrappers.xml.PagedModelBook;
import br.com.erudio.integrationtests.mocks.PersonBookMock;
import br.com.erudio.integrationtests.testcontainers.AbstractIntegrationTest;
import br.com.erudio.utils.auth.Authenticator;
import br.com.erudio.utils.specification.Specification;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BookControllerXmlTest extends AbstractIntegrationTest {

    private TokenDTO tokenDto;
    private RequestSpecification specification;
    private ObjectMapper objectMapper;
    private PersonBookDTO person;
    private final Long bookIdForTest = 1L; 

    @BeforeAll
    void setUp() throws JsonProcessingException {
        tokenDto = new TokenDTO();

        objectMapper = new XmlMapper();
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        person = PersonBookMock.mockPerson("Male");

        
        tokenDto = Authenticator.signin();

        RequestSpecification setupSpec = Specification.getSpecification(
                "/api/v1/person",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(setupSpec)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .body(objectMapper.writeValueAsString(person))
                .when()
                .post()
                .then()
                .statusCode(201)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .extract()
                .body()
                .asString();

        person = objectMapper.readValue(content, PersonBookDTO.class);
    }

    @Test
    @Order(1)
    @DisplayName("Should fetch person with empty books list initially in XML")
    void getPersonWithBooksInitiallyTest() throws JsonProcessingException {
        specification = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(specification)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .extract()
                .body()
                .asString();

        PersonBookDTO foundPerson = objectMapper.readValue(content, PersonBookDTO.class);

        assertNotNull(foundPerson.getId());
        assertEquals(person.getId(), foundPerson.getId());
        assertEquals(person.getFirstName(), foundPerson.getFirstName());

        
        assertTrue(foundPerson.getBooks() == null || foundPerson.getBooks().isEmpty(),
                "Books list should be empty or null before association in XML");
    }

    @Test
    @Order(2)
    @DisplayName("Should link a book to the person successfully in XML")
    void addBookToPersonTest() throws JsonProcessingException {
        RequestSpecification linkSpec = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books/" + bookIdForTest,
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(linkSpec)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .when()
                .put()
                .then()
                .statusCode(200)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .extract()
                .body()
                .asString();

        PersonBookDTO updatedPerson = objectMapper.readValue(content, PersonBookDTO.class);

        assertNotNull(updatedPerson);
        assertNotNull(updatedPerson.getBooks());
        assertFalse(updatedPerson.getBooks().isEmpty());

        boolean hasAssociatedBook = updatedPerson.getBooks().stream()
                .anyMatch(b -> b.getId().equals(bookIdForTest));
        assertTrue(hasAssociatedBook);
    }

    @Test
    @Order(3)
    @DisplayName("Should fetch person containing the newly linked book in XML")
    void getPersonWithBooksAfterLinkTest() throws JsonProcessingException {
        var content = given(specification)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .extract()
                .body()
                .asString();

        PersonBookDTO foundPerson = objectMapper.readValue(content, PersonBookDTO.class);

        assertNotNull(foundPerson.getId());
        assertEquals(person.getId(), foundPerson.getId());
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
    @DisplayName("Should remove the book link from person successfully in XML")
    void removeBookFromPersonTest() throws JsonProcessingException {
        RequestSpecification unlinkSpec = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books/" + bookIdForTest,
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        given(unlinkSpec)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .when()
                .delete()
                .then()
                .statusCode(204);
        
        var finalContent = given(specification)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        PersonBookDTO checkPerson = objectMapper.readValue(finalContent, PersonBookDTO.class);
        assertTrue(checkPerson.getBooks() == null || checkPerson.getBooks().isEmpty(),
                "The relationship should be physically unlinked in the database");
    }

    @Test
    @Order(5)
    @DisplayName("Should find all books paged in XML format")
    void findAllTest() throws JsonProcessingException {
        
        RequestSpecification bookBaseSpec = Specification.getSpecification(
                "/api/book",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(bookBaseSpec)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .queryParams("page", 0, "size", 5, "direction", "asc", "sort", "author")
                .when()
                .get()
                .then()
                .statusCode(200)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .extract()
                .body()
                .asString();

        PagedModelBook wrapper = objectMapper.readValue(content, PagedModelBook.class);
        assertNotNull(wrapper, "The XML PagedModelBook wrapper should be successfully deserialized");

        List<BookDTO> books = wrapper.getContent();
        assertNotNull(books, "The deserialized books collection from XML wrapper must not be null");
        assertFalse(books.isEmpty(), "The paged books content list should contain migration records");

        
        BookDTO bookOne = books.getFirst();
        assertNotNull(bookOne.getId());
        assertTrue(bookOne.getId() > 0);
        assertEquals("Craig Larman", bookOne.getAuthor());
        assertEquals(LocalDate.of(2018, 8, 14), bookOne.getLaunchDate());
        assertEquals(72.89, bookOne.getPrice());
        assertEquals("Agile and Iterative Development: A Manager’s Guide", bookOne.getTitle());

        
        BookDTO bookFour = books.get(3);
        assertNotNull(bookFour.getId());
        assertTrue(bookFour.getId() > 0);
        assertEquals("Craig Larman", bookFour.getAuthor());
        assertEquals(LocalDate.of(2015, 11, 15), bookFour.getLaunchDate());
        assertEquals(144.98, bookFour.getPrice());
        assertEquals("Agile and Iterative Development: A Manager’s Guide", bookFour.getTitle());
    }

    @Test
    @Order(6)
    @DisplayName("Should find books by author or title ignoring case in XML format")
    void findByAuthorOrTitle() throws JsonProcessingException {
        
        RequestSpecification searchSpec = Specification.getSpecification(
                "/api/book/findBookByAuthorOrTitle/{search}",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(searchSpec)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .pathParam("search", "steve")
                .queryParams(
                        "page", 0,
                        "size", 12,
                        "direction", "asc",
                        "sort", "author"
                )
                .when()
                .get()
                .then()
                .statusCode(200) 
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .extract()
                .body()
                .asString();

        PagedModelBook wrapper = objectMapper.readValue(content, PagedModelBook.class);
        assertNotNull(wrapper);

        List<BookDTO> books = wrapper.getContent();
        assertNotNull(books);
        assertFalse(books.isEmpty(), "Search results for 'steve' should not be empty");

        
        BookDTO firstBook = books.getFirst();
        assertNotNull(firstBook.getId());
        assertTrue(firstBook.getId() > 0);
        assertEquals("Steve Krug", firstBook.getAuthor());
        assertEquals(LocalDate.of(2004, 11, 2), firstBook.getLaunchDate());
        assertEquals(110.54, firstBook.getPrice());
        assertEquals("Don’t Make Me Think: A Common Sense Approach to Web Usability", firstBook.getTitle());

        BookDTO twelvethBook = books.get(11);
        assertNotNull(twelvethBook.getId());
        assertTrue(twelvethBook.getId() > 0);
        assertEquals("Steven S. Skiena", twelvethBook.getAuthor());
        assertEquals(LocalDate.of(1982, 10, 25), twelvethBook.getLaunchDate());
        assertEquals(111.51, twelvethBook.getPrice());
        assertEquals("The Algorithm Design Manual", twelvethBook.getTitle());
    }
}
