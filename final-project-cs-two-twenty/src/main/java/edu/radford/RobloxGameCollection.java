// =================================== CITATIONS =========================================

/*
Data Structure and Class adapted from
Title: Java Software Structures
Code Name: Program of Study
Author: Joseph Chase, John Lewis
Date: 2014
Type: Source Code
IEEE Citation: [2] J. Lewis and J. Chase, Java software structures : Designing and using data structures, 4th ed.
                United States of America: Pearson Education Limited, 2014, pp. 133-134.
 */

//================================== IMPORTS AND PACKAGES =================================

package edu.radford;
import java.io.FileInputStream;
//import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

//=============================== CODE =================================

/**
 * Represents a RobloxGameCollection, a list of games retreived from the Roblox
 * api catalog.
 * 
 * @param 
 * @version 11-18-2026
 * @since 9-3-2026
 */
public class RobloxGameCollection implements Iterable<RobloxGame>, Serializable{
    
    private List<RobloxGame> list;

    @SuppressWarnings ("unused") //updated by setNumberOfGames method, used elsewhere in other classes
    private int numberOfGames;

    private static final long serialVersionUID = 980L;

// ===================================== CONSTRUCTOR ===========================

    /**
     * Constructs an initially empty linkedlist of RobloxGames
     */
    public RobloxGameCollection(int numberOfGames){
        
        list = new LinkedList<RobloxGame>();
        //used to keep track of how many games are in the collection
        this.numberOfGames = numberOfGames;
    }


    /**
     * Adds the specified Roblox game to the end of the Collection list.
     * 
     * @param game the game to be added
     */
    public void addGame(RobloxGame game){
        list.add(game);
    }
    

    /**
     * Searches through collection returning true if an object
     * matching name is present.
     * 
     * @param name String represenation of the game name to search for
     * @return true if a game matching the name exists, false else
     * @since 11-18-2026
     */
    public boolean gameExists(String name){
        for(RobloxGame robloxGame: list){
            if(name.equals(robloxGame.getName())){
                return true;
            } 
        }
        return false;
    }

    /**
     * Searches through list comparing a given universe id to the universe
     * id's within each object being compared too.
     * 
     * @param id the Long representation of a universe id to be compared
     * @return true if a game matching the id exists, false else
     * @since 11-18-2026
     */
    public boolean gameExists(Long id){
        for(RobloxGame robloxGame: list){
            if(id.equals(robloxGame.getID())){
                return true;                
            } 
        }
        return false;
    }

    /**
     * Takes a games name as a string and exaluates wether the name is
     * null or not.
     * 
     * @param name String representation of the game objects name
     * @return true if name is not null
     * @since 11-24-2026
     */
    public Boolean hasValidName(String name){
        if(name == null){
            return false;
        }
        return true;
    }

    /**
     * Finds and returns the course matching the specified name of a robloxGame and universeID
     * 
     * @param name the name to be found
     * @return the game, or null if not found
     */
    public RobloxGame findByName(String name){
        for(RobloxGame robloxGame: list){
            if(name.equals(robloxGame.getName())){
                return robloxGame;
            }
        }
        return null;
    }

    /**
     * Finds and returns the game matching the specified universe ID.
     *  
     * @param id the universe ID to be found
     * @return the game, or null if not found
     * @since 11-29-2026
     */
    public RobloxGame findByID(long id){
        for(RobloxGame robloxGame : list){
            if(robloxGame.getID() == id){
                return robloxGame;
            }
        }
        return null;
    }



    /**
     * Increments the number of our current games held in the collection
     * by 1.
     * 
     * @param oldNumber the pre-incremented number of games in the collection
     * @since 11-18-2026
     */
    public void incrementNumberOfGames(int oldNumber){
        this.numberOfGames = oldNumber + 1;
    }

    /**
     * Returns the current number of RobloxGames in the RobloxGamesCollection.
     * 
     * @return int representation of the current number of robloxGames
     * @since 11-18-2026
     */
    public int getNumberOfGames(){
        return list.size();
    } 

    /**
     * Sets the current number of games added to the collection when called.
     * 
     * @param numberOfGames the int represenation of the number of games in the games collection
     * @since 11-18-2026
     */
    public void setNumberOfGames(int numberOfGames){
        this.numberOfGames = numberOfGames;
    }

    /**
     * Adds the specified game after the target game. Does nothing if
     * either the course is null or if the target is not found.
     * 
     * @param target the game after which the new course will be added
     * @param newGame the game to add
     */
    public void addAfterGame(RobloxGame target, RobloxGame newGame){
        if(target == null || newGame == null){
            return;
        }
        int targetIndex = list.indexOf(target);
        if(targetIndex != -1){
            list.add(targetIndex + 1, newGame);
        }
    }


    /**
     * Replaces the specified target game with the new game. Does nothing if
     * either course is null or if the target is not found.
     * 
     * @param target the course to be replaced
     * @param newGame the new game to add
     */
    public void replace(RobloxGame target, RobloxGame newGame){
        if(target == null || newGame == null){
            return;
        }
        int targetIndex = list.indexOf(target);
        if(targetIndex != -1){
            list.set(targetIndex, newGame);
        }
    }

    /**
     * Creates and returns a string representation of this RobloxGameCollection list.
     * 
     * @return a string representation of this RobloxGameCollection
     */
    public String toString(){
        String result = "";
        for(RobloxGame robloxGame: list){
            result += robloxGame.getInfo() + "\n";
        }
        return result;
    }

    /**
     * Returns an Iterator for this RobloxGameCollection.
     * 
     * @return an Iterator for this RobloxGameCollection
     */
    public Iterator<RobloxGame> iterator(){
        return list.iterator();
    }

    /**
     * Saves a serialized version of this RobloxGameCollection to the specified
     * file name.
     * 
     * @param fileName the file name under which the RGC will be stored
     * @throws IOException
     */
    public void save(String fileName) throws IOException {

        // Write to a temporary file first
        String tempFileName = fileName + ".tmp";

        try (FileOutputStream fos = new FileOutputStream(tempFileName);
            ObjectOutputStream oos = new ObjectOutputStream(fos)) {

            oos.writeObject(this);
            oos.flush();
        }

        // Replace the original only after the new file is complete
        java.nio.file.Path tempPath =
            java.nio.file.Paths.get(tempFileName);

        java.nio.file.Path originalPath =
            java.nio.file.Paths.get(fileName);

        try {
            java.nio.file.Files.move(
                tempPath,
                originalPath,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                java.nio.file.StandardCopyOption.ATOMIC_MOVE
            );
        } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
            java.nio.file.Files.move(
                tempPath,
                originalPath,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    /**
     * Loads a serialized RobloxGameCollection from the specified file.
     * 
     * @param fileName the file from which the RGC is read
     * @return the loaded RobloxGameCollection
     * @throws IOException
     * @throws ClassNotFoundException
     */
    public static RobloxGameCollection load(String fileName)
            throws IOException, ClassNotFoundException {

        FileInputStream fis = new FileInputStream(fileName);

        System.out.println("File opened. Size: " + fis.getChannel().size());

        ObjectInputStream ois = new ObjectInputStream(fis);

        try {
            System.out.println("Object stream created.");
        
            RobloxGameCollection rgc =
                (RobloxGameCollection) ois.readObject();

            System.out.println("Collection loaded successfully!");
            System.out.println("Games loaded: " + rgc.getNumberOfGames());

            return rgc;

        } finally {
            ois.close();
        }
    }

    
}
