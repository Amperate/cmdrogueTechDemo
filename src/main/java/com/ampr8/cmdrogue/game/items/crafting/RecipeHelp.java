package com.ampr8.cmdrogue.game.items.crafting;

import java.util.List;

public class RecipeHelp {
    final String command;
    final String location;
    final String costs;

    RecipeHelp(String command, String location, String costs) {
        this.command = command;
        this.location = location;
        this.costs = costs;
    }

    private static final List<RecipeHelp> recipesList = List.of(
        new RecipeHelp("craft bandage(s) [quantity]", 
                       "anywhere", 
                       "2 Cloth"),

        new RecipeHelp("craft small healing potion(s) [quantity]", 
                       "anywhere", 
                       "5 Scarlet Berries, 3 Slime Gel, 1 Empty Bottle"),

        new RecipeHelp("craft boreal vigor(s) [quantity]", 
                       "anywhere", 
                       "5 Woodscale Mushrooms, 3 Slime Gel, 1 Empty Bottle"),

        new RecipeHelp("craft iron sword(s) [quantity]", 
                       "anywhere", 
                       "5 Iron Bars, 2 Wood Logs"),

        new RecipeHelp("craft iron pickaxe(s) [quantity]", 
                       "anywhere", 
                       "3 Iron Bars, 2 Wood Logs"),

        new RecipeHelp("craft handmade bomb(s) [quantity]", 
                       "anywhere", 
                       "3 Gunpowder, 2 Cloth, 1 Iron Bar"),

        new RecipeHelp("smelt iron bar(s) [quantity]", 
                       "Furnace", 
                       "2 Iron Ore, 1 Wood Log"),

        new RecipeHelp("smelt gunpowder [quantity]", 
                       "Furnace", 
                       "3 Niter Ore, 1 Wood Log")
    );

    public static String getAllRecipesHelpText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Crafting Recipes:\n");
        for (RecipeHelp recipe : recipesList) {
            sb.append("- Command: ").append(recipe.command).append("\n");
            sb.append("  Location: ").append(recipe.location).append("\n");
            sb.append("  Costs: ").append(recipe.costs).append("\n\n");
        }

        sb.append("Use 'all' instead of a number for quantity to craft with all available materials.\n");
        return sb.toString();
    }
}
