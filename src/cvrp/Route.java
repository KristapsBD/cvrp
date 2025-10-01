package cvrp;

import java.util.*;

/**
 * Klase, kas reprezentē vienu transportlīdzekļa maršrutu CVRP uzdevumā.
 * 
 * Maršruts sastāv no:
 * - Klientu secības, kurus apmeklē viens transportlīdzeklis
 * - Sākas un beidzas depo
 * - Nedrīkst pārsniegt transportlīdzekļa ietilpību
 * 
 * Klase nodrošina:
 * - Kopējā attāluma aprēķināšanu (depo -> klienti -> depo)
 * - Kopējā pieprasījuma aprēķināšanu
 * - Ietilpības ierobežojuma pārbaudi
 */
public class Route {
    private List<Customer> customers;
    private CVRPInstance instance;
    
    /**
     * Konstruktors tukša maršruta izveidošanai.
     * 
     * @param instance CVRP uzdevuma instance (nepieciešama depo un ietilpības pārbaudei)
     */
    public Route(CVRPInstance instance) {
        this.instance = instance;
        this.customers = new ArrayList<>();
    }
    
    /**
     * Kopijas konstruktors.
     * Izveido jaunu maršrutu, kopējot esošo.
     * 
     * @param other Maršruts, kuru kopēt
     */
    public Route(Route other) {
        this.instance = other.instance;
        this.customers = new ArrayList<>(other.customers);
    }
    
    /**
     * Pievieno klientu maršruta beigās.
     * 
     * @param customer Klients, kuru pievienot
     */
    public void addCustomer(Customer customer) {
        customers.add(customer);
    }
    
    /**
     * Ievieto klientu noteiktā pozīcijā maršrutā.
     * 
     * @param index Pozīcija, kur ievietot (0 = sākums)
     * @param customer Klients, kuru ievietot
     */
    public void addCustomer(int index, Customer customer) {
        customers.add(index, customer);
    }
    
    /**
     * Izņem klientu no maršruta pēc indeksa.
     * 
     * @param index Klienta pozīcija maršrutā
     */
    public void removeCustomer(int index) {
        customers.remove(index);
    }
    
    /**
     * Aprēķina maršruta kopējo attālumu.
     * 
     * Attālums ietver:
     * - Ceļu no depo līdz pirmajam klientam
     * - Ceļus starp klientiem
     * - Ceļu no pēdējā klienta atpakaļ uz depo
     * 
     * @return Kopējais maršruta attālums
     */
    public double getTotalDistance() {
        if (customers.isEmpty()) return 0.0;
        
        double distance = 0.0;
        Customer depot = instance.getDepot();
        
        // Attālums no depo līdz pirmajam klientam
        distance += depot.distanceTo(customers.get(0));
        
        // Attālumi starp klientiem
        for (int i = 0; i < customers.size() - 1; i++) {
            distance += customers.get(i).distanceTo(customers.get(i + 1));
        }
        
        // Attālums no pēdējā klienta atpakaļ uz depo
        distance += customers.get(customers.size() - 1).distanceTo(depot);
        
        return distance;
    }
    
    /**
     * Aprēķina maršruta kopējo pieprasījumu.
     * 
     * @return Visu klientu pieprasījumu summa
     */
    public double getTotalDemand() {
        return customers.stream().mapToDouble(Customer::getDemand).sum();
    }
    
    /**
     * Pārbauda, vai maršruts atbilst ietilpības ierobežojumam.
     * 
     * @return true, ja kopējais pieprasījums nepārsniedz transportlīdzekļa ietilpību
     */
    public boolean isValid() {
        return getTotalDemand() <= instance.getVehicleCapacity();
    }
    
    /**
     * Pārbauda, vai maršruts ir tukšs.
     * 
     * @return true, ja maršrutā nav klientu
     */
    public boolean isEmpty() {
        return customers.isEmpty();
    }
    
    /**
     * Atgriež klientu skaitu maršrutā.
     * 
     * @return Klientu skaits
     */
    public int size() {
        return customers.size();
    }
    
    /**
     * Atgriež klientu pēc indeksa.
     * 
     * @param index Klienta pozīcija maršrutā
     * @return Klients dotajā pozīcijā
     */
    public Customer getCustomer(int index) {
        return customers.get(index);
    }
    
    /**
     * Atgriež visu klientu sarakstu.
     * 
     * @return Jauns ArrayList ar klientiem
     */
    public List<Customer> getCustomers() {
        return new ArrayList<>(customers);
    }
    
    /**
     * Atgriež maršruta tekstuālu reprezentāciju.
     * Formāts: Depot -> C1 -> C2 -> ... -> Depot
     */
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
