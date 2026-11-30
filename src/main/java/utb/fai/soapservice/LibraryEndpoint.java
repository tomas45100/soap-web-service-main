package utb.fai.soapservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import utb.fai.soapservice.Model.AuthorPersistent;
import utb.fai.soapservice.Model.BookPersistent;

import com.example.book_web_service.Author;
import com.example.book_web_service.Book;

import com.example.book_web_service.GetBookRequest;
import com.example.book_web_service.GetBookResponse;
import com.example.book_web_service.CreateBookRequest;
import com.example.book_web_service.CreateBookResponse;
import com.example.book_web_service.UpdateBookRequest;
import com.example.book_web_service.UpdateBookResponse;
import com.example.book_web_service.DeleteBookRequest;
import com.example.book_web_service.DeleteBookResponse;
import com.example.book_web_service.GetAuthorRequest;
import com.example.book_web_service.GetAuthorResponse;
import com.example.book_web_service.CreateAuthorRequest;
import com.example.book_web_service.CreateAuthorResponse;
import com.example.book_web_service.DeleteAuthorRequest;
import com.example.book_web_service.DeleteAuthorResponse;
import utb.fai.soapservice.Repository.AuthorRepository;


@Endpoint
public class LibraryEndpoint {
    private static final String NAMESPACE_URI = "http://example.com/book-web-service";

    @Autowired
    private LibraryService libraryService;

    @Autowired
    private AuthorRepository authorRepository;

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getBookRequest")
    @ResponsePayload
    public GetBookResponse getBook(@RequestPayload GetBookRequest request) {
        GetBookResponse response = new GetBookResponse();
        BookPersistent stored = libraryService.getBook(request.getBookId());
        if (stored == null) {
            throw new IllegalArgumentException("ERROR: Book not found: " + request.getBookId());
        }
        response.setBook(toSoapBook(stored));
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "createBookRequest")
    @ResponsePayload
    public CreateBookResponse createBook(@RequestPayload CreateBookRequest request) {
        validateBook(request.getBook());
        BookPersistent input = toPersistentBook(request.getBook());
        AuthorPersistent author = authorRepository.findById(request.getBook().getAuthorID()).orElse(null);
        if (author == null) {
            throw new IllegalArgumentException("Author does not exist");
        }
        input.setAuthor(author);
        BookPersistent stored = libraryService.createBook(input);
        CreateBookResponse response = new CreateBookResponse();
        response.setBook(toSoapBook(stored));
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "updateBookRequest")
    @ResponsePayload
    public UpdateBookResponse updateBook(@RequestPayload UpdateBookRequest request) {
        validateBook(request.getBook());
        AuthorPersistent author = authorRepository.findById(request.getBook().getAuthorID()).orElse(null);
        if (author == null) {
            throw new IllegalArgumentException("Author does not exist");
        }
        BookPersistent input = toPersistentBook(request.getBook());
        input.setAuthor(author);
        BookPersistent stored = libraryService.updateBook(request.getBookId(), input);
        if (stored == null) {
            throw new IllegalArgumentException("Book does not exist");
        }
        UpdateBookResponse response = new UpdateBookResponse();
        response.setBook(toSoapBook(stored));
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "deleteBookRequest")
    @ResponsePayload
    public DeleteBookResponse deleteBook(@RequestPayload DeleteBookRequest request) {
        libraryService.deleteBook(request.getBookId());
        DeleteBookResponse response = new DeleteBookResponse();
        response.setMessage("Book deleted");
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getAuthorRequest")
    @ResponsePayload
    public GetAuthorResponse getAuthor(@RequestPayload GetAuthorRequest request) {
        GetAuthorResponse response = new GetAuthorResponse();
        AuthorPersistent stored = libraryService.getAuthor(request.getAuthorId());
        if (stored == null) {
            throw new IllegalArgumentException("ERROR: Author not found: " + request.getAuthorId());
        }
        response.setAuthor(toSoapAuthor(stored));
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "createAuthorRequest")
    @ResponsePayload
    public CreateAuthorResponse createAuthor(@RequestPayload CreateAuthorRequest request) {
        validateAuthor(request.getAuthor());
        AuthorPersistent input = toPersistentAuthor(request.getAuthor());
        AuthorPersistent stored = libraryService.createAuthor(input);
        CreateAuthorResponse response = new CreateAuthorResponse();
        response.setAuthor(toSoapAuthor(stored));
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "deleteAuthorRequest")
    @ResponsePayload
    public DeleteAuthorResponse deleteAuthor(@RequestPayload DeleteAuthorRequest request) {
        libraryService.deleteAuthor(request.getAuthorId());
        DeleteAuthorResponse response = new DeleteAuthorResponse();
        response.setMessage("Author deleted");
        return response;
    }

    private void validateAuthor(Author author) {
        if (author == null
                || author.getName() == null || !author.getName().trim().matches("\\S+")
                || author.getSurname() == null || !author.getSurname().trim().matches("\\S+")
                || !author.getName().equals(author.getName().trim())
                || !author.getSurname().equals(author.getSurname().trim())) {
            throw new IllegalArgumentException("Author name and surname must be non-empty single words");
        }
    }

    private void validateBook(Book book) {
        if (book == null || book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Book title must not be empty");
        }
        if (!book.getTitle().equals(book.getTitle().trim())) {
            throw new IllegalArgumentException("Book title must not start or end with whitespace");
        }
    }

    private AuthorPersistent toPersistentAuthor(Author author) {
        AuthorPersistent result = new AuthorPersistent();
        result.setId(null);
        result.setName(author.getName().trim());
        result.setSurname(author.getSurname().trim());
        return result;
    }

    private Author toSoapAuthor(AuthorPersistent author) {
        Author result = new Author();
        result.setId(author.getId());
        result.setName(author.getName());
        result.setSurname(author.getSurname());
        return result;
    }

    private BookPersistent toPersistentBook(Book book) {
        BookPersistent result = new BookPersistent();
        result.setId(null);
        result.setTitle(book.getTitle().trim());
        return result;
    }

    private Book toSoapBook(BookPersistent book) {
        Book result = new Book();
        result.setId(book.getId());
        result.setTitle(book.getTitle());
        result.setAuthorID(book.getAuthor().getId());
        return result;
    }

}
