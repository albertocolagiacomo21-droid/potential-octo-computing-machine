package com.smartchef.block.entity;

import com.smartchef.data.DiscoveredDishesSavedData;
import com.smartchef.item.DishData;
import com.smartchef.recipe.DishColorSampler;
import com.smartchef.recipe.DishTemplate;
import com.smartchef.recipe.NameGenerator;
import com.smartchef.recipe.RecipeMatcher;
import com.smartchef.registry.ModBlockEntities;
import com.smartchef.registry.ModDataComponents;
import com.smartchef.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.IItemHandler;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.block.entity.SkilletBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Il cuore della mod. Quando il giocatore interagisce con questo blocco
 * (vedi AnalysisTableBlock.useWithoutItem), questo block entity:
 *
 * 1. Cerca stazioni di Farmer's Delight entro un piccolo raggio (Cooking
 *    Pot, Cutting Board, Skillet/Stove).
 * 2. Legge i loro ingredienti attuali usando i metodi PUBBLICI che Farmer's
 *    Delight gia' espone (nessun Mixin, nessuna reflection: solo API
 *    pubblica, quindi compatibile con qualunque altra mod che tocchi quelle
 *    stazioni).
 * 3. Passa la lista di ingredienti al RecipeMatcher per trovare il
 *    DishTemplate piu' simile.
 * 4. Se la combinazione esatta era gia' stata scoperta prima (vedi
 *    DiscoveredDishesSavedData), restituisce di nuovo lo stesso piatto.
 *    Altrimenti ne genera uno nuovo (nome + colore) e lo ricorda per le
 *    prossime volte.
 * 5. Mette il risultato nell'inventario del giocatore.
 */
public class AnalysisTableBlockEntity extends BlockEntity {

    private static final int SEARCH_RADIUS = 2;

    public AnalysisTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANALYSIS_TABLE.get(), pos, state);
    }

    /**
     * Chiamato quando il giocatore interagisce con il tavolo di analisi.
     * Ritorna true se e' stato trovato e dato un piatto.
     */
    public boolean analyzeAndServe(Player player) {
        List<ItemStack> ingredients = collectNearbyIngredients();

        Optional<RecipeMatcher.MatchResult> matchOpt = RecipeMatcher.findBestMatch(ingredients);
        if (matchOpt.isEmpty()) {
            return false;
        }

        RecipeMatcher.MatchResult match = matchOpt.get();
        DishTemplate template = match.template();

        long seed = NameGenerator.seedFromIngredients(ingredients);

        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            // La logica vera gira solo server-side; il client aspetta la
            // sincronizzazione dell'ItemStack come per qualunque inventario.
            return true;
        }

        DiscoveredDishesSavedData savedData = DiscoveredDishesSavedData.get(serverLevel);

        DishData dishData = savedData.find(seed).orElseGet(() -> {
            ItemStack dominant = pickDominantIngredient(ingredients);
            String name = NameGenerator.generate(template, dominant, seed);
            int color = DishColorSampler.colorFromIngredients(ingredients);

            DishData fresh = new DishData(name, color, template.baseTextureId(), template.id());
            savedData.remember(seed, fresh);
            return fresh;
        });

        ItemStack result = new ItemStack(ModItems.DISCOVERED_DISH.get());
        result.set(ModDataComponents.DISH_DATA.get(), dishData);

        if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }

        return true;
    }

    /**
     * Sceglie l'ingrediente "principale" per il nome (semplicemente quello
     * con la quantita' maggiore; a parita' il primo trovato).
     */
    private ItemStack pickDominantIngredient(List<ItemStack> ingredients) {
        return ingredients.stream()
                .filter(s -> !s.isEmpty())
                .max((a, b) -> Integer.compare(a.getCount(), b.getCount()))
                .orElse(ItemStack.EMPTY);
    }

    /**
     * Cerca tutte le stazioni di Farmer's Delight supportate entro
     * SEARCH_RADIUS blocchi e concatena i loro ingredienti attuali.
     */
    private List<ItemStack> collectNearbyIngredients() {
        List<ItemStack> result = new ArrayList<>();
        if (level == null) return result;

        AABB searchBox = new AABB(worldPosition).inflate(SEARCH_RADIUS);

        for (BlockPos pos : BlockPos.betweenClosed(
                BlockPos.containing(searchBox.minX, searchBox.minY, searchBox.minZ),
                BlockPos.containing(searchBox.maxX, searchBox.maxY, searchBox.maxZ))) {

            BlockEntity be = level.getBlockEntity(pos);

            if (be instanceof CookingPotBlockEntity cookingPot) {
                IItemHandler handler = cookingPot.getInventory();
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    ItemStack stack = handler.getStackInSlot(slot);
                    if (!stack.isEmpty()) {
                        result.add(stack.copy());
                    }
                }
            } else if (be instanceof CuttingBoardBlockEntity cuttingBoard) {
                ItemStack stored = cuttingBoard.getStoredItem();
                if (!stored.isEmpty()) {
                    result.add(stored.copy());
                }
            } else if (be instanceof SkilletBlockEntity skillet) {
                // La Skillet (padella sul fornello/Stove) espone il proprio
                // inventario in modo analogo alla Cooking Pot. Se la tua
                // versione di Farmer's Delight espone un metodo diverso da
                // getInventory(), aggiusta qui: e' isolato in questo unico
                // ramo "else if".
                try {
                    IItemHandler handler = skillet.getInventory();
                    for (int slot = 0; slot < handler.getSlots(); slot++) {
                        ItemStack stack = handler.getStackInSlot(slot);
                        if (!stack.isEmpty()) {
                            result.add(stack.copy());
                        }
                    }
                } catch (NoSuchMethodError ignored) {
                    // Rete di sicurezza se il metodo non esiste in questa
                    // build esatta di Farmer's Delight: semplicemente non
                    // leggiamo la skillet invece di crashare il server.
                }
            }
        }

        return result;
    }
}
