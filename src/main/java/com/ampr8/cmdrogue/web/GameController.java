package com.ampr8.cmdrogue.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ampr8.cmdrogue.game.engine.GameEngine;
import com.ampr8.cmdrogue.game.engine.GameState;


@Controller
@RequestMapping("/cmdrogue")
public class GameController {

    private final GameEngine gameEngine;

    public GameController(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @GetMapping
    public String showTitle() {
        // No model needed yet; mostly static title/menu
        return "cmdrogue/title";
    }


    @GetMapping("/game")
    public String showGame( @RequestParam(value = "name", required = false) String name,
                            Model model) {
        GameState state = gameEngine.getState();
        model.addAttribute("state", state);
        gameEngine.newGame(name); // Start a new game with the provided name

        return "cmdrogue/game"; // Thymeleaf template name
    }

    @PostMapping("/action")
    public String handleAction(@RequestParam("action") String action, 
                               @RequestParam(value = "cheatInput", required = false) String cheatInput,
                               Model model) {
        GameState state = gameEngine.handleAction(action, cheatInput);
        model.addAttribute("state", state);

        if ("quit_game".equals(action) || !state.isRunning()) {
            return "redirect:/cmdrogue";
        }

        return "cmdrogue/game";
    }
}
