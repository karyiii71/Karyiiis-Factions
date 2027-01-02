package karyiii71.karyiiisFactions;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class FactionsManager {

    private final JavaPlugin plugin;
    private final File file;
    private final FileConfiguration config;

    public FactionsManager(JavaPlugin plugin) {
        this.plugin = plugin;
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        file = new File(plugin.getDataFolder(), "factions.yml");
        if (!file.exists()) {
            plugin.saveResource("factions.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(file);
    }

    // Get through ID

    public ChatColor getColor(int id) {
        return ChatColor.getByChar(config.getString("factions." + id + ".color").charAt(0));
    }

    public UUID getLeader(int id) {
        return UUID.fromString(config.getString("factions." + id + ".leader"));
    }

    public boolean isActive(int id) {
        return config.getBoolean("factions." + id + ".active");
    }

    public ArrayList<UUID> getMembers(int id) {
        ArrayList<UUID> returnlist = new ArrayList<>();
        List<String> members = config.getStringList("factions." + id + ".members");
        for (String member : members) {
            returnlist.add(UUID.fromString(member));
        }
        return returnlist;
    }

    public String getColorName(int id) {
        return config.getString("factions." + id + ".colorName");
    }

    // Get ID

    public int getIDThroughLeader(UUID leader) {
        String leaderString = leader.toString();
        for (int i = 1;i <= 12;i++) {
            if (Objects.equals(leaderString, config.getString("factions." + i + ".leader"))) {
                return config.getInt("factions." + i + ".id");
            }
        }
        return -1;
    }

    public int getIDThroughMember(UUID member) {
        String memberString = member.toString();
        for (int i = 1;i <= 12;i++) {
            List<String> membersList = config.getStringList("factions." + i + ".members");
            if (membersList.contains(memberString)) {
                return config.getInt("factions." + i + ".id");
            }
        }
        return -1;
    }

    public int getIDThroughColor(ChatColor color) {
        String colorChar = String.valueOf(color.getChar());
        for (int i = 1;i <= 12;i++) {
            if (colorChar.equals(config.getString("factions." + i + ".color"))) {
                return config.getInt("factions." + i + ".id");
            }
        }
        return -1;
    }

    // Other Methods

    public void delete(int id) {
        config.set("factions." + id + ".active", false);
        config.set("factions." + id + ".leader", null);
        config.set("factions." + id + ".members", new ArrayList<>());
        save();
    }

    public void create(UUID leader, ChatColor color) {
        int id = getIDThroughColor(color);
        if (id == -1) return;
        config.set("factions." + id + ".active", true);
        config.set("factions." + id + ".leader", leader.toString());
        List<String> members = new ArrayList<>();
        members.add(leader.toString());
        config.set("factions." + id + ".members", members);
        save();
    }

    public void changeColor(int oldID, ChatColor color) {
        int newID = getIDThroughColor(color);
        if (!isValidID(oldID) || !isValidID(newID)) return;
        if (!isActive(oldID) || isActive(newID)) return;
        config.set("factions." + newID + ".active", true);
        config.set("factions." + newID + ".members", config.getList("factions." + oldID + ".members"));
        config.set("factions." + newID + ".leader", config.getString("factions." + oldID + ".leader"));
        delete(oldID);
        save();
    }

    public void setLeader(int id, UUID leader) {
        config.set("factions." + id + ".leader", leader.toString());
        save();
    }

    public void addMember(int id, UUID member) {
        List<String> members = config.getStringList("factions." + id + ".members");
        if (members.contains(member.toString())) {
            return;
        }
        members.add(member.toString());
        config.set("factions." + id + ".members", members);
        save();
    }

    public void removeMember(int id, UUID member) {
        List<String> members = config.getStringList("factions." + id + ".members");
        members.remove(member.toString());
        config.set("factions." + id + ".members", members);
        save();
    }

    public void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean isValidID(int id) {
        return id >= 1 && id <= 12;
    }

}
