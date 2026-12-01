import java.util.*;

public class Main{
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        var card = new RateCard(0.10, 50.0);
        var lot = new ParkingLot(card);
        
        System.out.println("==============================");
        System.out.println("     SMART PARKING SYSTEM     ");
        System.out.println("==============================");

        boolean go = true;
        while(go){
            System.out.println("\n1. Park Vehicle");
            System.out.println("2. Release Slot & Bill");
            System.out.println("3. Show Slots");
            System.out.println("4. Show Slips & Queue");
            System.out.println("5. Add Slot");
            System.out.println("6. Summary");
            System.out.println("0. Exit");
            System.out.print("Option: ");

            int ch;
            try{
                ch = Integer.parseInt(sc.nextLine().trim());
            }catch(NumberFormatException e){
                System.out.println("Invalid number. Enter a number.");
                continue;
            }

            switch(ch){
                case 1 -> parkOpt(sc, lot);
                case 2 -> leaveOpt(sc, lot);
                case 3 -> showSlots(lot);
                case 4 -> showSlipsQueue(lot);
                case 5 -> addSlotOpt(sc, lot);
                case 6 -> showSummary(lot);
                case 0 -> go = false;
                default -> System.out.println("Invalid option.");
            }
        }
        sc.close();
    }

    static int readValidHour(Scanner sc, String prompt){
        while(true){
            System.out.print(prompt);
            try{
                int hr = Integer.parseInt(sc.nextLine().trim());
                if(hr < 0 || hr > 23){
                    throw new BadHourException("Invalid hour: " + hr + ". Hour must be between 0 and 23.");
                }
                return hr;
            }catch(NumberFormatException e){
                System.out.println("Invalid number. Enter an integer from 0 to 23.");
            }catch(BadHourException e){
                System.out.println(e.getMessage());
            }
        }
    }

    static String readNonEmpty(Scanner sc, String prompt){
        while(true){
            System.out.print(prompt);
            String val = sc.nextLine().trim();
            if(!val.isEmpty()){
                return val;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    static boolean readYesNo(Scanner sc, String prompt){
        while(true){
            System.out.print(prompt);
            String ans = sc.nextLine().trim().toLowerCase();
            if(ans.equals("y") || ans.equals("yes")){
                return true;
            }
            if(ans.equals("n") || ans.equals("no")){
                return false;
            }
            System.out.println("Enter y or n.");
        }
    }

    static BillRule readBillRule(Scanner sc){
        while(true){
            System.out.println("Select Billing Rate:");
            System.out.println("  1) Normal Rate (no change)");
            System.out.println("  2) Peak Hour (+25% extra)");
            System.out.println("  3) Discount (-15% off)");
            System.out.print("Rule (1-3): ");
            String r = sc.nextLine().trim();
            switch(r){
                case "1"->{
                    return amt->amt;
                }
                case "2"->{
                    return amt->amt * 1.25;
                }
                case "3"->{
                    return amt->amt * 0.85;
                }
                default -> System.out.println("Invalid rule. Choose 1, 2, or 3.");
            }
        }
    }

    static void parkOpt(Scanner sc, ParkingLot lot){
        System.out.println("1) Bike  2) Car  3) Truck");
        System.out.print("Type: ");
        String t = sc.nextLine().trim();

        VehicleType vt = switch(t){
            case "1" -> VehicleType.BIKE;
            case "2" -> VehicleType.CAR;
            case "3" -> VehicleType.TRUCK;
            default -> null;
        };

        if(vt == null){
            System.out.println("Invalid vehicle type.");
            return;
        }

        String plate = readNonEmpty(sc, "Plate Number: ");
        String owner = readNonEmpty(sc, "Owner: ");
        int hr = readValidHour(sc, "Entry hour (0-23): ");

        Vehicle v;
        if(vt == VehicleType.BIKE){
            v = new Bike(plate, owner);
        }else if(vt == VehicleType.CAR){
            boolean isEv = readYesNo(sc, "EV? (y/n): ");
            v = new Car(plate, owner, isEv);
        }else{
            v = new Truck(plate, owner);
        }

        try{
            Slip sl = lot.park(v, hr);
            System.out.println("Parked: " + sl);
        }catch(SamePlateException | NoSlotException e){
            System.out.println(e.getMessage());
        }finally{
            System.out.println("Free " + v.getType() + " slots left: " + lot.countFreeRec(lot.getSlots(), v.getType(), 0));
        }
    }

    static void showFilledSlotsAndSlips(ParkingLot lot){
        System.out.println("\n--- FILLED SLOTS ---");
        boolean anyFilled = false;
        for(Slot s:lot.getSlots()){
            if(s.getState() == SlotState.BOOKED){
                System.out.println(s);
                anyFilled = true;
            }
        }
        if(!anyFilled){
            System.out.println("No filled slots.");
        }

        System.out.println("--- ACTIVE SLIPS ---");
        if(lot.getSlips().isEmpty()){
            System.out.println("No active slips.");
        }else{
            for(Slip s:lot.getSlips().values()){
                System.out.println(s);
            }
        }
    }

    static void leaveOpt(Scanner sc, ParkingLot lot){
        if(lot.getSlips().isEmpty()){
            System.out.println("No active slips to release.");
            return;
        }

        showFilledSlotsAndSlips(lot);
        System.out.println();

        String id = readNonEmpty(sc, "Slip ID (e.g. P1): ");
        String key = id.toUpperCase();
        Slip existing = lot.getSlips().get(key);
        if(existing == null){
            System.out.println("Invalid slip: " + id);
            return;
        }

        int hr;
        while(true){
            hr = readValidHour(sc, "Exit hour (0-23): ");
            if(hr < existing.getStartHr()){
                System.out.println("Invalid hour: exit hour (" + hr + ") cannot be less than entry hour (" + existing.getStartHr() + ").");
            }else{
                break;
            }
        }

        BillRule rule = readBillRule(sc);

        try{
            System.out.println(lot.leave(id, hr, rule));
        }catch(BadSlipException | BadHourException e){
            System.out.println(e.getMessage());
        }
    }

    static void showSlots(ParkingLot lot){
        if(lot.getSlots().isEmpty()){
            System.out.println("No slots available.");
            return;
        }
        for(Slot s:lot.getSlots()){
            System.out.println(s);
        }
    }

    static void showSlipsQueue(ParkingLot lot){
        System.out.println("--- ACTIVE SLIPS ---");
        if(lot.getSlips().isEmpty()){
            System.out.println("No active slips.");
        }else{
            for(Slip s:lot.getSlips().values()){
                System.out.println(s);
            }
        }
        System.out.println("--- QUEUE ---");
        if(lot.getQueue().isEmpty()){
            System.out.println("Queue is empty.");
        }else{
            for(Vehicle v:lot.getQueue()){
                System.out.println(v);
            }
        }
    }

    static void addSlotOpt(Scanner sc, ParkingLot lot){
        String id = readNonEmpty(sc, "Slot ID: ");
        System.out.println("1) Bike  2) Car  3) Truck");
        System.out.print("Type: ");
        String t = sc.nextLine().trim();
        VehicleType vt = switch(t){
            case "1" -> VehicleType.BIKE;
            case "2" -> VehicleType.CAR;
            case "3" -> VehicleType.TRUCK;
            default -> null;
        };
        if(vt == null){
            System.out.println("Invalid vehicle type.");
            return;
        }
        try{
            lot.addSlotUnique(new Slot(id, vt));
            System.out.println("Added.");
        }catch(DuplicateSlotException e){
            System.out.println(e.getMessage());
        }
    }

    static void showSummary(ParkingLot lot){
        List<Slot> all = lot.getSlots();
        System.out.printf("Income     : Rs. %.2f%n", lot.getIncome());
        System.out.println("Total Free : " + ParkingLot.countFree(all));
        System.out.println("Free Bikes : " + lot.countFreeRec(all, VehicleType.BIKE, 0));
        System.out.println("Free Cars  : " + lot.countFreeRec(all, VehicleType.CAR, 0));
        System.out.println("Free Trucks: " + lot.countFreeRec(all, VehicleType.TRUCK, 0));
    }
}

enum VehicleType{
    BIKE(20.0),
    CAR(50.0),
    TRUCK(100.0);

    final double rate;

    VehicleType(double rate){
        this.rate = rate;
    }

    double getRate(){
        return rate;
    }
}

enum SlotState{
    FREE,
    BOOKED
}

class NoSlotException extends Exception{
    NoSlotException(String msg){
        super(msg);
    }
}

class BadSlipException extends Exception{
    BadSlipException(String msg){
        super(msg);
    }
}

class SamePlateException extends Exception{
    SamePlateException(String msg){
        super(msg);
    }
}

class BadHourException extends Exception{
    BadHourException(String msg){
        super(msg);
    }
}

class DuplicateSlotException extends Exception{
    DuplicateSlotException(String msg){
        super(msg);
    }
}

final class RateCard{
    final double evDiscount;
    final double truckCharge;

    RateCard(double evDiscount, double truckCharge){
        this.evDiscount = evDiscount;
        this.truckCharge = truckCharge;
    }

    double getEvDiscount(){
        return evDiscount;
    }

    double getTruckCharge(){
        return truckCharge;
    }
}

interface Chargeable{
    double calcBase(int hrs, RateCard card);
}

@FunctionalInterface
interface BillRule{
    double applyRule(double amt);
}

abstract class Vehicle implements Chargeable{
    String plate;
    String owner;
    final VehicleType type;

    Vehicle(String plate, String owner, VehicleType type){
        this.plate = plate.toUpperCase().trim();
        this.owner = owner.trim();
        this.type = type;
    }

    String getPlate(){
        return plate;
    }

    void setPlate(String plate){
        this.plate = plate.toUpperCase().trim();
    }

    String getOwner(){
        return owner;
    }

    void setOwner(String owner){
        this.owner = owner.trim();
    }

    VehicleType getType(){
        return type;
    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof Vehicle)) return false;
        Vehicle v = (Vehicle)o;
        return this.plate.equals(v.plate);
    }

    @Override
    public int hashCode(){
        return plate.hashCode();
    }

    @Override
    public String toString(){
        return "Plate Number: " + plate + " (" + type + ") - Owner: " + owner;
    }
}

