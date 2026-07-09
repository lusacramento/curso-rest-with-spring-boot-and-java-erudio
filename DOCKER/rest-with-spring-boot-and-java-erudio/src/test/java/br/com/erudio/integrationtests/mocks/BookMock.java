package br.com.erudio.integrationtests.mocks;

import br.com.erudio.integrationtests.dto.BookDTO;

import java.time.LocalDate;

public class BookMock {
    public static BookDTO mockBook() {
        BookDTO mockedBook = new BookDTO();

        mockedBook.setAuthor("George S Clason");
        mockedBook.setLaunchDate(LocalDate.of(2017, 11, 29));
        mockedBook.setPrice(69.26);
        mockedBook.setTitle("O homem mais rico da Babilônia");

        return mockedBook;
    }
}
