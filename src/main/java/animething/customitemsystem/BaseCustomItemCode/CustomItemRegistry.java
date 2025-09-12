package animething.customitemsystem.BaseCustomItemCode;

import animething.customitemsystem.Main;

import java.util.ArrayList;
import java.util.List;

public class CustomItemRegistry {
    private final List<CustomItem> _customItemList = new ArrayList<>();
    public final Main _main;

    public CustomItemRegistry(Main _main){
        this._main = _main;
    }

    public void AddItemToList(CustomItem item){
        _customItemList.add(item);
    }

    public List<CustomItem> getCustomItems() {
        return _customItemList;
    }

}