class Bike extends Vehicle{
    Bike(String plate, String owner){
        super(plate, owner, VehicleType.BIKE);
    }

    @Override
    public double calcBase(int hrs, RateCard card){
        int h = (hrs < 1) ? 1 : hrs;
        return h * getType().getRate();
    }
}

class Car extends Vehicle{
    final boolean ev;

    Car(String plate, String owner){
        this(plate, owner, false);
    }

    Car(String plate, String owner, boolean ev){
        super(plate, owner, VehicleType.CAR);
        this.ev = ev;
    }

    boolean isEv(){
        return ev;
    }

    @Override
    public double calcBase(int hrs, RateCard card){
        int h = (hrs < 1) ? 1 : hrs;
        double fee = h * getType().getRate();
        return ev ? fee * (1.0 - card.getEvDiscount()) : fee;
    }

    @Override
    public String toString(){
        return super.toString() + (ev ? " [EV]" : "");
    }
}

final class Truck extends Vehicle{
    Truck(String plate, String owner){
        super(plate, owner, VehicleType.TRUCK);
    }

    @Override
    public double calcBase(int hrs, RateCard card){
        int h = (hrs < 1) ? 1 : hrs;
        return (h * getType().getRate()) + card.getTruckCharge();
    }
}

class Slot{
    final String id;
    final VehicleType allowed;
    SlotState state;
    Vehicle vehicle;

