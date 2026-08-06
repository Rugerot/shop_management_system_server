package com.shop.rmi.api;

import com.shop.model.Product;
import com.shop.model.Sale;
import com.shop.model.User;
import com.shop.model.Customer;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;


public interface ShopService extends Remote {
    // User Management
    public User login(String username, String password) throws RemoteException;
    public boolean registerUser(User user) throws RemoteException;
    public boolean validateOTP(String username, String enteredOTP) throws RemoteException;
    // Product Management
    public boolean addProduct(Product product) throws RemoteException;
    public boolean updateProduct(Product product) throws RemoteException;
    public boolean deleteProduct(int productId) throws RemoteException;
    public List<Product> getAllProducts() throws RemoteException;
    
    // Sales Management
    public String processSale(Sale sale) throws RemoteException;
    
    // Customer Management
    public boolean addCustomer(Customer customer) throws RemoteException;
    public List<Customer> getAllCustomers() throws RemoteException;
}