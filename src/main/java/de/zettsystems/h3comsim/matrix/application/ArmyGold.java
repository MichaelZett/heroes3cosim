package de.zettsystems.h3comsim.matrix.application;

import de.zettsystems.h3comsim.armybattle.values.StackSpec;
import de.zettsystems.h3comsim.battle.domain.UnitCatalog;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/** Goldwert einer Armee und das Aufstocken auf ein Budget, für die Faction-Matrix mit gleichem Gold. */
final class ArmyGold {

    private ArmyGold() {
    }

    static int of(List<StackSpec> stacks) {
        return stacks.stream().mapToInt(stack -> cost(stack) * stack.count()).sum();
    }

    /**
     * Stockt jeden Stack um denselben Faktor auf, so dass die Armee das Budget möglichst genau
     * trifft, ohne es zu überschreiten: erst abgerundet, dann je eine Kreatur für die Stacks mit dem
     * größten Rest, solange sie noch ins Budget passt. Eine Armee, die das Budget schon erreicht,
     * bleibt unverändert; geschrumpft wird nie.
     */
    static List<StackSpec> scaledTo(List<StackSpec> stacks, int budget) {
        int gold = of(stacks);
        if (gold >= budget) {
            return stacks;
        }
        double factor = (double) budget / gold;
        int[] counts = new int[stacks.size()];
        double[] remainders = new double[stacks.size()];
        int spent = 0;
        for (int i = 0; i < stacks.size(); i++) {
            double exact = stacks.get(i).count() * factor;
            counts[i] = (int) Math.floor(exact);
            remainders[i] = exact - counts[i];
            spent += counts[i] * cost(stacks.get(i));
        }
        List<Integer> byRemainder = IntStream.range(0, stacks.size()).boxed()
                .sorted(Comparator.comparingDouble((Integer i) -> remainders[i]).reversed())
                .toList();
        for (int i : byRemainder) {
            int cost = cost(stacks.get(i));
            if (spent + cost <= budget) {
                counts[i]++;
                spent += cost;
            }
        }
        List<StackSpec> scaled = new ArrayList<>(stacks.size());
        for (int i = 0; i < stacks.size(); i++) {
            scaled.add(new StackSpec(stacks.get(i).unitName(), counts[i]));
        }
        return List.copyOf(scaled);
    }

    private static int cost(StackSpec stack) {
        return UnitCatalog.byName(stack.unitName())
                .orElseThrow(() -> new IllegalArgumentException("Unknown unit " + stack.unitName()))
                .cost();
    }
}
