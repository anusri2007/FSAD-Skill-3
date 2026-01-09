package com.inventory;

import org.hibernate.Session;
import org.hibernate.Transaction;

public class MainApp {

    public static void main(String[] args) {

        // CREATE
        insertProduct(new Product("Laptop", "Dell i5", 55000, 10));
        insertProduct(new Product("Mouse", "Wireless", 800, 50));

        // READ
        getProduct(1);

        // UPDATE
        updateProduct(1, 60000, 8);

        // DELETE
        deleteProduct(2);
    }

    // Insert product
    private static void insertProduct(Product product) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        session.persist(product);

        tx.commit();
        session.close();
        System.out.println("Product inserted");
    }

    // Retrieve product by ID
    private static void getProduct(int id) {
        Session session = HibernateUtil.getSessionFactory().openSession();

        Product product = session.get(Product.class, id);
        if (product != null) {
            System.out.println(
                "Product: " + product.getName() +
                ", Price: " + product.getPrice()
            );
        } else {
            System.out.println("Product not found");
        }

        session.close();
    }

    // Update product
    private static void updateProduct(int id, double price, int quantity) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        Product product = session.get(Product.class, id);
        if (product != null) {
            product.setPrice(price);
            product.setQuantity(quantity);
            System.out.println("Product updated");
        }

        tx.commit();
        session.close();
    }

    // Delete product
    private static void deleteProduct(int id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        Product product = session.get(Product.class, id);
        if (product != null) {
            session.remove(product);
            System.out.println("Product deleted");
        }

        tx.commit();
        session.close();
    }
}
