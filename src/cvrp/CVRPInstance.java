package cvrp;

import java.util.*;

/**
 * Klase, kas reprezentē CVRP (Capacitated Vehicle Routing Problem) uzdevuma instanci.
 * 
 * CVRP instance ietver:
 * - Depo (sākuma/beigu punkts visiem maršrutiem)
 * - Klientu kopu ar koordinātēm un pieprasījumiem
 * - Transportlīdzekļu ietilpību
 * 
 * Klase nodrošina:
 * - Kopējā pieprasījuma aprēķināšanu
 * - Minimālā transportlīdzekļu skaita novērtēšanu
 * - Uzdevuma īstenojamības pārbaudi
 */
public class CVRPInstance {
    private Customer depot;
    private List<Customer> customers;
    private double vehicleCapacity;
    
    /**
     * Konstruktors CVRP instances izveidošanai.
     * 
     * @param depot Depo (sākuma punkts)
     * @param customers Klientu saraksts
     * @param vehicleCapacity Transportlīdzekļa ietilpība
     */
    public CVRPInstance(Customer depot, List<Customer> customers, double vehicleCapacity) {
        this.depot = depot;
        this.customers = new ArrayList<>(customers);
        this.vehicleCapacity = vehicleCapacity;
    }
    
    /**
     * Aprēķina visu klientu kopējo pieprasījumu.
     * 
     * @return Kopējais pieprasījums visiem klientiem
     */
    public double getTotalDemand() {
        return customers.stream().mapToDouble(Customer::getDemand).sum();
    }
    
    /**
     * Aprēķina minimālo nepieciešamo transportlīdzekļu skaitu.
     * 
     * Izmanto formulu: ceil(total_demand / vehicle_capacity)
     * Šis ir teorētiskais apakšējais novērtējums - reāli var būt nepieciešami vairāk
     * transportlīdzekļu atkarībā no klientu izvietojuma.
     * 
     * @return Minimālais transportlīdzekļu skaits (apakšējā robeža)
     */
    public int getMinVehicles() {
        return (int) Math.ceil(getTotalDemand() / vehicleCapacity);
    }
    
    // Getteri
    public Customer getDepot() { return depot; }
    
    /**
     * Atgriež klientu sarakstu.
     * 
     * @return Jauns ArrayList ar klientiem
     */
    public List<Customer> getCustomers() { return new ArrayList<>(customers); }
    
    public double getVehicleCapacity() { return vehicleCapacity; }
    public int getNumCustomers() { return customers.size(); }
    
    /**
     * Atgriež instances tekstuālu aprakstu.
     */
    @Override
    public String toString() {
        return String.format("CVRP Instance: %d customers, capacity=%.1f, total_demand=%.1f", 
                           customers.size(), vehicleCapacity, getTotalDemand());
    }
}
