package br.com.erudio.services;

import br.com.erudio.data.dto.BookDTO;
import br.com.erudio.exception.RequiredObjectIsNullException;
import br.com.erudio.model.Book;
import br.com.erudio.repository.BookRepository;
import br.com.erudio.utils.mocks.MockBook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.web.HateoasPageableHandlerMethodArgumentResolver;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MockitoExtension.class)
public class BookServiceTest {
    MockBook input;

    @InjectMocks
    private BookService service;

    @Mock
    BookRepository repository;

    @Mock
    PagedResourcesAssembler<BookDTO> assembler;

    @BeforeEach
    void setUp(){
        input = new MockBook();
    }

    @Test
    void findById() {
        Book beforePersistingBook = input.mockEntity(1);
        beforePersistingBook.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(beforePersistingBook));

        var persistedBook =  service.findById(1L);
        assertNotNull(persistedBook);
        assertNotNull(persistedBook.getId());
        assertNotNull(persistedBook.getLinks());

        var links = persistedBook.getLinks();

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("self")
                        && link.getHref().endsWith("/api/book/1")
                        && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("findAll")
                        && link.getHref().endsWith("/api/book?page=1&size=12&direction=asc")
                        && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("create")
                        && link.getHref().endsWith("/api/book")
                        && "POST".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("update")
                        && link.getHref().endsWith("/api/book")
                        && "PUT".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("delete")
                        && link.getHref().endsWith("/api/book/1")
                        && "DELETE".equals(link.getType())
                )
        );

        assertEquals(beforePersistingBook.getAuthor(), persistedBook.getAuthor());
        assertEquals(beforePersistingBook.getLaunchDate(), persistedBook.getLaunchDate());
        assertEquals(beforePersistingBook.getPrice(), persistedBook.getPrice());
        assertEquals(beforePersistingBook.getTitle(), persistedBook.getTitle());
    }
    
    @Test
    void findByAuthorOrTitle(){
        Book book = input.mockEntity(1);
        Pageable pageable = PageRequest.of(0, 3, Sort.by(Sort.Direction.ASC, "firstName"));

        Page<Book> page = mock(Page.class);
        List<Book> books = List.of(book);
        lenient().when(page.getContent()).thenReturn(books);

        when(repository.findByAuthorOrTitle("code", pageable)).thenReturn(page);

        BookDTO dto = input.mockDTO(1);
        // Assume links are added, or skip link checks for simplicity
        EntityModel<BookDTO> entityModel = EntityModel.of(dto);
        PagedModel<EntityModel<BookDTO>> pagedModel = mock(PagedModel.class);
        when(pagedModel.getContent()).thenReturn(List.of(entityModel));
        lenient().when(assembler.toModel(any(), any(Link.class))).thenReturn(pagedModel);

        var result = service.findByAuthorOrTitle("code", pageable);
        assertNotNull(result);
        assertNotNull(result.getContent());
        assertEquals(1, result.getContent().size());

        var em = result.getContent().iterator().next();
        var d = em.getContent();
        assertNotNull(d);
        assertEquals("Franz Fanon - 1", d.getAuthor());
        assertEquals(LocalDate.of(2020, 11, 29), d.getLaunchDate());
        assertEquals(66.1, d.getPrice());
        assertEquals("Peau noire, masques blancs - 1 edition", d.getTitle());
    }

    @Test
    void testCreateWithNullBook(){
        Exception exception = assertThrows(RequiredObjectIsNullException.class,
                () -> {
                    service.create(null);
                });

        String expectedMessage = "It is not allowed to persist a null object";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }

    @Test
    void create() {
        Book beforePersistingBook = input.mockEntity(1);;
        beforePersistingBook.setId(1L);
        BookDTO dto = input.mockDTO(1);


        when(repository.save(any(Book.class))).thenReturn(beforePersistingBook);

        var persistedBook = service.create(dto);
        assertNotNull(persistedBook);
        assertNotNull(persistedBook.getId());
        assertNotNull(persistedBook.getLinks());

        var links = persistedBook.getLinks();

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("self")
                        && link.getHref().endsWith("/api/book/1")
                        && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("findAll")
                        && link.getHref().endsWith("/api/book?page=1&size=12&direction=asc")
                        && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("create")
                        && link.getHref().endsWith("/api/book")
                        && "POST".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("update")
                        && link.getHref().endsWith("/api/book")
                        && "PUT".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("delete")
                        && link.getHref().endsWith("/api/book/1")
                        && "DELETE".equals(link.getType())
                )
        );

        assertEquals(beforePersistingBook.getAuthor(), persistedBook.getAuthor());
        assertEquals(beforePersistingBook.getLaunchDate(), persistedBook.getLaunchDate());
        assertEquals(beforePersistingBook.getPrice(), persistedBook.getPrice());
        assertEquals(beforePersistingBook.getTitle(), persistedBook.getTitle());
    }

    @Test
    void testUpdateWithNullBook(){
        Exception exception = assertThrows(RequiredObjectIsNullException.class,
                () -> {
                    service.update(null);
                });

        String expectedMessage = "It is not allowed to persist a null object";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }

    @Test
    void update() {
        Book beforePersistingBook = input.mockEntity(1);;
        beforePersistingBook.setId(1L);
        BookDTO dto = input.mockDTO(1);
        when(repository.findById(1L)).thenReturn(Optional.of(beforePersistingBook));
        when(repository.save(any(Book.class))).thenReturn(beforePersistingBook);

        var persistedBook = service.update(dto);
        assertNotNull(persistedBook);
        assertNotNull(persistedBook.getId());
        assertNotNull(persistedBook.getLinks());

        var links = persistedBook.getLinks();
        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("self")
                        && link.getHref().endsWith("/api/book/1")
                        && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("findAll")
                        && link.getHref().endsWith("/api/book?page=1&size=12&direction=asc")
                        && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("create")
                        && link.getHref().endsWith("/api/book")
                        && "POST".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("update")
                        && link.getHref().endsWith("/api/book")
                        && "PUT".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("delete")
                        && link.getHref().endsWith("/api/book/1")
                        && "DELETE".equals(link.getType())
                )
        );

        assertEquals(beforePersistingBook.getAuthor(), persistedBook.getAuthor());
        assertEquals(beforePersistingBook.getLaunchDate(), persistedBook.getLaunchDate());
        assertEquals(beforePersistingBook.getPrice(), persistedBook.getPrice());
        assertEquals(beforePersistingBook.getTitle(), persistedBook.getTitle());
    }

    @Test
    void delete() {
        Book book = input.mockEntity(1);
        book.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(book));

        service.delete(1L);
        verify(repository, times(1)).findById(anyLong());
        verify(repository, times(1)).delete(any(Book.class));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findAll() {
        List<Book> list = input.mockEntityList();
        Page<Book> page = new PageImpl<>(list);

        when(repository.findAll(any(Pageable.class))).thenReturn(page);

        PagedResourcesAssembler<Book> realAssembler = new PagedResourcesAssembler<>(
                new HateoasPageableHandlerMethodArgumentResolver(),
                UriComponentsBuilder.fromUriString("http://localhost/api").build()
        );

        org.springframework.test.util.ReflectionTestUtils.setField(service, "assembler", realAssembler);

        Pageable pageable = PageRequest.of(0, 12, Sort.by(Sort.Direction.ASC, "firstName"));
        var books = service.findAll(pageable);

        assertNotNull(books);
        assertNotNull(books.getContent());
        assertFalse(books.getContent().isEmpty());

        List<EntityModel<BookDTO>> booksList = books.getContent().stream().toList();

        var firstBook = booksList.getFirst().getContent();

        assertNotNull(firstBook);
        assertNotNull(firstBook.getLinks());

        assertEquals("Franz Fanon - 0", firstBook.getAuthor());
        assertEquals(LocalDate.of(2020, 11, 29), firstBook.getLaunchDate());
        assertEquals(65.1, firstBook.getPrice());
        assertEquals("Peau noire, masques blancs - 0 edition", firstBook.getTitle());

        var linksOfFirstBook = firstBook.getLinks();

        var selfLink = linksOfFirstBook.getLink("self");
        assertTrue(selfLink.isPresent(), "Link 'self' não encontrado");
        assertTrue(selfLink.get().getHref().endsWith("/api/book/0"));

        var findAllLink = linksOfFirstBook.getLink("findAll");
        assertTrue(findAllLink.isPresent(), "Link 'findAll' não encontrado");
        assertTrue(findAllLink.get().getHref().contains("/api/book?page="));

        var createLink = linksOfFirstBook.getLink("create");
        assertTrue(createLink.isPresent(), "Link 'create' não encontrado");
        assertTrue(createLink.get().getHref().endsWith("/api/book"));

        var updateLink = linksOfFirstBook.getLink("update");
        assertTrue(updateLink.isPresent(), "Link 'update' não encontrado");
        assertTrue(updateLink.get().getHref().endsWith("/api/book"));

        var deleteLink = linksOfFirstBook.getLink("delete");
        assertTrue(deleteLink.isPresent(), "Link 'delete' não encontrado");
        assertTrue(deleteLink.get().getHref().endsWith("/api/book/0"));

        var fourthBook = booksList.get(3).getContent();

        assertNotNull(fourthBook);
        assertNotNull(fourthBook.getId());
        assertNotNull(fourthBook.getLinks());

        assertEquals("Franz Fanon - 3", fourthBook.getAuthor());
        assertEquals(LocalDate.of(2020, 11, 29), fourthBook.getLaunchDate());
        assertEquals(65.1, fourthBook.getPrice());
        assertEquals("Peau noire, masques blancs - 3 edition", fourthBook.getTitle());


        var linksOfFourthBook = fourthBook.getLinks();

        var selfLink4 = linksOfFourthBook.getLink("self");
        assertTrue(selfLink4.isPresent(), "Link 'self' não encontrado");
        assertTrue(selfLink4.get().getHref().endsWith("/api/book/3"));

        var findAllLink4 = linksOfFourthBook.getLink("findAll");
        assertTrue(findAllLink4.isPresent(), "Link 'findAll' não encontrado");
        assertTrue(findAllLink4.get().getHref().contains("/api/book?page="));

        var createLink4 = linksOfFourthBook.getLink("create");
        assertTrue(createLink4.isPresent(), "Link 'create' não encontrado");
        assertTrue(createLink4.get().getHref().endsWith("/api/book"));

        var updateLink4 = linksOfFourthBook.getLink("update");
        assertTrue(updateLink4.isPresent(), "Link 'update' não encontrado");
        assertTrue(updateLink4.get().getHref().endsWith("/api/book"));

        var deleteLink4 = linksOfFourthBook.getLink("delete");
        assertTrue(deleteLink4.isPresent(), "Link 'delete' não encontrado");
        assertTrue(deleteLink4.get().getHref().endsWith("/api/book/3"));

        var seventhBook = booksList.get(6).getContent();

        assertNotNull(seventhBook);
        assertNotNull(seventhBook.getId());
        assertNotNull(seventhBook.getLinks());

        assertEquals("Franz Fanon - 6", seventhBook.getAuthor());
        assertEquals(LocalDate.of(2020, 11, 29), seventhBook.getLaunchDate());
        assertEquals(65.1, seventhBook.getPrice());
        assertEquals("Peau noire, masques blancs - 6 edition", seventhBook.getTitle());

        var linksOfSeventhBook = seventhBook.getLinks();

        var selfLink7 = linksOfSeventhBook.getLink("self");
        assertTrue(selfLink7.isPresent(), "Link 'self' não encontrado");
        assertTrue(selfLink7.get().getHref().endsWith("/api/book/6"));

        var findAllLink7 = linksOfSeventhBook.getLink("findAll");
        assertTrue(findAllLink7.isPresent(), "Link 'findAll' não encontrado");
        assertTrue(findAllLink7.get().getHref().contains("/api/book?page="));

        var createLink7 = linksOfSeventhBook.getLink("create");
        assertTrue(createLink7.isPresent(), "Link 'create' não encontrado");
        assertTrue(createLink7.get().getHref().endsWith("/api/book"));

        var updateLink7 = linksOfSeventhBook.getLink("update");
        assertTrue(updateLink7.isPresent(), "Link 'update' não encontrado");
        assertTrue(updateLink7.get().getHref().endsWith("/api/book"));

        var deleteLink7 = linksOfSeventhBook.getLink("delete");
        assertTrue(deleteLink7.isPresent(), "Link 'delete' não encontrado");
        assertTrue(deleteLink7.get().getHref().endsWith("/api/book/6"));

    }

    @Test
    void countTest(){
        when(repository.count()).thenReturn(9L);
        var count = service.count();
        assertEquals(9, count);
    }
}
