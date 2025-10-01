package cvrp;

/**
 * Klase, kas reprezentē klientu CVRP uzdevumā.
 * 
 * Katram klientam ir:
 * - Unikāls identifikators (ID)
 * - Koordinātes (x, y) 2D plaknē
 * - Pieprasījums (demand) - preces daudzums, kas jāpiegādā
 * 
 * Klase nodrošina attāluma aprēķināšanu starp klientiem,
 * izmantojot Eiklīda attālumu.
 */
public class Customer {
    private int id;
    private double x, y;
    private double demand;
    
    /**
     * Konstruktors jauna klienta izveidošanai.
     * 
     * @param id Klienta unikālais identifikators
     * @param x X koordināte
     * @param y Y koordināte
     * @param demand Pieprasījuma apjoms (vienībās)
     */
    public Customer(int id, double x, double y, double demand) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.demand = demand;
    }
    
    /**
     * Aprēķina Eiklīda attālumu līdz citam klientam.
     * 
     * Izmanto formulu: d = sqrt((x1-x2)^2 + (y1-y2)^2)
     * 
     * @param other Otrs klients
     * @return Attālums līdz dotajam klientam
     */
    public double distanceTo(Customer other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }
    
    // get metodes
    public int getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getDemand() { return demand; }
    
    @Override
    public String toString() {
        return "C" + id;
    }
    
    /**
     * Salīdzina divus klientus pēc ID.
     * Nepieciešams, lai izmantotu klientus kolekcijās.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Customer customer = (Customer) obj;
        return id == customer.id;
    }
    
    /**
     * Atgriež hash kodu, balstoties uz klienta ID.
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
