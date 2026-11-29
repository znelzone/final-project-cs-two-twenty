//============================== CITATIONS ======================================

/*
Sources:
Roblox API Endpoints utilized in RobloxDataRetriever Class:
[1] “games.roblox.com | Documentation - Roblox Creator Hub,” robloxdevrel, 2026. https://create.roblox.com/docs/en-us/cloud/reference/domains/games (accessed Sep. 26, 2026).

Adapted the Program of Study class (mainly the data structure) from our text book in RobloxGameCollection.java class:
[2] IEEE Citation: J. Lewis and J. Chase, Java software structures : Designing and using data structures, 4th ed. United States of America: Pearson Education Limited, 2014, pp. 133-134.

Adapted the Quick Sort Algorithm featured on pages 233-235 in our FileSort.java class:
[3] IEEE Citation: J. Lewis and J. Chase, Java Software Structures: Designing and using data structures, 4th ed. United States of America: Pearson Education Limited, 2014, pp.232-235.

At first we didn't realize how easily we could utilize the jsonparser.parse() method to parse json objects returned from api endpoints, so we went through the effort of reformating
a new java project utilizing maven and Google's Gson library. Upon finding out the jsonparser.parse() method was relitvely simple, with little to not additional effort to utilize
however we did keep the google imports for json object and json parser. This is the conversation we had with ChatGPT on how to set up our project with the gson library available to us.
[4] “Check out this chat,” ChatGPT, https://chatgpt.com/share/6adfd13e-b84c-83ea-a53e-46ea8b2ed50c (accessed Oct. 23, 2026). 

Utilized this web article for a basic understanding of Java's jsonparser.parse() method's capabilities and basic systax structure for the updateGameData method in our
RobloxDataRetriever.java class and the updateGameDataLikes method in the same class:
[5] A. Obregon, “Java’s jsonparser.parse() method explained | medium,” Medium, https://medium.com/@AlexanderObregon/javas-jsonparser-parse-method-explained-76b126f6110e (accessed Oct. 12, 2026).

Java's Oracle Documentation for Thread's: In this instance we utilized Threads sleep() method to exponentially grow the wait time in ms for our individual API call
attempts to prevent rate limiting.
[6] “Thread (Java Platform SE 8 ),” docs.oracle.com. https://docs.oracle.com/javase/8/docs/api/java/lang/Thread.html (accessed Nov. 25, 2026).

Utilizes the LocalDateTime Class' now() method to record the time when a roblox game is being recorded. The now() method is utilized in the recordFormattedTime() method in the Roblox
Game Class.
[7] “LocalDateTime (Java Platform SE 8 ),” docs.oracle.com. https://docs.oracle.com/javase/8/docs/api/java/time/LocalDateTime.html (accessed Nov. 26, 2026).

The RobloxGame Class utilizes the ofPattern() method from the DateTimeFormatter Class to format the time returned by the now() method to turn the returned information from the now message
as a String representation of the time of record.
[8] “DateTimeFormatter (Java Platform SE 8 ),” docs.oracle.com. https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html (accessed Nov. 26, 2026).

[9] record class

https://docs.oracle.com/en/java/javase/17/language/records.html#GUID-6699E26F-4A9B-4393-A08B-1E47D4B2D263

*/

// ========================================= IMPORTS AND PACKAGES ===================================

package edu.radford;
import javax.swing.SwingUtilities;

// ========================================= CODE ===================================

/**
 * Driver class used to start the final project program. It only creates the
 * view; the view holds the logic that moves the program forward.
 *
 * @author Zackary Nelson, Bradly Patton, Peyton Slusser, Ulises Royal
 * @version 11-29-2026
 * @since 9-26-2026 
 */
public class FinalProjectDriver{


// ======================================== MAIN METHOD / CONSTRUCTOR ======================

/**
 * Main method used to start the program by creating the view
 * on the swing event thread.
 * 
 * @param args command-line arguments passed to the program
 */
    public static void main(String[] args){
        SwingUtilities.invokeLater(View::new);
    }
}
