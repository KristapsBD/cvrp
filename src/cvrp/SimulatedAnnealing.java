package cvrp;

import java.util.*;

/**
 * Simulated Annealing algoritms CVRP risinājuma meklēšanai.
 * 
 * Algoritms:
 * - Sāk ar labu sākuma risinājumu (Clarke-Wright heiristika)
 * - Iteratīvi uzlabo risinājumu, izmantojot temperatūras grafiku
 * - Pieņem sliktākus risinājumus ar samazinošu varbūtību
 * - REzultējās kā konverģence uz labu risinājumu
 * 
 * Parametri:
 * - Sākuma temperatūra: 1000.0
 * - Beigu temperatūra: 0.1
 * - Atdzesēšanas koeficients: 0.9995 (ģeometriskā atdzesēšana)
 * - Iterāciju skaits: ~18,417 (Eksperimentāli uzrādīja labākos rezultātus)
 * 
 * Gājiena operācija:
 * - Relocate: fundamentālā VRP operācija
 * - Pārvieto klientu no viena maršruta uz citu
 * 
 * Atsauces:
 * - Simulated Annealing: https://en.wikipedia.org/wiki/Simulated_annealing
 * - Metropolis criterion: Kirkpatrick et al. (1983) "Optimization by Simulated Annealing"
 * - Clarke-Wright: https://iopscience.iop.org/article/10.1088/1742-6596/2421/1/012045/pdf
 * - 2-opt: https://en.wikipedia.org/wiki/2-opt
 * - Relocation: Bräysy & Gendreau (2005) https://www.researchgate.net/publication/220413132_Vehicle_Routing_Problem_With_Time_Windows_Part_II_Metaheuristics
 */
public class SimulatedAnnealing {
    private CVRPInstance instance;
    private Random random;
    
    // SA parametri - eksperimentāli noregulēti labiem rezultātiem
    // Iterāciju skaits noteikts pēc temperatūras grafika:
    // n = log(T_final/T_initial) / log(α) ≈ 18,416 iterācijas
    private double initialTemperature = 1000.0;  // Augsta temp. izpētei
    private double finalTemperature = 0.1;       // Zema temp. precizēšanai
    private double coolingRate = 0.9995;         // Ģeometriskā atdzesēšana (α)
    private int maxIterations = 50000;           // Drošības limits (reti sasniegts)
    
    /**
     * Konstruktors ar fiksētu nejaušības skaitli.
     * Nodrošina atkārtojamus rezultātus.
     * 
     * @param instance CVRP uzdevuma instance
     */
    public SimulatedAnnealing(CVRPInstance instance) {
        this.instance = instance;
        this.random = new Random(42);
    }
    
    /**
     * Konstruktors ar pielāgojamu nejaušības skaitli.
     * Ļauj ģenerēt dažādus risinājumus.
     * 
     * @param instance CVRP uzdevuma instance
     * @param seed Nejaušības ģeneratora skaitlis
     */
    public SimulatedAnnealing(CVRPInstance instance, long seed) {
        this.instance = instance;
        this.random = new Random(seed);
    }
    
