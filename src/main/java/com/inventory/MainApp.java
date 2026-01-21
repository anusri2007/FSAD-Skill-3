package com.inventory;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

public class MainApp {

    public static void main(String[] args) {

        // Insert additional products (run ONCE)
        insertMoreProducts();

        Session session = HibernateUtil.getSessionFactory().openSession();

        // ================= SORTING =================

        System.out.println("\n--- Products Sorted by Price (Ascending) ---");
        Query<Product> q1 =
                session.createQuery("FROM Product p ORDER BY p.price ASC", Product.class);
        q1.list().forEach(p ->
                System.out.println(p.getName() + " : " + p.getPrice()));

        System.out.println("\n--- Products Sorted by Price (Descending) ---");
        Query<Product> q2 =
                session.createQuery("FROM Product p ORDER BY p.price DESC", Product.class);
        q2.list().forEach(p ->
                System.out.println(p.getName() + " : " + p.getPrice()));

        System.out.println("\n--- Products Sorted by Quantity (Highest First) ---");
        Query<Product> q3 =
                session.createQuery("FROM Product p ORDER BY p.quantity DESC", Product.class);
        q3.list().forEach(p ->
                System.out.println(p.getName() + " : " + p.getQuantity()));

        // ================= PAGINATION =================

        System.out.println("\n--- First 3 Products ---");
        Query<Product> q4 = session.createQuery("FROM Product", Product.class);
        q4.setFirstResult(0);
        q4.setMaxResults(3);
        q4.list().forEach(p -> System.out.println(p.getName()));

        System.out.println("\n--- Next 3 Products ---");
        Query<Product> q5 = session.createQuery("FROM Product", Product.class);
        q5.setFirstResult(3);
        q5.setMaxResults(3);
        q5.list().forEach(p -> System.out.println(p.getName()));

        // ================= AGGREGATES =================

        Long totalProducts =
                session.createQuery("SELECT COUNT(p) FROM Product p", Long.class)
                        .getSingleResult();
        System.out.println("\nTotal Products: " + totalProducts);

        Long availableProducts =
                session.createQuery(
                        "SELECT COUNT(p) FROM Product p WHERE p.quantity > 0",
                        Long.class).getSingleResult();
        System.out.println("Products with Quantity > 0: " + availableProducts);

        Object[] minMax =
                session.createQuery(
                        "SELECT MIN(p.price), MAX(p.price) FROM Product p",
                        Object[].class).getSingleResult();
        System.out.println("Minimum Price: " + minMax[0]);
        System.out.println("Maximum Price: " + minMax[1]);

        // ================= GROUP BY =================

        System.out.println("\n--- Products Grouped by Description ---");
        List<Object[]> groupList =
                session.createQuery(
                        "SELECT p.description, COUNT(p) FROM Product p GROUP BY p.description",
                        Object[].class).list();

        for (Object[] row : groupList) {
            System.out.println(row[0] + " : " + row[1]);
        }

        // ================= WHERE =================

        System.out.println("\n--- Products with Price Between 100 and 1000 ---");
        Query<Product> q6 =
                session.createQuery(
                        "FROM Product p WHERE p.price BETWEEN :min AND :max",
                        Product.class);
        q6.setParameter("min", 100.0);
        q6.setParameter("max", 1000.0);
        q6.list().forEach(p -> System.out.println(p.getName()));

        // ================= LIKE =================

        System.out.println("\n--- Names Starting with 'B' ---");
        session.createQuery(
                "FROM Product p WHERE p.name LIKE 'B%'", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        System.out.println("\n--- Names Ending with 'r' ---");
        session.createQuery(
                "FROM Product p WHERE p.name LIKE '%r'", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        System.out.println("\n--- Names Containing 'oo' ---");
        session.createQuery(
                "FROM Product p WHERE p.name LIKE '%oo%'", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        System.out.println("\n--- Names with Length = 5 ---");
        session.createQuery(
                "FROM Product p WHERE LENGTH(p.name) = 5", Product.class)
                .list().forEach(p -> System.out.println(p.getName()));

        session.close();
        HibernateUtil.getSessionFactory().close();
    }

    // ================= INSERT EXTRA PRODUCTS =================
    private static void insertMoreProducts() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        session.persist(new Product("Pen", "Stationery", 10, 100));
        session.persist(new Product("Notebook", "Stationery", 50, 40));
        session.persist(new Product("MousePad", "Accessories", 150, 25));
        session.persist(new Product("Keyboard", "Electronics", 700, 15));
        session.persist(new Product("Bottle", "Accessories", 200, 0));
        session.persist(new Product("Bag", "Accessories", 1200, 5));

        tx.commit();
        session.close();
        System.out.println("Additional products inserted");
    }
}
