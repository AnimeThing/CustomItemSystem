package animething.customitemsystem.BaseCustomItemCode;

import animething.customitemsystem.Main;

import java.util.ArrayList;
import java.util.List;

public class AbilityRegistry {
    private final static List<Ability> _abilityList = new ArrayList<>();
    public static Main main;

    public static void AddAbility(Ability ability) {
        _abilityList.add(ability);
    }

    public static List<Ability> GetAbilities() {
        return _abilityList;
    }
}
