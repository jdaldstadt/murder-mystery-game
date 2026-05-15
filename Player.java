import java.io.Serializable;
import java.util.*;
/**
 *
 * Class: CS1122, L03
 * 
 * @author Hunter King, John Aldstadt, Danny Quist
 * @version 1.0
 */

public class Player implements Serializable {
    String currentRoomName;
    List<String> inventory;
    boolean isDead;
    int combo1 = -1;
    int combo2 = -1;
    int combo3 = -1;
    int combo4 = -1;
    int health = 100;
    int score = 0;
    int highScore = 0;
    
    public Player(String startRoomName) {
        this.currentRoomName = startRoomName;
        this.inventory = new ArrayList<>();
        this.isDead = false;
    }

    public boolean hasItem(String item) {
        return inventory.stream().anyMatch(i -> i.equalsIgnoreCase(item));
    }
}
