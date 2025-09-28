package cvrp;

/**
 * Customer class representing a delivery point with coordinates and demand
 */
public class Customer {
    private int id;
    private double x, y;
    private double demand;
    
    public Customer(int id, double x, double y, double demand) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.demand = demand;
    }
    
    /**
     * Calculate Euclidean distance to another customer
     */
    public double distanceTo(Customer other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }
    
    // Getters
    public int getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getDemand() { return demand; }
    
    @Override
    public String toString() {
        return "C" + id;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Customer customer = (Customer) obj;
        return id == customer.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
