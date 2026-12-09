package br.com.erudio.repository;

import br.com.erudio.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;


@Repository
public interface BookRepository extends JpaRepository<Book, Long>{

    @Query("SELECT b FROM Book b WHERE LOWER(b.author) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Book> findByAuthorOrTitle(@Param("search") String search, Pageable pageable);
}
