package cvrp;

import java.util.*;

/**
 * CVRP Instance class containing problem data
 */
public class CVRPInstance {
    private Customer depot;
    private List<Customer> customers;
    private double vehicleCapacity;
    
    public CVRPInstance(Customer depot, List<Customer> customers, double vehicleCapacity) {
        this.depot = depot;
        this.customers = new ArrayList<>(customers);
        this.vehicleCapacity = vehicleCapacity;
    }
    
    /**
     * Calculate total demand of all customers
     */
    public double getTotalDemand() {
        return customers.stream().mapToDouble(Customer::getDemand).sum();
    }
    
    /**
     * Calculate minimum number of vehicles needed (lower bound)
     */
    public int getMinVehicles() {
        return (int) Math.ceil(getTotalDemand() / vehicleCapacity);
    }
    
    /**
     * Check if instance is feasible (no customer demand exceeds capacity)
     */
    public boolean isFeasible() {
        return customers.stream().allMatch(c -> c.getDemand() <= vehicleCapacity);
    }
    
    // Getters
    public Customer getDepot() { return depot; }
    public List<Customer> getCustomers() { return new ArrayList<>(customers); }
    public double getVehicleCapacity() { return vehicleCapacity; }
    public int getNumCustomers() { return customers.size(); }
    
    @Override
    public String toString() {
        return String.format("CVRP Instance: %d customers, capacity=%.1f, total_demand=%.1f", 
                           customers.size(), vehicleCapacity, getTotalDemand());
    }
}