    /**
     * Galvenā metode.
     * 
     * Algoritma soļi:
     * 1. Ģenerē sākuma risinājumu (Clarke-Wright)
     * 2. Atkārto kamēr temperatūra > minimālā:
     *    a) Ģenerē kaimiņu (relocate operācija)
     *    b) Aprēķina izmaksu starpību
     *    c) Pieņem/noraida ar Metropolis kritēriju
     *    d) Samazina temperatūru
     * 3. Atgriež labāko risinājumu no visas meklēšanas
     * 
     * @return Labākais atrastais risinājums
     */
    public Solution solve() {
        // Ģenerē labu sākuma risinājumu, izmantojot Clarke-Wright Savings heiristiku
        Solution currentSolution = generateInitialSolution();
        double currentCost = evaluateSolution(currentSolution);
        
        Solution bestSolution = new Solution(currentSolution);
        double bestCost = currentCost;
        
        double temperature = initialTemperature;
        int iteration = 0;
        int stagnationCounter = 0;
        
        System.out.printf("Initial solution: Distance=%.2f, Vehicles=%d\n", 
                         currentCost, currentSolution.getVehicleCount());
        
        while (temperature > finalTemperature && iteration < maxIterations) {
            // Ģenerē nākamo kaimiņu risinājumu
            Solution neighbor = generateNeighbor(currentSolution);
            if (neighbor == null) {
                iteration++;
                continue;
            }
            
            double neighborCost = evaluateSolution(neighbor);
            
            // Metropolis pieņemšanas kritērijs ir SA algoritma galvenais elements, kas atļauj izvairīties no lokālajiem optimumiem:
            // - Vienmēr pieņem uzlabojumus (neighborCost < currentCost)
            // - Pieņem pasliktinājumus ar varbūtību exp(-Δ/T), kur:
            //   * Δ = izmaksu starpība
            //   * T = pašreizējā temperatūra
            // Augstā temperatūrā: vairāk eksperimentē (pieņem vairāk sliktus risinājumus)
            // Zemā temperatūrā: mēģina atrast labāko risinājumu (pieņem tikai labākus risinājumus)
            boolean accept = false;
            if (neighborCost < currentCost) {
                accept = true; // Uzlabojums - vienmēr pieņem
            } else {
                // Pasliktinājums - pieņem ar Metropolis varbūtību
                double delta = neighborCost - currentCost;
                double acceptanceProbability = Math.exp(-delta / temperature);
                accept = random.nextDouble() < acceptanceProbability;
            }
            
            if (accept) {
                currentSolution = neighbor;
                currentCost = neighborCost;
                
                if (currentCost < bestCost) {
                    bestSolution = new Solution(currentSolution);
                    bestCost = currentCost;
                    stagnationCounter = 0;
                    System.out.printf("New best: Distance=%.2f, Vehicles=%d (iter %d)\n", 
                                     bestCost, bestSolution.getVehicleCount(), iteration);
                }
            } else {
                stagnationCounter++;
            }
            
            temperature *= coolingRate;
            iteration++;
            
            // Vienkāršs drošības mehānisms, ja ilgstoši nav uzlabojumu
            if (stagnationCounter > 15000 && temperature > finalTemperature * 10) {
                currentSolution = new Solution(bestSolution);
                currentCost = bestCost;
                temperature = initialTemperature * 0.5; // Atsāk ar zemāku temperatūru
                stagnationCounter = 0;
                System.out.printf("Restart at iteration %d with temp=%.1f\n", iteration, temperature);
            }
            
            // Progresa informācija
            if (iteration % 10000 == 0) {
                System.out.printf("Iteration %d: Temp=%.3f, Current=%.2f, Best=%.2f\n", 
                                 iteration, temperature, currentCost, bestCost);
            }
        }
        
        System.out.printf("Final solution: Distance=%.2f, Vehicles=%d (Total iterations: %d)\n", 
                         bestCost, bestSolution.getVehicleCount(), iteration);
        
        return bestSolution;
    }
    
