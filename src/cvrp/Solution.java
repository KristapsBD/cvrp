package cvrp;

import java.util.*;

/**
 * Solution class representing complete CVRP solution with multiple routes
 */
public class Solution {
    private List<Route> routes;
    private CVRPInstance instance;
    
    public Solution(CVRPInstance instance) {
        this.instance = instance;
        this.routes = new ArrayList<>();
    }
    
    public Solution(Solution other) {
        this.instance = other.instance;
        this.routes = new ArrayList<>();
        for (Route route : other.routes) {
            this.routes.add(new Route(route));
        }
    }
    
    public void addRoute(Route route) {
        routes.add(route);
    }
    
    public void removeRoute(Route route) {
        routes.remove(route);
    }
    
    public void removeEmptyRoutes() {
        routes.removeIf(Route::isEmpty);
    }
    
    /**
     * Calculate total distance of all routes
     */
    public double getTotalDistance() {
        return routes.stream().mapToDouble(Route::getTotalDistance).sum();
    }
    
    /**
     * Validate solution - check constraints
     */
    public boolean isValid() {
        // Check if all routes are valid (capacity constraints)
        if (!routes.stream().allMatch(Route::isValid)) {
            return false;
        }
        
        // Check if all customers are visited exactly once
        Set<Integer> visitedCustomers = new HashSet<>();
        for (Route route : routes) {
            for (Customer customer : route.getCustomers()) {
                if (!visitedCustomers.add(customer.getId())) {
                    return false; // Customer visited more than once
                }
            }
        }
        
        // Check if all customers are visited
        return visitedCustomers.size() == instance.getCustomers().size();
    }
    
    public List<Route> getRoutes() {
        return routes;
    }
    
    public int getVehicleCount() {
        return routes.size();
    }
    
    public CVRPInstance getInstance() {
        return instance;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Solution with ").append(routes.size()).append(" routes:\n");
        for (int i = 0; i < routes.size(); i++) {
            sb.append("Route ").append(i + 1).append(": ").append(routes.get(i).toString()).append("\n");
        }
        sb.append("Total Distance: ").append(String.format("%.2f", getTotalDistance()));
        sb.append(", Total Vehicles: ").append(getVehicleCount());
        return sb.toString();
    }
}
