package net.mattwhyy.itemcooldowns.features.cooldown;

import java.util.List;

public final class CooldownMatcher {
    private CooldownMatcher() {
    }

    public record Probe(
            String material, String potion, Integer cmd, String itemModel, Integer damage, String name, String enchants) {
        public Probe(String material, String potion, Integer cmd, String itemModel) {
            this(material, potion, cmd, itemModel, null, null, null);
        }
    }

    public record Filter(
            String material, String potion, Integer cmd, String itemModel, Integer damage, String name, String enchants) {
        public Filter(String material, String potion, Integer cmd, String itemModel) {
            this(material, potion, cmd, itemModel, null, null, null);
        }
    }

    public static int score(Filter rule, Probe item) {
        if (rule == null || item == null || rule.material == null || item.material == null) {
            return -1;
        }
        if (!rule.material.equals(item.material)) {
            return -1;
        }
        int score = 1;
        if (rule.potion != null) {
            if (!rule.potion.equals(item.potion)) {
                return -1;
            }
            score++;
        }
        if (rule.cmd != null) {
            if (!rule.cmd.equals(item.cmd)) {
                return -1;
            }
            score++;
        }
        if (rule.itemModel != null) {
            if (!rule.itemModel.equals(item.itemModel)) {
                return -1;
            }
            score++;
        }
        if (rule.damage != null) {
            if (!rule.damage.equals(item.damage == null ? 0 : item.damage)) {
                return -1;
            }
            score++;
        }
        if (rule.name != null) {
            if (!rule.name.equals(item.name)) {
                return -1;
            }
            score++;
        }
        if (rule.enchants != null) {
            if (!rule.enchants.equals(item.enchants == null ? "" : item.enchants)) {
                return -1;
            }
            score++;
        }
        return score;
    }

    public static int scoreAny(List<Filter> options, Probe item) {
        int best = -1;
        if (options == null) {
            return -1;
        }
        for (Filter option : options) {
            int scored = score(option, item);
            if (scored > best) {
                best = scored;
            }
        }
        return best;
    }

    public static int bestIndex(List<Filter> rules, Probe item) {
        int best = -1;
        int bestScore = -1;
        if (rules == null) {
            return -1;
        }
        for (int i = 0; i < rules.size(); i++) {
            int scored = score(rules.get(i), item);
            if (scored > bestScore) {
                bestScore = scored;
                best = i;
            }
        }
        return best;
    }

    public static boolean sameFilter(Filter left, Filter right) {
        if (left == null || right == null) {
            return false;
        }
        return java.util.Objects.equals(left.material(), right.material())
                && java.util.Objects.equals(left.potion(), right.potion())
                && java.util.Objects.equals(left.cmd(), right.cmd())
                && java.util.Objects.equals(left.itemModel(), right.itemModel())
                && java.util.Objects.equals(left.damage(), right.damage())
                && java.util.Objects.equals(left.name(), right.name())
                && java.util.Objects.equals(left.enchants(), right.enchants());
    }

    public static void main(String[] args) {
        Filter allMaces = new Filter("MACE", null, null, null);
        Filter cmdMace = new Filter("MACE", null, 12, null);
        Filter otherCmd = new Filter("MACE", null, 99, null);
        Filter modelMace = new Filter("MACE", null, null, "pack:special");
        Filter swift = new Filter("POTION", "SWIFTNESS", null, null);
        Filter allPotions = new Filter("POTION", null, null, null);
        Probe vanillaMace = new Probe("MACE", null, null, null);
        Probe specialMace = new Probe("MACE", null, 12, "pack:special");
        Probe otherMace = new Probe("MACE", null, 99, null);
        Probe swiftness = new Probe("POTION", "SWIFTNESS", null, null);
        Probe healing = new Probe("POTION", "HEALING", null, null);

        assert score(allMaces, vanillaMace) == 1;
        assert score(allMaces, specialMace) == 1;
        assert score(cmdMace, specialMace) == 2;
        assert score(cmdMace, vanillaMace) == -1;
        assert score(cmdMace, otherMace) == -1;
        assert score(otherCmd, specialMace) == -1;
        assert score(modelMace, specialMace) == 2;
        assert score(modelMace, vanillaMace) == -1;
        assert score(swift, swiftness) == 2;
        assert score(swift, healing) == -1;
        assert score(allPotions, swiftness) == 1;
        assert score(allPotions, healing) == 1;
        assert score(allMaces, swiftness) == -1;

        List<Filter> rules = List.of(allMaces, cmdMace, swift);
        assert bestIndex(rules, vanillaMace) == 0;
        assert bestIndex(rules, specialMace) == 1;
        assert bestIndex(rules, swiftness) == 2;
        assert bestIndex(rules, healing) == -1;
        assert bestIndex(List.of(), vanillaMace) == -1;
        assert sameFilter(cmdMace, new Filter("MACE", null, 12, null));
        assert !sameFilter(cmdMace, allMaces);
        assert !sameFilter(cmdMace, otherCmd);
        Filter fresh = new Filter("DIAMOND_SWORD", null, null, null, 0, null, null);
        Filter named = new Filter("DIAMOND_SWORD", null, null, null, null, "<red>Blade", null);
        Filter sharp = new Filter("DIAMOND_SWORD", null, null, null, null, null, "minecraft:sharpness:5");
        Probe newSword = new Probe("DIAMOND_SWORD", null, null, null, 0, null, null);
        Probe worn = new Probe("DIAMOND_SWORD", null, null, null, 40, "<red>Blade", "minecraft:sharpness:5");
        assert score(fresh, newSword) == 2;
        assert score(fresh, worn) == -1;
        assert score(named, worn) == 2;
        assert score(named, newSword) == -1;
        assert score(sharp, worn) == 2;
        assert score(sharp, newSword) == -1;
        assert bestIndex(List.of(new Filter("DIAMOND_SWORD", null, null, null), named), worn) == 1;

        List<Filter> spears = List.of(new Filter("WOODEN_SPEAR", null, null, null), new Filter("IRON_SPEAR", null, null, null));
        assert scoreAny(spears, new Probe("IRON_SPEAR", null, null, null)) == 1;
        assert scoreAny(spears, vanillaMace) == -1;
        assert scoreAny(List.of(), vanillaMace) == -1;
    }
}
