package com.example.gamecollection;

import com.example.gamecollection.models.Game;
import com.example.gamecollection.models.Genre;
import com.example.gamecollection.models.Platform;
import com.example.gamecollection.repositories.GameRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Scanner;

@SpringBootApplication
public class Main implements CommandLineRunner {

    @Autowired
    private GameRepository gameRepository;

    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("Welcome to the Spring-Powered Game Collection Manager!");
        
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    addGame();
                    break;
                case "2":
                    viewAllGames();
                    break;
                case "3":
                    searchGames();
                    break;
                case "4":
                    updateGame();
                    break;
                case "5":
                    deleteGame();
                    break;
                case "0":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=======================================");
        System.out.println("      GAME COLLECTION MANAGER          ");
        System.out.println("=======================================");
        System.out.println("  [1] Add New Game");
        System.out.println("  [2] View Collection");
        System.out.println("  [3] Search for a Game");
        System.out.println("  [4] Update a Game");
        System.out.println("  [5] Delete a Game");
        System.out.println("---------------------------------------");
        System.out.println("  [0] Exit Application");
        System.out.println("=======================================");
        System.out.print("Selection > ");
    }

    private void addGame() {
        System.out.print("Enter title: ");
        String title = scanner.nextLine();
        
        System.out.print("Enter platform name: ");
        String pName = scanner.nextLine();
        
        System.out.print("Enter manufacturer: ");
        String pMaker = scanner.nextLine();
        Platform platform = new Platform(null, pName, pMaker);

        System.out.print("Enter genre: ");
        String gName = scanner.nextLine();
        Genre genre = new Genre(null, gName);

        System.out.print("Is it completed? (y/n): ");
        boolean isCompleted = scanner.nextLine().equalsIgnoreCase("y");

        Game game = new Game(title, platform, genre, isCompleted);
        gameRepository.save(game);
        System.out.println("Game added successfully via Spring Data JPA!");
    }

    private void viewAllGames() {
        var games = gameRepository.findAll();
        if (games.isEmpty()) {
            System.out.println("\n(!) Your collection is currently empty.");
        } else {
            System.out.println("\n--- CURRENT COLLECTION ---");
            System.out.println(String.format("%-4s | %-20s | %-12s | %-12s | %-10s", "ID", "Title", "Platform", "Genre", "Status"));
            System.out.println("-------------------------------------------------------------------------");

            for (Game game : games) {
                String status = game.isCompleted() ? "Completed" : "In Progress";
                String platformName = game.getPlatform() != null ? game.getPlatform().getTitle() : "N/A";
                String genreName = game.getGenre() != null ? game.getGenre().getTitle() : "N/A";
                
                System.out.println(String.format("%-4d | %-20s | %-12s | %-12s | %-10s",
                        game.getId(),
                        truncate(game.getTitle(), 20),
                        truncate(platformName, 12),
                        truncate(genreName, 12),
                        status));
            }
            System.out.println("-------------------------------------------------------------------------");
        }
    }

    private void searchGames() {
        System.out.print("Search title contains: ");
        String term = scanner.nextLine();
        // Simple search for title only using JPA's built-in filtering if we had one, 
        // but let's keep it simple for now and filter the list.
        var games = gameRepository.findAll().stream()
                .filter(g -> g.getTitle().toLowerCase().contains(term.toLowerCase()))
                .toList();

        if (games.isEmpty()) {
            System.out.println("\n(!) No games found matching '" + term + "'.");
        } else {
            System.out.println("\n--- SEARCH RESULTS ---");
            System.out.println(String.format("%-4s | %-20s | %-12s | %-12s | %-10s", "ID", "Title", "Platform", "Genre", "Status"));
            System.out.println("-------------------------------------------------------------------------");

            for (Game game : games) {
                String status = game.isCompleted() ? "Completed" : "In Progress";
                String platformName = game.getPlatform() != null ? game.getPlatform().getTitle() : "N/A";
                String genreName = game.getGenre() != null ? game.getGenre().getTitle() : "N/A";

                System.out.println(String.format("%-4d | %-20s | %-12s | %-12s | %-10s",
                        game.getId(),
                        truncate(game.getTitle(), 20),
                        truncate(platformName, 12),
                        truncate(genreName, 12),
                        status));
            }
            System.out.println("-------------------------------------------------------------------------");
        }
    }

    private void updateGame() {
        System.out.print("Enter game ID to update: ");
        long id;
        try {
            id = Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
            return;
        }
        
        var optionalGame = gameRepository.findById(id);
        if (optionalGame.isEmpty()) {
            System.out.println("(!) Error: Game with ID " + id + " not found.");
            return;
        }

        Game game = optionalGame.get();
        System.out.println("\n--- Updating Game: " + game.getTitle() + " ---");
        System.out.println("Leave blank to keep current value.");

        System.out.print("New title [" + game.getTitle() + "]: ");
        String title = scanner.nextLine();
        if (!title.isBlank()) {
            game.setTitle(title);
        }

        String currentPlatform = game.getPlatform() != null ? game.getPlatform().getTitle() : "N/A";
        System.out.print("New platform [" + currentPlatform + "]: ");
        String pName = scanner.nextLine();
        if (!pName.isBlank()) {
            if (game.getPlatform() == null) game.setPlatform(new Platform());
            game.getPlatform().setTitle(pName);
            System.out.print("New manufacturer [" + (game.getPlatform().getManufacturer() == null ? "" : game.getPlatform().getManufacturer()) + "]: ");
            String pMaker = scanner.nextLine();
            if (!pMaker.isBlank()) game.getPlatform().setManufacturer(pMaker);
        }

        String currentGenre = game.getGenre() != null ? game.getGenre().getTitle() : "N/A";
        System.out.print("New genre [" + currentGenre + "]: ");
        String gName = scanner.nextLine();
        if (!gName.isBlank()) {
            if (game.getGenre() == null) game.setGenre(new Genre());
            game.getGenre().setTitle(gName);
        }

        System.out.print("Is it completed? (y/n) [" + (game.isCompleted() ? "y" : "n") + "]: ");
        String completedInput = scanner.nextLine();
        if (!completedInput.isBlank()) {
            game.setCompleted(completedInput.equalsIgnoreCase("y"));
        }

        gameRepository.save(game);
        System.out.println("Game updated successfully!");
    }

    private void deleteGame() {
        System.out.print("Enter game ID to delete: ");
        long id;
        try {
            id = Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
            return;
        }
        
        if (gameRepository.existsById(id)) {
            gameRepository.deleteById(id);
            System.out.println("Game deleted successfully!");
        } else {
            System.out.println("(!) Error: Game with ID " + id + " not found.");
        }
    }

    private String truncate(String text, int length) {
        if (text == null) return "";
        if (text.length() <= length) return text;
        return text.substring(0, length - 3) + "...";
    }
}
