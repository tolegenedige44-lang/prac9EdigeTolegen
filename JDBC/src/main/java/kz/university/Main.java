package kz.university.db;

public class Main {
    public static void main(String[] args) {

        BookJdbcDao dao = new BookJdbcDao("jdbc:sqlite:books.db");

        dao.createTable();

        dao.save(new Book(0, "Java Basics", "111111", 5000));
        dao.save(new Book(0, "Spring Boot", "222222", 7000));
        dao.save(new Book(0, "Clean Code", "333333", 6000));

        System.out.println("Books saved successfully!");

        System.out.println(
                "Found book: " + dao.findByIsbn("222222")
        );
    }
}
