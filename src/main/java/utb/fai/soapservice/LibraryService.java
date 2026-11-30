package utb.fai.soapservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import utb.fai.soapservice.Model.AuthorPersistent;
import utb.fai.soapservice.Model.BookPersistent;
import utb.fai.soapservice.Repository.AuthorRepository;
import utb.fai.soapservice.Repository.BookRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servis obsahujici aplikacni logiky pro praci s daty (knihy a autori)
 */
@Service
public class LibraryService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    public AuthorPersistent getAuthor(long authorId) {
        return authorRepository.findById(authorId).orElse(null);
    }

    public BookPersistent getBook(long bookId) {
        return bookRepository.findById(bookId).orElse(null);
    }

    public BookPersistent createBook(BookPersistent book) {
        if (book == null || book.getTitle() == null || book.getTitle().trim().isEmpty()
                || book.getAuthor() == null) {
            throw new IllegalArgumentException("Book title and author are required");
        }
        return bookRepository.save(book);
    }

    public void deleteBook(long bookId) {
        bookRepository.findById(bookId).ifPresent(bookRepository::delete);
    }

    public AuthorPersistent createAuthor(AuthorPersistent author) {
        if (author == null || !isOneWord(author.getName()) || !isOneWord(author.getSurname())) {
            throw new IllegalArgumentException("Author name and surname must contain exactly one non-empty word");
        }
        author.setName(author.getName().trim());
        author.setSurname(author.getSurname().trim());
        return authorRepository.save(author);
    }

    @Transactional
    public void deleteAuthor(long authorId) {
        authorRepository.findById(authorId).ifPresent(authorRepository::delete);
    }

    @Transactional
    public BookPersistent updateBook(long bookId, BookPersistent book) {
        BookPersistent existing = bookRepository.findById(bookId).orElse(null);
        if (existing == null) {
            return null;
        }
        if (book == null || book.getTitle() == null || book.getTitle().trim().isEmpty()
                || book.getAuthor() == null) {
            throw new IllegalArgumentException("Book title and author are required");
        }
        existing.setTitle(book.getTitle().trim());
        existing.setAuthor(book.getAuthor());
        return bookRepository.save(existing);
    }

    private boolean isOneWord(String value) {
        return value != null && value.trim().matches("\\S+") && value.trim().equals(value);
    }

}