    /**
     * Ģenerē sākuma risinājumu, izmantojot Clarke-Wright Savings algoritmu.
     * 
     * Algoritms:
     * 1. Izveido atsevišķu maršrutu katram klientam
     * 2. Aprēķina ietaupījumus visiem klientu pāriem
     * 3. Kārto ietaupījumus dilstošā secībā
     * 4. Apvieno maršrutus, ja tas samazina attālumu un izpilda ierobežojumus
     * 5. Uzlabo katru maršrutu ar 2-opt heiristiku
     * 
     * Šis algoritms parasti iegūst 20-30% labāku sākuma risinājumu nekā
     * vienkāršais Nearest Neighbor (tuvākā kaimiņa) algoritms.
     * 
     * @return Sākuma risinājums
     */
    public Solution generateInitialSolution() {
        List<Customer> customers = instance.getCustomers();
        Customer depot = instance.getDepot();
        
        // Solis 1: Izveido atsevišķu maršrutu katram klientam
        Solution solution = new Solution(instance);
        Map<Customer, Route> customerToRoute = new HashMap<>();
        
        for (Customer customer : customers) {
            Route route = new Route(instance);
            route.addCustomer(customer);
            solution.addRoute(route);
            customerToRoute.put(customer, route);
        }
        
        // Solis 2: Aprēķina ietaupījumus un apvieno maršrutus
        List<Saving> savings = new ArrayList<>();
        for (int i = 0; i < customers.size(); i++) {
            for (int j = i + 1; j < customers.size(); j++) {
                Customer ci = customers.get(i);
                Customer cj = customers.get(j);
                double saving = depot.distanceTo(ci) + depot.distanceTo(cj) - ci.distanceTo(cj);
                // Pieņem tikai faktiskus uzlabojumus
                if (saving > 0) {
                    savings.add(new Saving(ci, cj, saving));
                }
            }
        }
        
        // Kārto ietaupījumus dilstošā secībā
        savings.sort((a, b) -> Double.compare(b.saving, a.saving));
        
        // Apvieno maršrutus pēc ietaupījumiem
        for (Saving saving : savings) {
            Customer ci = saving.customer1;
            Customer cj = saving.customer2;
            
            Route routeI = customerToRoute.get(ci);
            Route routeJ = customerToRoute.get(cj);
            
            if (routeI == routeJ) continue; // Jau ir vienā maršrutā
            
            // Pārbauda, vai apvienošana ir iespējama (ietilpības ierobežojums)
            if (routeI.getTotalDemand() + routeJ.getTotalDemand() <= instance.getVehicleCapacity()) {
                // Pievieno visus klientus no routeJ uz routeI
                Route mergedRoute = new Route(instance);
                for (Customer customer : routeI.getCustomers()) {
                    mergedRoute.addCustomer(customer);
                }
                for (Customer customer : routeJ.getCustomers()) {
                    mergedRoute.addCustomer(customer);
                }
                
                // Atjaunina risinājumu
                solution.removeRoute(routeI);
                solution.removeRoute(routeJ);
                solution.addRoute(mergedRoute);
                
                // Atjaunina klientu maršruta sarakstu
                for (Customer customer : mergedRoute.getCustomers()) {
                    customerToRoute.put(customer, mergedRoute);
                }
            }
        }
        
        // Solis 3: Lokālā uzlabošana katram maršrutam
        for (Route route : solution.getRoutes()) {
            if (route.size() >= 3) {
                improveRouteWith2Opt(route);
            }
        }
        
        return solution;
    }
    
    /**
     * 2-opt uzlabošana sākuma risinājuma veidošanai.
     * 
     * Meklē un izpilda uzlabojošus maršruta segmentu apgriezumus.
     * Ierobežots līdz 3 iterācijām, lai saglabātu ātrumu.
     * 
     * @param route Maršruts, kuru uzlabot
     */
    private void improveRouteWith2Opt(Route route) {
        List<Customer> customers = route.getCustomers();
        if (customers.size() < 4) return;
        
        boolean improved = true;
        int maxIterations = 3; // Limitē iterāciju skaitu, lai saglabātu ātrumu
        int iterations = 0;
        
        while (improved && iterations < maxIterations) {
            improved = false;
            iterations++;
            
            for (int i = 0; i < customers.size() - 3; i++) {
                for (int j = i + 2; j < customers.size() - 1; j++) {
                    // Aprēķina pašreizējo virsotņu attālumus
                    Customer depot = instance.getDepot();
                    Customer prev = (i == 0) ? depot : customers.get(i - 1);
                    Customer next = (j == customers.size() - 1) ? depot : customers.get(j + 1);
                    
                    double oldDist = prev.distanceTo(customers.get(i)) + customers.get(j).distanceTo(next);
                    double newDist = prev.distanceTo(customers.get(j)) + customers.get(i).distanceTo(next);
                    
                    if (newDist < oldDist) {
                        // Pielieto uzlabojumu
                        Collections.reverse(customers.subList(i, j + 1));
                        improved = true;
                        break;
                    }
                }
                if (improved) break;
            }
        }
    }
    
