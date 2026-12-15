package de.zettsystems.h3comsim.matrix.application;

import de.zettsystems.h3comsim.armybattle.values.StackSpec;
import de.zettsystems.h3comsim.battle.domain.UnitCatalog;

import java.util.ArrayList;
import java.util.List;

/** Goldwert einer Armee und das Aufstocken auf ein Budget, für die Faction-Matrix mit gleichem Gold. */
final class ArmyGold {

    private ArmyGold() {
    }

    static int of(List<StackSpec> stacks) {
        return stacks.stream().mapToInt(stack -> cost(stack) * stack.count()).sum();
    }

    /**
     * Stockt die Armee auf das Budget auf, ohne es zu überschreiten, und hält dabei die Anteile der
     * Stacks: erst jeder Stack mit demselben Faktor abgerundet, dann immer eine Kreatur für den
     * Stack, der seinem Anteil am weitesten hinterherhinkt und noch ins Budget passt, bis keine
     * mehr passt. Was übrig bleibt, ist kleiner als die billigste Kreatur der Armee. Eine Armee, die
     * das Budget schon erreicht, bleibt unverändert; geschrumpft wird nie.
     */
    static List<StackSpec> scaledTo(List<StackSpec> stacks, int budget) {
        int gold = of(stacks);
        if (gold >= budget) {
            return stacks;
        }
        double factor = (double) budget / gold;
        int[] counts = new int[stacks.size()];
        double[] targets = new double[stacks.size()];
        int spent = 0;
        for (int i = 0; i < stacks.size(); i++) {
            targets[i] = stacks.get(i).count() * factor;
            counts[i] = (int) Math.floor(targets[i]);
            spent += counts[i] * cost(stacks.get(i));
        }
        for (int next = furthestBehind(stacks, counts, targets, budget - spent); next >= 0;
             next = furthestBehind(stacks, counts, targets, budget - spent)) {
            counts[next]++;
            spent += cost(stacks.get(next));
        }
        List<StackSpec> scaled = new ArrayList<>(stacks.size());
        for (int i = 0; i < stacks.size(); i++) {
            scaled.add(new StackSpec(stacks.get(i).unitName(), counts[i]));
        }
        return List.copyOf(scaled);
    }

    /** Der Stack mit dem kleinsten Verhältnis von Anzahl zu Ziel, dessen Kreatur noch passt, sonst -1. */
    private static int furthestBehind(List<StackSpec> stacks, int[] counts, double[] targets, int left) {
        int best = -1;
        double bestRatio = Double.MAX_VALUE;
        for (int i = 0; i < stacks.size(); i++) {
            double ratio = counts[i] / targets[i];
            if (cost(stacks.get(i)) <= left && ratio < bestRatio) {
                best = i;
                bestRatio = ratio;
            }
        }
        return best;
    }

    private static int cost(StackSpec stack) {
        return UnitCatalog.byName(stack.unitName())
                .orElseThrow(() -> new IllegalArgumentException("Unknown unit " + stack.unitName()))
                .cost();
    }
}
