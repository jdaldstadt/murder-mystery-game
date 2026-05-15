import java.util.*;
import java.io.*;
/**
 *
 * Class: CS1122, L03
 * 
 * @author Hunter King, John Aldstadt, Danny Quist
 * @version 1.0
 */

public class Game {
    Map<String, Room> rooms;
    Player player;
    Scanner scanner;
Random random = new Random();

String stationaryMonsterRoom = "Guest Bedroom";
String stationaryMonsterName = "Ghost";

String roamingMonsterRoom = "Library";
String roamingMonsterName = "Shadow";

int highScore = 0;

    public Game() {
        scanner = new Scanner(System.in);
        setupRooms();
        player = new Player("Entrance Room");
    }

    private void setupRooms() {
        rooms = new LinkedHashMap<>();

        Room entrance = new Room("Entrance Room",
            "You stand in the mansion's entrance, with an intricately woven " +
            "welcome mat at your feet. Muddy boots sit by the door. A hallway"+
            " leads south to the Living Room.");
        entrance.items.add("boots");

        Room living = new Room("Living Room",
            "A spacious living room is littered with shards of broken glass " +
            "across the floor. They are dangerous without protection.\n" +
            "Exits lead north to the Entrance Room, west to the Sport Court," +
            "and east to the Library.\n" +
            "Also, a passage south leads to the Kitchen.");
        living.items.add("broken glass");

        Room sportCourt = new Room("Sport Court",
            "An indoor sport court with hardwood floors and a basketball hoop"+
            " contains a football spinning in the middle, looking very " +
            "ominous.\n" +
            "East leads back to the Living Room. South leads to the " +
            "Game Room.");
        sportCourt.items.add("football");

        Room library = new Room("Library",
            "Shelves of dusty and old books line the walls. The victim's " +
            "journal sits open on a coffee table, next to a glass of wine " +
            "with lipstick on the edge.\n" +
            "West leads back to the Living Room. South leads to the " +
            "Guest Bedroom.");
        library.items.add("journal");

        Room gameRoom = new Room("Game Room",
            "A rec room full of board games and a pool table is lit up by a " +
            "TV with a sticky note placed in the middle.\n" +
            "North leads to the Sport Court. East leads to the Kitchen. " +
            "South leads to the Bathroom.");
        gameRoom.items.add("sticky note");

        Room kitchen = new Room("Kitchen",
            "The kitchen smells like copper. A bloody knife, a key piece of " +
            "evidence, rests on the counter.\n" +
            "West leads to the Game Room. East leads to the Guest Bedroom. " +
            "North leads to the Living Room.");
        kitchen.items.add("bloody knife");

        Room guestBedroom = new Room("Guest Bedroom",
            "A tidy guest room with a well-made bed displays a pair of latex "+
            "gloves resting on the nightstand.\n" +
            "North leads to the Library. West leads to the Kitchen. South " +
            "leads to the Master Bedroom.");
        guestBedroom.items.add("gloves");

        Room bathroom = new Room("Bathroom",
            "A small bathroom contains the sounds of a shower. There is a " +
            "combination lock on a cabinet that is missing one digit.\n" +
            "North leads back to the Game Room.");
        bathroom.items.add("combo lock");

        Room masterBedroom = new Room("Master Bedroom", "");

        entrance.addExit("south", living);
        living.addExit("north", entrance);
        living.addExit("west", sportCourt);
        living.addExit("east", library);
        living.addExit("south", kitchen);
        sportCourt.addExit("east", living);
        sportCourt.addExit("south", gameRoom);
        library.addExit("west", living);
        library.addExit("south", guestBedroom);
        gameRoom.addExit("north", sportCourt);
        gameRoom.addExit("east", kitchen);
        gameRoom.addExit("south", bathroom);
        kitchen.addExit("west", gameRoom);
        kitchen.addExit("east", guestBedroom);
        kitchen.addExit("north", living);
        guestBedroom.addExit("north", library);
        guestBedroom.addExit("west", kitchen);
        guestBedroom.addExit("south", masterBedroom);
        bathroom.addExit("north", gameRoom);
        masterBedroom.addExit("north", guestBedroom);

        rooms.put("Entrance Room", entrance);
        rooms.put("Living Room", living);
        rooms.put("Sport Court", sportCourt);
        rooms.put("Library", library);
        rooms.put("Game Room", gameRoom);
        rooms.put("Kitchen", kitchen);
        rooms.put("Guest Bedroom", guestBedroom);
        rooms.put("Bathroom", bathroom);
        rooms.put("Master Bedroom", masterBedroom);
    }

