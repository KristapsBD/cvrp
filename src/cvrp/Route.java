package cvrp;

import java.util.*;

/**
 * Route class representing a single vehicle route
 */
public class Route {
    private List<Customer> customers;
    private CVRPInstance instance;
    
    public Route(CVRPInstance instance) {
        this.instance = instance;
        this.customers = new ArrayList<>();
    }
    
    public Route(Route other) {
        this.instance = other.instance;
        this.customers = new ArrayList<>(other.customers);
    }
    
    public void addCustomer(Customer customer) {
        customers.add(customer);
    }
    
    public void addCustomer(int index, Customer customer) {
        customers.add(index, customer);
    }
    
    public void removeCustomer(int index) {
        customers.remove(index);
    }
    
    public void removeCustomer(Customer customer) {
        customers.remove(customer);
    }
    
    /**
     * Calculate total distance of the route (depot -> customers -> depot)
     */
    public double getTotalDistance() {
        if (customers.isEmpty()) return 0.0;
        
        double distance = 0.0;
        Customer depot = instance.getDepot();
        
        // Depot to first customer
        distance += depot.distanceTo(customers.get(0));
        
        // Between customers
        for (int i = 0; i < customers.size() - 1; i++) {
            distance += customers.get(i).distanceTo(customers.get(i + 1));
        }
        
        // Last customer to depot
        distance += customers.get(customers.size() - 1).distanceTo(depot);
        
        return distance;
    }
    
    /**
     * Calculate total demand of all customers in the route
     */
    public double getTotalDemand() {
        return customers.stream().mapToDouble(Customer::getDemand).sum();
    }
    
    /**
     * Check if route respects vehicle capacity constraint
     */
    public boolean isValid() {
        return getTotalDemand() <= instance.getVehicleCapacity();
    }
    
    public boolean isEmpty() {
        return customers.isEmpty();
    }
    
    public int size() {
        return customers.size();
    }
    
    public Customer getCustomer(int index) {
        return customers.get(index);
    }
    
    public List<Customer> getCustomers() {
        return new ArrayList<>(customers);
    }
    
    public boolean contains(Customer customer) {
        return customers.contains(customer);
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Depot");
        for (Customer c : customers) {
            sb.append(" -> ").append(c.toString());
        }
        sb.append(" -> Depot");
        return sb.toString();
    }
}