    Slot(String id, VehicleType allowed){
        this.id = id.toUpperCase().trim();
        this.allowed = allowed;
        this.state = SlotState.FREE;
    }

    String getId(){
        return id;
    }

    VehicleType getAllowed(){
        return allowed;
    }

    SlotState getState(){
        return state;
    }

    Vehicle getVehicle(){
        return vehicle;
    }

    void occupy(Vehicle v){
        this.vehicle = v;
        this.state = SlotState.BOOKED;
    }

    void vacate(){
        this.vehicle = null;
        this.state = SlotState.FREE;
    }

    @Override
    public String toString(){
        String p = (vehicle != null) ? vehicle.getPlate() : "NONE";
        return "Slot: " + id + " | Type: " + allowed + " | Status: " + state + " | Plate Number: " + p;
    }
}

class Slip{
    final String slipNo;
    final Vehicle vehicle;
    final Slot slot;
    final int startHr;

    Slip(String slipNo, Vehicle vehicle, Slot slot, int startHr){
        this.slipNo = slipNo;
        this.vehicle = vehicle;
        this.slot = slot;
        this.startHr = startHr;
    }

    String getSlipNo(){
        return slipNo;
    }

    Vehicle getVehicle(){
        return vehicle;
    }

    Slot getSlot(){
        return slot;
    }

    int getStartHr(){
        return startHr;
    }

    @Override
    public String toString(){
        return "Slip ID: " + slipNo + " | Slot: " + slot.getId() + " | Plate Number: " + vehicle.getPlate() + " | Entry Hour: " + startHr + ":00";
    }
}

class SlotBox<T extends Slot>{
    final List<T> list = new ArrayList<>();

    void add(T s){
        list.add(s);
    }

    List<T> getAll(){
        return list;
    }
}

class ParkingLot{
    final SlotBox<Slot> box = new SlotBox<>();
    final Map<String, Slip> slips = new HashMap<>();
    final Set<String> parkedPlates = new HashSet<>();
    final Queue<Vehicle> queue = new LinkedList<>();
    final RateCard card;
    int slipSeq = 1;
    double income = 0.0;

