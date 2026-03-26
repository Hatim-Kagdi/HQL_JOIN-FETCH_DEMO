package in.keen.HQL_JOIN_DEMO;

import in.keen.Entity.*;
import java.util.*;

import in.keen.DAO.AuthorDAO;
import in.keen.Entity.Author;

public class App {
	public static void main(String[] args) {
		try (Scanner sc = new Scanner(System.in)) {
			System.out.println("Welcome !");
			System.out.println("What operation would you like to perform.");
			System.out.println(
					"Enter 1 for insertion, 2 for Retrival, 3 for updation, 4 foe deletion and 5 for filtering, 6 for showing maximum and minimum books.");
			int op = sc.nextInt();
			sc.nextLine();

			if (op == 1) {
				// Operation 1 Persist
				System.out.println("You have chosen to insert data.");
				System.out.print("Enter Author Name:");
				String authorName = sc.nextLine();

				System.out.println("How many books does the author have ?");
				int numberOfBooks = sc.nextInt();
				sc.nextLine();
				List<String> listOfBooks = new ArrayList<>();

				for (int i = 1; i <= numberOfBooks; i++) {
					System.out.print("Enter Book " + i);
					String bookName = sc.nextLine();
					listOfBooks.add(bookName);
				}

				Author author = new Author();

				author.setAuthorName(authorName);

				AuthorDAO dao = new AuthorDAO();

				boolean success = dao.insertAuthorAndBook(author, listOfBooks);

				if (success) {
					System.out.print("Data inserted Successfully!");
				} else {
					System.out.print("Data not inserted!");
				}
			} else if (op == 2) {
				// Operation 2 Retrieve
				System.out.println("You hav chosen to View data.");
				System.out.print("Enter Author id :");
				int authorId = sc.nextInt();

				AuthorDAO dao = new AuthorDAO();

				Author author = dao.getAuthorAndBookById(authorId);

				if (author != null) {
					System.out.println("Author Name :" + author.getAuthorName());

					System.out.println("Books List:");
					int i = 1;
					for (Book b : author.getBooks()) {
						System.out.println(i++ + ") " + b.getBookName());
					}
				} else {
					System.out.print("Author Id is invalid!");
				}

			} else if (op == 3) {
				// Opeartion 3 Update
				System.out.println("You have chosen to update data.");
				System.out.print("Enter Author Id :");
				int authorId = sc.nextInt();
				sc.nextLine();

				AuthorDAO dao = new AuthorDAO();

				Author author = dao.getAuthorAndBookById(authorId);

				System.out.println("Current Name :" + author.getAuthorName());
				System.out.print("Enter new Name (Press enter to skip) :");
				String newAuthorName = sc.nextLine();
				if (!newAuthorName.isEmpty())
					author.setAuthorName(newAuthorName);

				int i = 1;
				for (Book bookName : author.getBooks()) {
					System.out.print("Cuurent Name of Book " + i++ + " : " + bookName.getBookName());
					System.out.print("Enter new Book Name(press enter to skip) :");
					String newBookName = sc.nextLine();
					if (!newBookName.isEmpty())
						bookName.setBookName(newBookName);
				}

				boolean success = dao.updateAuthorAndBook(author, authorId);

				if (success) {
					System.out.print("Data Updated Succesfully!");
				} else {
					System.out.print("Data not updated!");
				}

			} else if (op == 4) {
				// Opeartion 4 Delete
				System.out.print("You have chosen to delete.");
				System.out.print("Enter Author Id to delete :");
				int authorId = sc.nextInt();

				AuthorDAO dao = new AuthorDAO();

				boolean success = dao.deleteAuthorAndBook(authorId);

				if (success) {
					System.out.print("Data deleted successfully!");
				} else {
					System.out.print("Data not deleted!");
				}
			} else if (op == 5) {
				// Opeartion 5 Filter Data by Child
				System.out.println("You have chosen to filter ,it will filter author by number of books written.");
				System.out.print("Enter number :");
				int numberOfBooks = sc.nextInt();

				AuthorDAO dao = new AuthorDAO();

				List<Author> author = dao.getAuthorByNumberOfBooks(numberOfBooks);

				if (author != null && !author.isEmpty()) {
					System.out.print("The following author has more than " + numberOfBooks + " books");
					for (Author a : author) {
						System.out.println("Author Name : " + a.getAuthorName());
						int i = 1;
						for (Book b : a.getBooks()) {
							System.out.println("Book " + i++ + " Name :" + b.getBookName());
						}
						System.out.println("---------------------------");
					}
				} else {
					System.out.print("No Author has " + numberOfBooks + " number of books written.");
				}

			} else if (op == 6) {
				System.out.println("------Author Statistics--------");

				AuthorDAO dao = new AuthorDAO();

				List<Object[]> maxResult = dao.getAuthorWithMaxBook();
				System.out.println("Maximum Books written by ");
				for (Object[] row : maxResult) {
					Author a = (Author) row[0];
					Long count = (Long) row[1];
					System.out.println("Author Name :" + a.getAuthorName() + ", Total Books :" + count);
				}

				List<Object[]> minResult = dao.getAuthorWithMinBook();
				System.out.println("Minimum Books written by ");
				for (Object[] row : minResult) {
					Author a = (Author) row[0];
					Long count = (Long) row[1];
					System.out.println("Author Name :" + a.getAuthorName() + ", Total Books :" + count);
				}
			} else {
				System.out.print("Choose a valid operation!");
			}

		}
	}
}
