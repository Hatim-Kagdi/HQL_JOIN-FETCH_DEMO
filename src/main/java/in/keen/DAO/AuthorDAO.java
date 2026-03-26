package in.keen.DAO;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import in.keen.Entity.Author;
import in.keen.Entity.Book;
import in.keen.Util.HibernateUtil;

public class AuthorDAO {
	public boolean insertAuthorAndBook(Author author, List<String> listOfBooks) {
		Transaction t = null;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			t = session.beginTransaction();

			List<Book> books = new ArrayList<>();

			for (String bookName : listOfBooks) {
				Book book = new Book();

				book.setBookName(bookName);

				book.setAuthor(author);

				books.add(book);
			}

			author.setBooks(books);

			session.persist(author);

			t.commit();

			return true;

		} catch (Exception e) {
			if (t != null)
				t.rollback();
			e.printStackTrace();
			return false;
		}
	}

	public Author getAuthorAndBookById(int authorId) {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			String query = "SELECT a FROM Author a JOIN FETCH a.books WHERE a.authorId = :aId";
			return session.createQuery(query, Author.class).setParameter("aId", authorId).uniqueResult();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public boolean updateAuthorAndBook(Author author, int authorId) {
		Transaction t = null;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			t = session.beginTransaction();
			String hqlAuthor = "UPDATE Author a SET a.authorName = :newAuthorName WHERE a.authorId = :aId";
			int updateAuthor = session.createQuery(hqlAuthor).setParameter("newAuthorName", author.getAuthorName())
					.setParameter("aId", authorId).executeUpdate();

			for (Book b : author.getBooks()) {
				String hqlBooks = "UPDATE Book b set b.bookName = :newBookName WHERE b.bookId = :bId";
				int updateBook = session.createQuery(hqlBooks).setParameter("newBookName", b.getBookName())
						.setParameter("bId", b.getBookId()).executeUpdate();
			}
			t.commit();
			return true;
		} catch (Exception e) {
			if (t != null)
				t.rollback();
			e.printStackTrace();
			return false;
		}
	}

	public boolean deleteAuthorAndBook(int authorId) {
		Transaction t = null;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			t = session.beginTransaction();
			Author author = session.get(Author.class, authorId);
			
			if(author != null) {
			String hqlBook = "DELETE Book b WHERE b.author.authorId = :aId";
			int deleteBook = session.createQuery(hqlBook).setParameter("aId", authorId).executeUpdate();

			String hqlAuthor = "DELETE Author a WHERE a.authorId = :aId";
			int deleteAuthor = session.createQuery(hqlAuthor).setParameter("aId", authorId).executeUpdate();
			}
			
			t.commit();
			return true;
		} catch (Exception e) {
			if (t != null) t.rollback();
			e.printStackTrace();
			return false;
		}
	}
	
	public List<Author> getAuthorByNumberOfBooks(int numberOfBooks) {
		try(Session session = HibernateUtil.getSessionFactory().openSession()){
			//String hql = "SELECT a FROM Author a JOIN FETCH a.books b GROUP BY a.authorId HAVING COUNT(b) >= :n";
			String hql = "SELECT DISTINCT a FROM Author a JOIN FETCH a.books WHERE (SELECT COUNT(b) FROM a.books b) >= :n";
			return session.createQuery(hql, Author.class).setParameter("n",(long)numberOfBooks).list();
		}catch(Exception e) {
			e.printStackTrace();
			return null;
		}
	}
	
	public List<Object[]> getAuthorWithMaxBook(){
		try(Session session = HibernateUtil.getSessionFactory().openSession()){
			String query = "SELECT a,COUNT(b) FROM Author a JOIN a.books b GROUP BY a.authorId HAVING COUNT(b) = (SELECT MAX(size(a2.books)) FROM Author a2)";
			return session.createQuery(query).list();
		}catch(Exception e) {
			e.printStackTrace();
			return null;
		}
	}
	
	public List<Object[]> getAuthorWithMinBook(){
		try(Session session = HibernateUtil.getSessionFactory().openSession()){
			String query = "SELECT a,COUNT(b) FROM Author a JOIN a.books b GROUP BY a.authorId HAVING COUNT(b) = (SELECT MIN(size(a2.books)) FROM Author a2)";
			return session.createQuery(query).list();
		}catch(Exception e) {
			e.printStackTrace();
			return null;
		}
	}
}
