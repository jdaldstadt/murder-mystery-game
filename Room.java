import java.util.*;
/**
 *
 * Class: CS1122, L03
 * 
 * @author Hunter King, John Aldstadt, Danny Quist
 * @version 1.0
 */

public class Room {
    String name;
    String description;
    List<String> items;
    Map<String, Room> exits; 

    public Room(String name, String description) {
        this.name = name;
        this.description = description;
        this.items = new ArrayList<>();
        this.exits = new HashMap<>();
    }

    public void addExit(String direction, Room room) {
        exits.put(direction.toLowerCase(), room);
    }

    public void describe() {
        System.out.println("\n> " + name + " <");
        System.out.println(description);
        if (!items.isEmpty()) {
            System.out.println("Items here: " + String.join(", ", items));
        }
        System.out.print("Exits: ");
        System.out.println(String.join(", ", exits.keySet()));
    }
}
