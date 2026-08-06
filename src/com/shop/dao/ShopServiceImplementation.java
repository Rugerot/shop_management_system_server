package com.shop.dao;

import com.shop.rmi.api.ShopService;
import com.shop.model.*;
import com.shop.util.HibernateUtil;
import com.shop.util.OTPService;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.Query;

public class ShopServiceImplementation extends UnicastRemoteObject implements ShopService {

    // Storage for OTPs: <Username, OTP_Code>
    private static final Map<String, String> otpStorage = new HashMap<>();

    public ShopServiceImplementation() throws RemoteException {
        super();
    }

    // ----------------------------------------------------
    // USER LOGIN & SECURITY (ActiveMQ + 2FA)
    // ----------------------------------------------------
    @Override
    public User login(String username, String password) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM User WHERE username = :user AND password = :pass");
            query.setParameter("user", username);
            query.setParameter("pass", password);
            User u = (User) query.uniqueResult();

            if (u != null) {
                // 1. Generate OTP
                String otp = OTPService.generateOTP();
                
                // 2. Send to ActiveMQ (Pass the Email from the User object!)
                // Make sure your database has a valid email for this user!
                OTPService.sendOTP(u.getEmail(), otp);
                
                // 3. Store in Memory
                otpStorage.put(u.getUsername(), otp);
                
                System.out.println("DEBUG: OTP generated for " + u.getUsername());
            }
            return u;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public boolean validateOTP(String username, String enteredOTP) throws RemoteException {
        if (otpStorage.containsKey(username)) {
            String actualOTP = otpStorage.get(username);
            if (actualOTP.equals(enteredOTP)) {
                otpStorage.remove(username);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean registerUser(User user) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(user);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    // ----------------------------------------------------
    // PRODUCT CRUD
    // ----------------------------------------------------
    @Override
    public boolean addProduct(Product product) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(product);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        } finally {
            session.close();
        }
    }
    
    @Override
    public boolean updateProduct(Product product) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.update(product);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public boolean deleteProduct(int productId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Product p = (Product) session.get(Product.class, productId);
            if (p != null) {
                session.delete(p);
                tx.commit();
                return true;
            }
            return false;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public List<Product> getAllProducts() throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("FROM Product").list();
        } finally {
            session.close();
        }
    }

    // ----------------------------------------------------
    // CUSTOMER MANAGEMENT
    // ----------------------------------------------------
    @Override
    public boolean addCustomer(Customer customer) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(customer);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public List<Customer> getAllCustomers() throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("FROM Customer").list();
        } finally {
            session.close();
        }
    }

    // ----------------------------------------------------
    // SALES TRANSACTION
    // ----------------------------------------------------
    @Override
    public String processSale(Sale sale) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            // 1. Check Stock
            for (SaleItem item : sale.getItems()) {
                Product dbProduct = (Product) session.get(Product.class, item.getProduct().getProductId());
                
                if (dbProduct.getStockQuantity() < item.getQuantity()) {
                    throw new Exception("Insufficient Stock for: " + dbProduct.getName());
                }
                
                // 2. Reduce Stock
                dbProduct.setStockQuantity(dbProduct.getStockQuantity() - item.getQuantity());
                session.update(dbProduct);
                
                // Link items
                item.setProduct(dbProduct);
                item.setSale(sale);
            }

            // 3. Save Sale
            session.save(sale);
            
            tx.commit();
            return "Success";
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return "Transaction Failed: " + e.getMessage();
        } finally {
            session.close();
        }
    }
}