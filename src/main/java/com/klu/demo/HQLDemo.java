package com.klu.demo;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import com.klu.entity.Product;
import com.klu.util.HibernateUtil;

public class HQLDemo {

    public static void main(String[] args) {

        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();

        try {

            // 🔹 Run once to insert data
            // ProductDataLoader.loadSampleProducts(session);

            sortProductsByPriceAscending(session);
            sortProductsByPriceDescending(session);
            sortProductsByQuantityDescending(session);

            getFirstThreeProducts(session);
            getNextThreeProducts(session);

            countTotalProducts(session);
            countProductsInStock(session);

            findMinMaxPrice(session);

            filterProductsByPriceRange(session, 20.0, 100.0);

            findProductsStartingWith(session, "D");
            findProductsContaining(session, "Desk");

        } finally {
            session.close();
            factory.close();
        }
    }

    // 🔹 Sorting ASC
    public static void sortProductsByPriceAscending(Session session) {
        String hql = "FROM Product ORDER BY price ASC";
        List<Product> list = session.createQuery(hql, Product.class).list();

        System.out.println("\n=== Price ASC ===");
        list.forEach(System.out::println);
    }

    // 🔹 Sorting DESC
    public static void sortProductsByPriceDescending(Session session) {
        String hql = "FROM Product ORDER BY price DESC";
        List<Product> list = session.createQuery(hql, Product.class).list();

        System.out.println("\n=== Price DESC ===");
        list.forEach(System.out::println);
    }

    // 🔹 Quantity DESC
    public static void sortProductsByQuantityDescending(Session session) {
        String hql = "FROM Product ORDER BY quantity DESC";
        List<Product> list = session.createQuery(hql, Product.class).list();

        System.out.println("\n=== Quantity DESC ===");
        list.forEach(p -> System.out.println(p.getName() + " - " + p.getQuantity()));
    }

    // 🔹 Pagination (First 3)
    public static void getFirstThreeProducts(Session session) {
        Query<Product> query = session.createQuery("FROM Product", Product.class);
        query.setFirstResult(0);
        query.setMaxResults(3);

        System.out.println("\n=== First 3 Products ===");
        query.list().forEach(System.out::println);
    }

    // 🔹 Pagination (Next 3)
    public static void getNextThreeProducts(Session session) {
        Query<Product> query = session.createQuery("FROM Product", Product.class);
        query.setFirstResult(3);
        query.setMaxResults(3);

        System.out.println("\n=== Next 3 Products ===");
        query.list().forEach(System.out::println);
    }

    // 🔹 Count total
    public static void countTotalProducts(Session session) {
        Long count = session.createQuery("SELECT COUNT(*) FROM Product", Long.class)
                            .uniqueResult();

        System.out.println("\nTotal Products: " + count);
    }

    // 🔹 Count stock > 0
    public static void countProductsInStock(Session session) {
        Long count = session.createQuery(
                "SELECT COUNT(*) FROM Product WHERE quantity > 0", Long.class)
                .uniqueResult();

        System.out.println("Products in Stock: " + count);
    }

    // 🔹 Min & Max
    public static void findMinMaxPrice(Session session) {
        Object[] result = session.createQuery(
                "SELECT MIN(price), MAX(price) FROM Product", Object[].class)
                .uniqueResult();

        System.out.println("\nMin Price: " + result[0]);
        System.out.println("Max Price: " + result[1]);
    }

    // 🔹 Filter
    public static void filterProductsByPriceRange(Session session, double min, double max) {
        Query<Product> query = session.createQuery(
                "FROM Product WHERE price BETWEEN :min AND :max", Product.class);

        query.setParameter("min", min);
        query.setParameter("max", max);

        System.out.println("\nProducts between " + min + " and " + max);
        query.list().forEach(System.out::println);
    }

    // 🔹 LIKE (Starts With)
    public static void findProductsStartingWith(Session session, String prefix) {
        Query<Product> query = session.createQuery(
                "FROM Product WHERE name LIKE :pattern", Product.class);

        query.setParameter("pattern", prefix + "%");

        System.out.println("\nStarts with '" + prefix + "'");
        query.list().forEach(p -> System.out.println(p.getName()));
    }

    // 🔹 LIKE (Contains)
    public static void findProductsContaining(Session session, String text) {
        Query<Product> query = session.createQuery(
                "FROM Product WHERE name LIKE :pattern", Product.class);

        query.setParameter("pattern", "%" + text + "%");

        System.out.println("\nContains '" + text + "'");
        query.list().forEach(p -> System.out.println(p.getName()));
    }
}