    ParkingLot(RateCard card){
        this.card = card;
        Slot[] defaults = {
            new Slot("B1", VehicleType.BIKE),
            new Slot("B2", VehicleType.BIKE),
            new Slot("C1", VehicleType.CAR),
            new Slot("C2", VehicleType.CAR),
            new Slot("T1", VehicleType.TRUCK)
        };
        addSlots(defaults);
    }

    void addSlots(Slot... items){
        for(Slot s:items){
            box.add(s);
        }
    }

    void addSlotUnique(Slot s) throws DuplicateSlotException{
        for(Slot existing:box.getAll()){
            if(existing.getId().equals(s.getId())){
                throw new DuplicateSlotException("Slot ID already exists: " + s.getId());
            }
        }
        box.add(s);
    }

    static int countFree(List<? extends Slot> list){
        int c = 0;
        for(Slot s:list){
            if(s.getState() == SlotState.FREE){
                c++;
            }
        }
        return c;
    }

    int countFreeRec(List<Slot> list, VehicleType vt, int idx){
        if(idx >= list.size()){
            return 0;
        }
        Slot s = list.get(idx);
        int add = (s.getAllowed() == vt && s.getState() == SlotState.FREE) ? 1 : 0;
        return add + countFreeRec(list, vt, idx + 1);
    }

    Slip park(Vehicle v, int startHr) throws SamePlateException, NoSlotException{
        String p = v.getPlate();
        if(parkedPlates.contains(p)){
            throw new SamePlateException("Already parked: " + p);
        }

        Slot freeSlot = null;
        for(Slot s:box.getAll()){
            if(s.getAllowed() == v.getType() && s.getState() == SlotState.FREE){
                freeSlot = s;
                break;
            }
        }

        if(freeSlot == null){
            queue.offer(v);
            throw new NoSlotException("No free " + v.getType() + " slot. Added to waiting queue (count: " + queue.size() + ").");
        }

        freeSlot.occupy(v);
        String code = "P" + (slipSeq++);
        Slip sl = new Slip(code, v, freeSlot, startHr);
        slips.put(code, sl);
        parkedPlates.add(p);
        return sl;
    }

    String leave(String slipNo, int endHr, BillRule rule) throws BadSlipException, BadHourException{
        String key = slipNo.toUpperCase().trim();
        Slip sl = slips.get(key);
        if(sl == null){
            throw new BadSlipException("Invalid slip: " + slipNo);
        }

        if(endHr < sl.getStartHr()){
            throw new BadHourException("Exit hour (" + endHr + ") cannot be earlier than entry hour (" + sl.getStartHr() + ").");
        }

        slips.remove(key);
        Vehicle v = sl.getVehicle();
        Slot s = sl.getSlot();
        parkedPlates.remove(v.getPlate());

        int hrs = endHr - sl.getStartHr();
        if(hrs < 1){
            hrs = 1;
        }

        double base = v.calcBase(hrs, card);
        double total = rule.applyRule(base);
        income += total;

        s.vacate();

        StringBuilder out = new StringBuilder();
        out.append("\n==============================\n");
        out.append("         PARKING BILL         \n");
        out.append("==============================\n");
        out.append("Slip ID      : ").append(sl.getSlipNo()).append('\n');
        out.append("Vehicle      : ").append(v).append('\n');
        out.append("Slot Freed   : ").append(s.getId()).append('\n');
        out.append("Hours Billed : ").append(hrs).append('\n');
        out.append(String.format("Total Amount : Rs. %.2f%n", total));
        out.append("==============================\n");

        serveQueue(s, endHr, out);
        return out.toString();
    }

    void serveQueue(Slot freed, int hr, StringBuilder out){
        int n = queue.size();
        for(int i = 0; i < n; i++){
            Vehicle qv = queue.poll();
            if(qv == null) break;
            if(qv.getType() == freed.getAllowed()){
                try{
                    Slip ns = park(qv, hr);
                    out.append("Queued vehicle ").append(qv.getPlate()).append(" assigned to Slot ").append(freed.getId()).append(" (Slip ID: ").append(ns.getSlipNo()).append(")\n");
                    return;
                }catch(SamePlateException | NoSlotException ignored){
                }
            }else{
                queue.offer(qv);
            }
        }
    }

    List<Slot> getSlots(){
        return box.getAll();
    }

    Map<String, Slip> getSlips(){
        return slips;
    }

    Queue<Vehicle> getQueue(){
        return queue;
    }

    double getIncome(){
        return income;
    }
}
