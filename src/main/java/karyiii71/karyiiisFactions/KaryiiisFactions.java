package karyiii71.karyiiisFactions;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;

public class KaryiiisFactions extends JavaPlugin {

    private FactionsManager factionsManager;

    @Override
    public void onEnable() {

        factionsManager = new FactionsManager(this);
        KFCommand command = new KFCommand(this, factionsManager);

        getLifecycleManager().registerEventHandler(
                LifecycleEvents.COMMANDS,
                event -> event.registrar().register(command.build())
        );
    }

    @Override
    public void onDisable() {

    }

    public FactionsManager getFactionsManager() {
        return factionsManager;
    }
}
