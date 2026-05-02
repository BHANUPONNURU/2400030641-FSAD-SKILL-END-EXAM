package com.klef.fsad.exam;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;
import org.hibernate.resource.transaction.spi.TransactionStatus;

public class ClientDemo {

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    public static void main(String[] args) {
        insertPayments();
        deleteByIdUsingNamedParameter(2);
        displayAllPayments();
        SESSION_FACTORY.close();
    }

    private static SessionFactory buildSessionFactory() {
        return new Configuration().configure().buildSessionFactory();
    }

    private static void insertPayments() {
        Transaction tx = null;

        try (Session session = SESSION_FACTORY.openSession()) {
            tx = session.beginTransaction();

            // merge makes repeated runs idempotent for fixed sample IDs (insert on first run, update later)
            session.merge(new Payment(1, "Aarav", new Date(), "SUCCESS", 1200.00, "UPI"));
            session.merge(new Payment(2, "Diya", new Date(), "PENDING", 800.00, "CARD"));
            session.merge(new Payment(3, "Kabir", new Date(), "SUCCESS", 500.00, "NETBANKING"));

            tx.commit();
            System.out.println("Records inserted successfully.");
        } catch (Exception e) {
            if (canRollback(tx)) {
                tx.rollback();
            }
            System.out.println("Insert failed: " + e.getMessage());
        }
    }

    private static void deleteByIdUsingNamedParameter(int paymentId) {
        Transaction tx = null;

        try (Session session = SESSION_FACTORY.openSession()) {
            tx = session.beginTransaction();

            String hql = "delete from PaymentEntity where id = :pid";
            Query<?> query = session.createQuery(hql);
            query.setParameter("pid", paymentId);

            int rows = query.executeUpdate();
            tx.commit();

            System.out.println("Rows deleted: " + rows);
        } catch (Exception e) {
            if (canRollback(tx)) {
                tx.rollback();
            }
            System.out.println("Delete failed: " + e.getMessage());
        }
    }

    private static void displayAllPayments() {
        try (Session session = SESSION_FACTORY.openSession()) {
            Query<Payment> query = session.createQuery("from PaymentEntity order by id", Payment.class);
            var payments = query.list();

            System.out.println("Current payment records:");
            for (Payment p : payments) {
                System.out.println(
                    "ID=" + p.getId() +
                    ", Name=" + p.getName() +
                    ", Date=" + p.getDate() +
                    ", Status=" + p.getStatus() +
                    ", Amount=" + p.getAmount() +
                    ", Method=" + p.getMethod()
                );
            }
        } catch (Exception e) {
            System.out.println("Display failed: " + e.getMessage());
        }
    }

    private static boolean canRollback(Transaction tx) {
        return tx != null && tx.getStatus() == TransactionStatus.ACTIVE;
    }

    @Entity(name = "PaymentEntity")
    @Table(name = "payment")
    public static class Payment {

        @Id
        @Column(name = "id")
        private int id;

        @Column(name = "name", nullable = false, length = 100)
        private String name;

        @Temporal(TemporalType.DATE)
        @Column(name = "pay_date", nullable = false)
        private Date date;

        @Column(name = "status", nullable = false, length = 30)
        private String status;

        @Column(name = "amount", nullable = false)
        private double amount;

        @Column(name = "method", nullable = false, length = 30)
        private String method;

        public Payment() {
        }

        public Payment(int id, String name, Date date, String status, double amount, String method) {
            this.id = id;
            this.name = name;
            this.date = date;
            this.status = status;
            this.amount = amount;
            this.method = method;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Date getDate() {
            return date;
        }

        public void setDate(Date date) {
            this.date = date;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public double getAmount() {
            return amount;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public String getMethod() {
            return method;
        }

        public void setMethod(String method) {
            this.method = method;
        }
    }
}