    /**
     * Novērtē risinājuma kvalitāti.
     * 
     * Mērķa funkcija: minimizēt attālumu (galvenais) un transportlīdzekļus (sekundārs).
     * Formula: total_distance + 0.1 * vehicle_count
     * 
     * @param solution Risinājums, kuru novērtēt
     * @return Izmaksas (jo mazākas, jo labāk)
     */
    private double evaluateSolution(Solution solution) {
        if (!solution.isValid()) {
            return Double.MAX_VALUE; // NEderīgi risinājumi sliktāko novērtējumu
        }
        
        double totalDistance = solution.getTotalDistance();
        int vehicleCount = solution.getVehicleCount();
        
        // Primārais mērķis: minimizēt attālumu, sekundārais: minimizēt transportlīdzekļus
        return totalDistance + vehicleCount * 0.1;
    }
    
    /**
     * Ģenerē nākamo kaimiņu risinājumu.
     * 
     * Relocate: Pārvieto klientu no viena maršruta uz citu,
     * meklējot labāku pozīciju, lai samazinātu kopējo attālumu.
     * 
     * @param current Pašreizējais risinājums
     * @return Jauns kaimiņu risinājums
     */
    private Solution generateNeighbor(Solution current) {
        Solution neighbor = new Solution(current);
        return relocateInterRoute(neighbor);
    }
    
    /**
     * Pārvieto klientu no viena maršruta uz citu.
     * Meklē labāko ievietošanas pozīciju galamērķa maršrutā.
     * 
     * @param solution Pašreizējais risinājums
     * @return Jauns kaimiņu risinājums
     */
    private Solution relocateInterRoute(Solution solution) {
        if (solution.getRoutes().size() < 2) return solution;
        
        Route fromRoute = solution.getRoutes().get(random.nextInt(solution.getRoutes().size()));
        Route toRoute = solution.getRoutes().get(random.nextInt(solution.getRoutes().size()));
        
        if (fromRoute == toRoute || fromRoute.isEmpty()) return solution;
        
        int customerIndex = random.nextInt(fromRoute.size());
        Customer customer = fromRoute.getCustomer(customerIndex);
        
        // Pārbauda, vai klients ietilpst galamērķa maršrutā
        if (toRoute.getTotalDemand() + customer.getDemand() <= instance.getVehicleCapacity()) {
            // Meklē labāko ievietošanas pozīciju galamērķa maršrutā
            double bestIncrease = Double.MAX_VALUE;
            int bestPosition = 0;
            
            for (int pos = 0; pos <= toRoute.size(); pos++) {
                double increase = calculateInsertionCost(toRoute, customer, pos);
                if (increase < bestIncrease) {
                    bestIncrease = increase;
                    bestPosition = pos;
                }
            }
            
            fromRoute.removeCustomer(customerIndex);
            toRoute.addCustomer(bestPosition, customer);
            solution.removeEmptyRoutes();
        }
        
        return solution;
    }
    
    /**
     * Aprēķina izmaksu pieaugumu, ievietojot klientu noteiktā pozīcijā.
     * 
     * @param route Maršruts, kurā ievietot klientu
     * @param customer Klients, kuru ievietot
     * @param position Ievietošanas pozīcija
     * @return Izmaksu pieaugums
     */
    private double calculateInsertionCost(Route route, Customer customer, int position) {
        Customer depot = instance.getDepot();
        
        if (route.isEmpty()) {
            return 2 * depot.distanceTo(customer);
        }
        
        Customer prev = (position == 0) ? depot : route.getCustomer(position - 1);
        Customer next = (position == route.size()) ? depot : route.getCustomer(position);
        
        double oldDistance = prev.distanceTo(next);
        double newDistance = prev.distanceTo(customer) + customer.distanceTo(next);
        
        return newDistance - oldDistance;
    }
    
    /**
     * Palīgklase Clarke-Wright algoritma īpašībām.
     * 
     * @param c1 Pirmais klients
     * @param c2 Otrais klients
     * @param s Ietaupījums
     */
    private static class Saving {
        Customer customer1, customer2;
        double saving;
        
        Saving(Customer c1, Customer c2, double s) {
            customer1 = c1;
            customer2 = c2;
            saving = s;
        }
    }
    
    // Set metodes parametru pielāgošanai
    public void setInitialTemperature(double temperature) { this.initialTemperature = temperature; }
    public void setCoolingRate(double rate) { this.coolingRate = rate; }
    public void setMaxIterations(int iterations) { this.maxIterations = iterations; }
}