    public void run() {
        System.out.println("DETECTIVE QUIST: THE HONOLULU MANSION MYSTERY");
        System.out.println("You are Detective John 'King' Quist of the " +
                "Honolulu PD.");
        System.out.println("A gruesome murder was committed in this " +
                "beachside mansion.");
        System.out.println("The serial killer was sloppy this time and left " +
                "some clues.");
        System.out.println("Your goal: find the murder weapon and discover " +
                "the body.");
        System.out.println("Collect the 4-digit combo needed to unlock the  " +
                "Master Bedroom.");
        System.out.println("Type HELP for a list of commands.\n");

        currentRoom().describe();

        while (true) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;

            String[] parts = input.split("\\s+", 2);
            String command = parts[0].toUpperCase();
            String argument;
            if (parts.length > 1) {
                argument = parts[1];
            }
            else {
                argument = "";
            }

            switch (command) {
                case "GO":       cmdGo(argument); break;
                case "GET":      cmdGet(argument); break;
                case "DROP":     cmdDrop(argument); break;
                case "LOOK":     currentRoom().describe(); break;
                case "INVENTORY":
                case "INV":      cmdInventory(); break;
                case "USE":      cmdUse(argument); break;
                case "SAVE":     cmdSave(); break;
                case "RESTORE":  cmdRestore(); break;
                case "HELP":     cmdHelp(); break;
                case "QUIT":
                case "EXIT":
                    System.out.println("Thanks for playing, Detective. " +
                            "See you next time.");
                    return;
                default:
                    System.out.println("Undefined command. Type HELP for " +
                            "the command list.");
            }
            showMonstersInRoom();
            checkMonsterEncounter();
            if (player.isDead) return;
        }
    }

    private Room currentRoom() {
        return rooms.get(player.currentRoomName);
    }

    private void cmdGo(String direction) {
        if (direction.isEmpty()) { System.out.println("Go where?"); return; }

        Room current = currentRoom();
        Room next = current.exits.get(direction.toLowerCase());
        if (next == null) {
            System.out.println("You can't go that way.");
            return;
        }

        if (next.name.equals("Living Room") && !player.hasItem("boots")) {
            System.out.println("You step into the Living Room and cut your " +
                    "feet badly on broken glass.");
            System.out.println("You bleed out from your wounds.");
            player.isDead = true;
            return;
        }

        if (next.name.equals("Master Bedroom")) {
            if (player.combo1 < 0 || player.combo2 < 0 || player.combo3 < 0 ||
                    player.combo4 < 0) {
                System.out.println("The door is locked. You need all 4 " +
                        "combination digits first.");
                System.out.println("Digits collected so far: " +
                        comboStatus());
                return;
            }
            if(!player.hasItem("bloody knife")) {
                System.out.println("You have the combination, but you " +
                        "haven't found the murder weapon yet.");
                System.out.println("Find the bloody knife before entering " +
                        "the Master Bedroom.");
                return;
            }
            System.out.printf("You enter the combination: %d%d%d%d%n",
                player.combo1, player.combo2, player.combo3, player.combo4);
            System.out.println("*CLICK* The lock opens!");
            player.currentRoomName = next.name;
            next.describe();
            triggerWin();
            return;
        }

        player.currentRoomName = next.name;
        next.describe();
        moveRoamingMonster();
        if (player.isDead) return;
    }

    private void cmdGet(String item) {
        if (item.isEmpty()) { System.out.println("Get what?"); return; }
        Room room = currentRoom();

        if (item.equalsIgnoreCase("bloody knife") || 
                item.equalsIgnoreCase("knife")) {
            if (!player.hasItem("gloves")) {
                System.out.println("You grab the knife with your bare hands, "+
                        "contaminating the forensic evidence.");
                System.out.println("The case is ruined and you are " +
                        "immediately fired.");
                player.isDead = true;
                return;
            }
        }

        String found = findItem(room.items, item);
        if (found == null) {
            System.out.println("There's no " + item + " here.");
            return;
        }
        room.items.remove(found);
        player.inventory.add(found);
        System.out.println("You pick up the " + found + ".");
    }

    private void cmdDrop(String item) {
        if (item.isEmpty()) { System.out.println("Drop what?"); return; }
        String found = findItem(player.inventory, item);
        if (found == null) { 
            System.out.println("You don't have that."); return; }
        player.inventory.remove(found);
        currentRoom().items.add(found);
        System.out.println("You drop the " + found + ".");
    }

    private void cmdInventory() {
        if (player.inventory.isEmpty()) {
            System.out.println("You're not carrying anything.");
        } else {
            System.out.println("You are carrying: " +
                    String.join(", ", player.inventory));
        }
        System.out.println("Combo digits: " + comboStatus());
        System.out.println("Health: " + player.health);
        System.out.println("Score: " + player.score);
        System.out.println("Highscore: " + player.highScore);
    }

    private void cmdUse(String item) {
        if (item.isEmpty()) { System.out.println("Use what?"); return; }
        String roomName = player.currentRoomName;

        if (item.equalsIgnoreCase("combo lock") &&
                roomName.equals("Bathroom")) {
            if (!player.hasItem("combo lock")) {
                System.out.println("You need to GET the combo lock first.");
                return;
            }
            if (player.combo1 >= 0) { 
                System.out.println("You already solved the combo lock  " +
                        "(digit: " + player.combo1 + ")."); return; }
            System.out.println("The lock is missing one digit between 1 " +
                    "and 5.");
            System.out.println("There's a note: 'The missing digit is the " +
                    "number of syllables in HONOLULU.'");
            System.out.print("Enter the missing digit: ");
            String answer = scanner.nextLine().trim();
            if (answer.equals("4")) {
                player.combo1 = 4;
                player.score += 25;
                System.out.println("Correct! The lock opens. First " +
                        "combination digit: 4");
            } else {
                System.out.println("Wrong digit. USE combo lock again.");
            }
            return;
        }

        if (item.equalsIgnoreCase("sticky note") &&
                roomName.equals("Game Room")) {
            if (!player.hasItem("sticky note")) {
                System.out.println("You need to GET the sticky note first.");
                return;
            }
            if (player.combo2 >= 0) { 
                System.out.println("Already solved (digit: " +
                        player.combo2 + ")."); return; }
            System.out.println("The sticky note has a scrambled word: " +
                    "'ANGTRILE'");
            System.out.println("Unscramble it to find the digit. " +
                    "(Hint: it's a shape)");
            System.out.print("Your answer: ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if (answer.equals("triangle")) {
                player.combo2 = 3;
                player.score += 25;
                System.out.println("Correct! Second combination digit: 3");
            } else {
                System.out.println("That doesn't seem right. USE sticky " +
                        "note again.");
            }
            return;
        }

        if (item.equalsIgnoreCase("journal") && roomName.equals("Library")) {
            if (!player.hasItem("journal")) {
                System.out.println("You need to GET the journal first.");
                return;
            }
            if (player.combo3 >= 0) { 
                System.out.println("Already solved (digit: " + 
                        player.combo3 + ")."); return; }
            System.out.println("You flip through the journal. A dog-eared " +
                    "page reads:");
            System.out.println("'My safe code uses the number of letters in " +
                    "the name Scarlett.'");
            System.out.print("Enter the digit: ");
            String answer = scanner.nextLine().trim();
            if (answer.equals("8")) {
                player.combo3 = 8;
                player.score += 25;
                System.out.println("Correct! Third combination digit: 8");
            } else {
                System.out.println("That doesn't seem right. USE journal " +
                        "again.");
            }
            return;
        }

        if (item.equalsIgnoreCase("football") &&
                roomName.equals("Sport Court")) {
            if (!player.hasItem("football")) {
                System.out.println("You need to GET the football first.");
                return;
            }
            if (player.combo4 >= 0) { 
                System.out.println("Already solved (digit: " +
                        player.combo4 + ")."); return; }
            System.out.println("The football rolls toward you and 'speaks':");
            System.out.println("'How many points are scored from two " +
                    "field goals?'");
            System.out.print("Your answer: ");
            String answer = scanner.nextLine().trim();
            if (answer.equals("6")) {
                player.combo4 = 6;
                player.score += 25;
                System.out.println("Correct! Fourth combination digit: 6");
            } else {
                System.out.println("Wrong! The football bounces away. USE " +
                        "football again.");
            }
            return;
        }

        if (item.equalsIgnoreCase("bloody knife") ||
                item.equalsIgnoreCase("knife")) {
            if (player.hasItem("bloody knife")) {
                System.out.println("You carefully bag the bloody knife as " +
                        "forensic evidence. Good work, Detective.");
            } else {
                System.out.println("You don't have the knife.");
            }
            return;
        }

        System.out.println("You can't use " + item + " here or right now.");
    }

    private void cmdSave() {
        try (ObjectOutputStream oos =
                new ObjectOutputStream(new FileOutputStream("savegame.dat"))) {
            oos.writeObject(player);
            Map<String, List<String>> roomItems = new HashMap<>();
            for (Map.Entry<String, Room> e : rooms.entrySet()) {
                roomItems.put(e.getKey(), new ArrayList<>(e.getValue().items));
            }
            oos.writeObject(roomItems);
            System.out.println("Game saved.");
        } catch (IOException e) {
            System.out.println("Failed to save: " + e.getMessage());
        }
    }

    private void cmdRestore() {
        try (ObjectInputStream ois = new 
                ObjectInputStream(new FileInputStream("savegame.dat"))) {
            player = (Player) ois.readObject();
            Map<String, List<String>> roomItems = 
                (Map<String, List<String>>) ois.readObject();
            for (Map.Entry<String, List<String>> e : roomItems.entrySet()) {
                Room r = rooms.get(e.getKey());
                if (r != null) r.items = e.getValue();
            }
            System.out.println("Game restored.");
            currentRoom().describe();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Failed to restore: " + e.getMessage());
        }
    }

    private void cmdHelp() {
        System.out.println("Commands:");
        System.out.println("GO <direction>    - Move (north/south/east/west)");
        System.out.println("GET <item>        - Pick up an item");
        System.out.println("DROP <item>       - Release an item");
        System.out.println("USE <item>        - Interact with an item");
        System.out.println("LOOK              - Re-describe room");
        System.out.println("INVENTORY (INV)   - Show carried items & combo " +
                "digits");
        System.out.println("SAVE              - Save game to file");
        System.out.println("RESTORE           - Restore saved game");
        System.out.println("QUIT              - Exit the game");
        System.out.println("Your goal: collect all 4 combo digits and unlock "+
                "the Master Bedroom.");
    }

    private void triggerWin() {
        System.out.println("You push open the Master Bedroom door.");
        System.out.println("The body of Scarlett is found on the bed. " +
                "Case solved!");
        System.out.println("With the bloody knife in your evidence bag, you " +
                "have everything you need.");
        System.out.println("Detective Quist cracks the Honolulu Mansion " +
                "Murder. YOU WIN!");
        player.score += 100;

        if (player.score > highScore) {
            highScore = player.score;
        }
        System.out.println("Final Score: " + player.score);
        System.out.println("High Score: " + player.score);
        player.isDead = true;
    }

    private String comboStatus() {
        String d1;
        if (player.combo1 >= 0) {
            d1 = String.valueOf(player.combo1);
        }
        else {
            d1 = "?";
        }
        String d2;
        if (player.combo2 >= 0) {
            d2 = String.valueOf(player.combo2);
        }
        else {
            d2 = "?";
        }
        String d3;
        if (player.combo3 >= 0) {
            d3 = String.valueOf(player.combo3);
        }
        else {
            d3 = "?";
        }
        String d4;
        if (player.combo4 >= 0) {
            d4 = String.valueOf(player.combo4);
        }
        else {
            d4 = "?";
        }
        return d1 + " " + d2 + " " + d3 + " " + d4;
    }

    private String findItem(List<String> items, String query) {
        for (String i : items) {
            if (i.equalsIgnoreCase(query) ||
                    i.toLowerCase().contains(query.toLowerCase())) {
                return i;
            }
        }
        return null;
    }

    private void showMonstersInRoom() {
        String roomName = player.currentRoomName;

        if (roomName.equals(stationaryMonsterRoom)) {
            System.out.println("A " + stationaryMonsterName +
                    " lurks here..."); 
        }
        if (roomName.equals(roamingMonsterRoom)) {
            System.out.println("The roaming monster " + roamingMonsterName +
                    " is here!");
        }  
    }   
    private void checkMonsterEncounter() {
        String roomName = player.currentRoomName;
        
        if (roomName.equals(stationaryMonsterRoom)) {
            System.out.println("The " + stationaryMonsterName + " attacks!");
            System.out.println("Health dropped 5");
            player.health -=5;
        }
        if (player.health <= 0) {
            player.isDead = true;
            System.out.println("You died. GAME OVER.");
        }
    
        if (roomName.equals(roamingMonsterRoom)) {
            System.out.println("The " + roamingMonsterName +
                    " lunges at you!");

            if (player.hasItem("journal")) {
                System.out.println("You distract it with the journal!");
                player.score += 15;
            } else {
                System.out.println("Health dropped 5");
                player.health -= 5;
            }
        }
    }
    private void moveRoamingMonster() {
        Room current = rooms.get(roamingMonsterRoom);

        if (current == null || current.exits.isEmpty()) {
            return;
        }

        List <Room> options = new ArrayList<>(current.exits.values());
        Room next = options.get(random.nextInt(options.size()));

        roamingMonsterRoom = next.name;
    }
}
