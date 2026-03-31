package com.example.gamecollection.controllers;

import com.example.gamecollection.models.Game;
import com.example.gamecollection.repositories.GameRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameController {

    @Autowired
    private GameRepository gameRepository;

    // GET the collection of all entries
    @GetMapping
    public List<Game> getAllGames() {
        return gameRepository.findAll();
    }

    // POST a new entry
    @PostMapping
    public Game createGame(@RequestBody Game game) {
        return gameRepository.save(game);
    }

    // GET a single entry
    @GetMapping("/{id}")
    public ResponseEntity<Game> getGameById(@PathVariable Long id) {
        return gameRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT a single entry
    @PutMapping("/{id}")
    public ResponseEntity<Game> updateGame(@PathVariable Long id, @RequestBody Game gameDetails) {
        return gameRepository.findById(id).map(game -> {
            game.setTitle(gameDetails.getTitle());
            game.setPlatform(gameDetails.getPlatform());
            game.setGenre(gameDetails.getGenre());
            game.setCompleted(gameDetails.isCompleted());
            return ResponseEntity.ok(gameRepository.save(game));
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE a single entry
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGame(@PathVariable Long id) {
        return gameRepository.findById(id).map(game -> {
            gameRepository.delete(game);
            return ResponseEntity.ok().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
