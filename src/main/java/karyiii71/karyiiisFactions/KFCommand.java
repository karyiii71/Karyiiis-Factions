package karyiii71.karyiiisFactions;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.UUID;

public class KFCommand {

    private final KaryiiisFactions plugin;
    private final FactionsManager factionsManager;

    public KFCommand(KaryiiisFactions plugin, FactionsManager factionsManager) {
        this.plugin = plugin;
        this.factionsManager = factionsManager;
    }

    //Command Tree
    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("kf")
                .then(Commands.literal("create")
                        .then(Commands.argument("color", StringArgumentType.word())
                                .executes(context -> {
                                    // Variables
                                    ChatColor color;
                                    CommandSender sender = context.getSource().getSender();
                                    UUID uuid;
                                    // Check if executer of the command is a player
                                    if (sender instanceof Player player) {
                                        uuid = player.getUniqueId();
                                    } else {
                                        Component message = Component.text("Only a player can execute this command.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if the argument is one of the colors
                                    if (wordToChatolor(context.getArgument("color", String.class)) == null) {
                                        Component message = Component.text("That is not one of the colors.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    } else {
                                        color = wordToChatolor(context.getArgument("color", String.class));
                                    }
                                    // Check if a faction with that color already exists
                                    if (factionsManager.isActive(factionsManager.getIDThroughColor(color))) {
                                        Component message = Component.text("A faction with that color already exists.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if player is already in a faction
                                    if (factionsManager.getIDThroughMember(uuid) != -1) {
                                        Component message = Component.text("You are already in a faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Execute command
                                    Component message = Component.text("Faction Created.", NamedTextColor.GREEN);
                                    factionsManager.create(uuid, color);
                                    sender.sendMessage(message);
                                    return 1;
                                })))
                .then(Commands.literal("color")
                        .then(Commands.argument("color", StringArgumentType.word())
                                .executes(context -> {
                                    // Variables
                                    CommandSender sender = context.getSource().getSender();
                                    ChatColor color;
                                    int newID;
                                    int oldID;
                                    UUID uuid;
                                    // Check if executer of the command is a player
                                    if (sender instanceof Player player) {
                                        uuid = player.getUniqueId();
                                        oldID = factionsManager.getIDThroughMember(uuid);
                                    } else {
                                        Component message = Component.text("Only a player can execute this command.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if the argument is one of the colors
                                    if (wordToChatolor(context.getArgument("color", String.class)) == null) {
                                        Component message = Component.text("That is not one of the colors.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    } else {
                                        color = wordToChatolor(context.getArgument("color", String.class));
                                        newID = factionsManager.getIDThroughColor(color);
                                    }
                                    // Check if faction exists
                                    if (!(factionsManager.isActive(oldID))) {
                                        Component message = Component.text("Your faction does not exist.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if sender is in a faction
                                    if (factionsManager.getIDThroughMember(uuid) == -1) {
                                        Component message = Component.text("You are not in a faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if sender is the leader of their faction
                                    if (!uuid.equals(factionsManager.getLeader(oldID))) {
                                        Component message = Component.text("You are not the leader of this faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if faction with that color already exists
                                    if (factionsManager.isActive(newID)) {
                                        Component message = Component.text("A faction with this color already exists.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Execute command
                                    factionsManager.changeColor(oldID, color);
                                    Component message = Component.text("Your faction color is now ")
                                            .append(Component.text(context.getArgument("color", String.class), CCtoNTC(color)))
                                            .append(Component.text(".", NamedTextColor.GREEN));
                                    sender.sendMessage(message);
                                    return 1;
                                })))
                .then(Commands.literal("leader")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .executes(context -> {
                                    // Variables
                                    CommandSender sender = context.getSource().getSender();
                                    ChatColor color;
                                    int id;
                                    UUID uuid;
                                    Player invitee;
                                    UUID inviteeUUID;
                                    String inviteeName;
                                    // Check if executer of the command is a player
                                    if (sender instanceof Player player) {
                                        uuid = player.getUniqueId();
                                        PlayerSelectorArgumentResolver inviteePSAR = context.getArgument("player", PlayerSelectorArgumentResolver.class);
                                        invitee = inviteePSAR.resolve(context.getSource()).getFirst();
                                        inviteeUUID = invitee.getUniqueId();
                                        inviteeName = invitee.getName();
                                    } else {
                                        Component message = Component.text("Only a player can execute this command.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if sender is in a faction
                                    if (factionsManager.getIDThroughMember(uuid) == -1) {
                                        Component message = Component.text("You are not in a faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    } else {
                                        id = factionsManager.getIDThroughMember(uuid);
                                        color = factionsManager.getColor(id);
                                    }
                                    // Check if faction exists
                                    if (!(factionsManager.isActive(id))) {
                                        Component message = Component.text("Your faction does not exist.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if sender is the leader of their faction
                                    if (!uuid.equals(factionsManager.getLeader(id))) {
                                        Component message = Component.text("You are not the leader of this faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if invitee is not in faction
                                    if (id != factionsManager.getIDThroughMember(inviteeUUID)) {
                                        Component message = Component.text(inviteeName + " is not in your faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Execute Command
                                    Component message1 = Component.text("Invite sent.", NamedTextColor.GREEN);
                                    sender.sendMessage(message1);
                                    Component invite = Component.text("Would you like to be the leader of ", NamedTextColor.YELLOW)
                                            .append(Component.text(factionsManager.getColorName(id), CCtoNTC(color)))
                                            .append(Component.text(" faction?\n", NamedTextColor.YELLOW))
                                            .append(Component.text("[YES] ", NamedTextColor.GREEN)
                                                    .clickEvent(ClickEvent.callback(audience -> {
                                                        if (uuid.equals(factionsManager.getLeader(id))
                                                                && !inviteeUUID.equals(factionsManager.getLeader(id))
                                                                && factionsManager.isActive(id)
                                                                && id == factionsManager.getIDThroughMember(inviteeUUID)) {
                                                            // Check who is clicking
                                                            if (!(audience instanceof Player clickingPlayer)) {
                                                                return;
                                                            }
                                                            if (!clickingPlayer.getUniqueId().equals(inviteeUUID)) {
                                                                return;
                                                            }
                                                            // Proceed
                                                            Component message2 = Component.text("You are now the leader of ", NamedTextColor.GREEN)
                                                                    .append(Component.text(factionsManager.getColorName(id), CCtoNTC(color)))
                                                                    .append(Component.text(" faction.", NamedTextColor.GREEN));
                                                            invitee.sendMessage(message2);
                                                            Component message3 = Component.text(inviteeName + " is now the leader of ", NamedTextColor.GREEN)
                                                                    .append(Component.text(factionsManager.getColorName(id), CCtoNTC(color)))
                                                                    .append(Component.text(" faction.", NamedTextColor.GREEN));
                                                            sender.sendMessage(message3);
                                                            factionsManager.setLeader(id, inviteeUUID);
                                                        } else {
                                                            Component message4 = Component.text("Invite Invalid.", NamedTextColor.RED);
                                                            invitee.sendMessage(message4);
                                                        }
                                                    })))
                                            .append(Component.text("[NO]", NamedTextColor.RED)
                                                    .clickEvent(ClickEvent.callback(audience -> {
                                                        if (uuid.equals(factionsManager.getLeader(id))
                                                                && !inviteeUUID.equals(factionsManager.getLeader(id))
                                                                && factionsManager.isActive(id)
                                                                && id == factionsManager.getIDThroughMember(inviteeUUID)) {
                                                            // Check who is clicking
                                                            if (!(audience instanceof Player clickingPlayer)) {
                                                                return;
                                                            }
                                                            if (!clickingPlayer.getUniqueId().equals(inviteeUUID)) {
                                                                return;
                                                            }
                                                            // Proceed
                                                            Component message5 = Component.text("Invite Declined.", NamedTextColor.RED);
                                                            sender.sendMessage(message5);
                                                            invitee.sendMessage(message5);
                                                        } else {
                                                            Component message6 = Component.text("Invite Invalid.", NamedTextColor.RED);
                                                            invitee.sendMessage(message6);
                                                        }
                                                    })));
                                    invitee.sendMessage(invite);
                                    return 1;
                                })))
                .then(Commands.literal("invite")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .executes(context -> {
                                    // Variables
                                    CommandSender sender = context.getSource().getSender();
                                    int id;
                                    UUID uuid;
                                    ChatColor color;
                                    Player invitee;
                                    UUID inviteeUUID;
                                    String inviteeName;
                                    // Check if executer of the command is a player
                                    if (sender instanceof Player player) {
                                        uuid = player.getUniqueId();
                                        PlayerSelectorArgumentResolver inviteePSAR = context.getArgument("player", PlayerSelectorArgumentResolver.class);
                                        invitee = inviteePSAR.resolve(context.getSource()).getFirst();
                                        inviteeUUID = invitee.getUniqueId();
                                        inviteeName = invitee.getName();
                                    } else {
                                        Component message = Component.text("Only a player can execute this command.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if sender is in a faction
                                    if (factionsManager.getIDThroughMember(uuid) == -1) {
                                        Component message = Component.text("You are not in a faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    } else {
                                        id = factionsManager.getIDThroughMember(uuid);
                                        color = factionsManager.getColor(id);
                                    }
                                    // Check if faction exists
                                    if (!(factionsManager.isActive(id))) {
                                        Component message = Component.text("Your faction does not exist.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if sender is the leader of their faction
                                    if (!uuid.equals(factionsManager.getLeader(id))) {
                                        Component message = Component.text("You are not the leader of this faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if invitee is already a member of the faction
                                    if (factionsManager.getIDThroughMember(inviteeUUID) == id) {
                                        Component message = Component.text(inviteeName + " is already a member of your faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if invitee is in another faction
                                    if (id != factionsManager.getIDThroughMember(inviteeUUID) && -1 != factionsManager.getIDThroughMember(inviteeUUID)) {
                                        Component message = Component.text(inviteeName + " is in another faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Execute Command
                                    Component message1 = Component.text("Invite sent.", NamedTextColor.GREEN);
                                    sender.sendMessage(message1);
                                    Component invite = Component.text("Would you like to join ", NamedTextColor.YELLOW)
                                            .append(Component.text(factionsManager.getColorName(id), CCtoNTC(color)))
                                            .append(Component.text(" faction?\n", NamedTextColor.YELLOW))
                                            .append(Component.text("[YES] ", NamedTextColor.GREEN)
                                                    .clickEvent(ClickEvent.callback(audience -> {
                                                        if (uuid.equals(factionsManager.getLeader(id))
                                                                && !inviteeUUID.equals(factionsManager.getLeader(id))
                                                                && factionsManager.isActive(id)
                                                                && factionsManager.getIDThroughMember(inviteeUUID) == -1) {
                                                            // Check who clicking typeshiiiiiii 67676767676767676767676767 idk extra security or sum
                                                            if (!(audience instanceof Player clickingPlayer)) {
                                                                return;
                                                            }
                                                            if (!clickingPlayer.getUniqueId().equals(inviteeUUID)) {
                                                                return;
                                                            }
                                                            // Alr you can do the rest
                                                            Component message2 = Component.text("You are now a member of ", NamedTextColor.GREEN)
                                                                    .append(Component.text(factionsManager.getColorName(id), CCtoNTC(color)))
                                                                    .append(Component.text(" faction.", NamedTextColor.GREEN));
                                                            invitee.sendMessage(message2);
                                                            Component message3 = Component.text(inviteeName + " is now a member of ", NamedTextColor.GREEN)
                                                                    .append(Component.text(factionsManager.getColorName(id), CCtoNTC(color)))
                                                                    .append(Component.text(" faction.", NamedTextColor.GREEN));
                                                            sender.sendMessage(message3);
                                                            factionsManager.addMember(id, inviteeUUID);
                                                        } else {
                                                            Component message4 = Component.text("Invite Invalid.", NamedTextColor.RED);
                                                            invitee.sendMessage(message4);
                                                        }
                                                    })))
                                            .append(Component.text("[NO]", NamedTextColor.RED)
                                                    .clickEvent(ClickEvent.callback(audience -> {
                                                        if (uuid.equals(factionsManager.getLeader(id))
                                                                && !inviteeUUID.equals(factionsManager.getLeader(id))
                                                                && factionsManager.isActive(id)
                                                                && -1 == factionsManager.getIDThroughMember(inviteeUUID)) {
                                                            // Check who is clicking
                                                            if (!(audience instanceof Player clickingPlayer)) {
                                                                return;
                                                            }
                                                            if (!clickingPlayer.getUniqueId().equals(inviteeUUID)) {
                                                                return;
                                                            }
                                                            // Proceed
                                                            Component message5 = Component.text("Invite Declined.", NamedTextColor.RED);
                                                            sender.sendMessage(message5);
                                                            invitee.sendMessage(message5);
                                                        } else {
                                                            Component message6 = Component.text("Invite Invalid.", NamedTextColor.RED);
                                                            invitee.sendMessage(message6);
                                                        }
                                                    })));
                                    invitee.sendMessage(invite);
                                    return 1;
                                })))
                .then(Commands.literal("kick")
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .executes(context -> {
                                    // Variables
                                    CommandSender sender = context.getSource().getSender();
                                    int id;
                                    UUID uuid;
                                    ChatColor color;
                                    Player kickee;
                                    UUID kickeeUUID;
                                    String kickeeName;
                                    // Check if executer of the command is a player
                                    if (sender instanceof Player player) {
                                        uuid = player.getUniqueId();
                                        PlayerSelectorArgumentResolver kickeePSAR = context.getArgument("player", PlayerSelectorArgumentResolver.class);
                                        kickee = kickeePSAR.resolve(context.getSource()).getFirst();
                                        kickeeUUID = kickee.getUniqueId();
                                        kickeeName = kickee.getName();
                                    } else {
                                        Component message = Component.text("Only a player can execute this command.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if sender is in a faction
                                    if (factionsManager.getIDThroughMember(uuid) == -1) {
                                        Component message = Component.text("You are not in a faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    } else {
                                        id = factionsManager.getIDThroughMember(uuid);
                                        color = factionsManager.getColor(id);
                                    }
                                    // Check if faction exists
                                    if (!(factionsManager.isActive(id))) {
                                        Component message = Component.text("Your faction does not exist.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if sender is the leader of their faction
                                    if (!uuid.equals(factionsManager.getLeader(id))) {
                                        Component message = Component.text("You are not the leader of this faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if kickee is not in this faction
                                    if (id != factionsManager.getIDThroughMember(kickeeUUID)) {
                                        Component message = Component.text(kickeeName + " is not in your faction.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Check if kickee is the leader
                                    if (kickeeUUID.equals(uuid)) {
                                        Component message = Component.text("You cannot kick yourself.", NamedTextColor.RED);
                                        sender.sendMessage(message);
                                        return 0;
                                    }
                                    // Execute Command
                                    factionsManager.removeMember(id, kickeeUUID);
                                    Component senderMessage = Component.text("Kicked " + kickeeName + " from ", NamedTextColor.GREEN)
                                            .append(Component.text(factionsManager.getColorName(id), CCtoNTC(color)))
                                            .append(Component.text(" faction.", NamedTextColor.GREEN));
                                    sender.sendMessage(senderMessage);
                                    Component kickeeMessage = Component.text("You have been kicked from ", NamedTextColor.YELLOW)
                                            .append(Component.text(factionsManager.getColorName(id), CCtoNTC(color)))
                                            .append(Component.text(" faction.", NamedTextColor.YELLOW));
                                    kickee.sendMessage(kickeeMessage);
                                    return 1;
                                })))
                .then(Commands.literal("disband")
                        .executes(context -> {
                            // Variables
                            CommandSender sender = context.getSource().getSender();
                            int id;
                            UUID uuid;
                            ChatColor color;
                            // Check if executer of the command is a player
                            if (sender instanceof Player player) {
                                uuid = player.getUniqueId();
                            } else {
                                Component message = Component.text("Only a player can execute this command.", NamedTextColor.RED);
                                sender.sendMessage(message);
                                return 0;
                            }
                            // Check if sender is in a faction
                            if (factionsManager.getIDThroughMember(uuid) == -1) {
                                Component message = Component.text("You are not in a faction.", NamedTextColor.RED);
                                sender.sendMessage(message);
                                return 0;
                            } else {
                                id = factionsManager.getIDThroughMember(uuid);
                                color = factionsManager.getColor(id);
                            }
                            // Check if faction exists
                            if (!(factionsManager.isActive(id))) {
                                Component message = Component.text("Your faction does not exist.", NamedTextColor.RED);
                                sender.sendMessage(message);
                                return 0;
                            }
                            // Check if sender is the leader of their faction
                            if (!uuid.equals(factionsManager.getLeader(id))) {
                                Component message = Component.text("You are not the leader of this faction.", NamedTextColor.RED);
                                sender.sendMessage(message);
                                return 0;
                            }
                            // Execute Command
                            Component senderMessage = Component.text(factionsManager.getColorName(id), CCtoNTC(color))
                                    .append(Component.text(" faction has been disbanded.", NamedTextColor.GREEN));
                            Component kickeeMessage = Component.text(factionsManager.getColorName(id), CCtoNTC(color))
                                    .append(Component.text(" faction has been disbanded.", NamedTextColor.YELLOW));
                            sender.sendMessage(senderMessage);
                            ArrayList<UUID> membersList = factionsManager.getMembers(id);
                            for (UUID memberUUID : membersList) {
                                Player kickee = Bukkit.getPlayer(memberUUID);
                                if (kickee != null) {
                                    kickee.sendMessage(kickeeMessage);
                                }
                            }
                            factionsManager.delete(id);
                            return 1;
                        }))
                .then(Commands.literal("leave")
                        .executes(context -> {
                            // Variables
                            CommandSender sender = context.getSource().getSender();
                            int id;
                            UUID uuid;
                            ChatColor color;
                            // Check if executer of the command is a player
                            if (sender instanceof Player player) {
                                uuid = player.getUniqueId();
                            } else {
                                Component message = Component.text("Only a player can execute this command.", NamedTextColor.RED);
                                sender.sendMessage(message);
                                return 0;
                            }
                            // Check if sender is in a faction
                            if (factionsManager.getIDThroughMember(uuid) == -1) {
                                Component message = Component.text("You are not in a faction.", NamedTextColor.RED);
                                sender.sendMessage(message);
                                return 0;
                            } else {
                                id = factionsManager.getIDThroughMember(uuid);
                                color = factionsManager.getColor(id);
                            }
                            // Check if faction exists
                            if (!(factionsManager.isActive(id))) {
                                Component message = Component.text("Your faction does not exist.", NamedTextColor.RED);
                                sender.sendMessage(message);
                                return 0;
                            }
                            // Check if sender is the leader of their faction
                            if (uuid.equals(factionsManager.getLeader(id))) {
                                Component message = Component.text("You are the leader of this faction.", NamedTextColor.RED);
                                sender.sendMessage(message);
                                return 0;
                            }
                            // Execute Command
                            Component message = Component.text("You are no longer a member of ", NamedTextColor.YELLOW)
                                    .append(Component.text(factionsManager.getColorName(id), CCtoNTC(color)))
                                    .append(Component.text(" faction.", NamedTextColor.YELLOW));
                            sender.sendMessage(message);
                            factionsManager.removeMember(id, uuid);
                            return 1;
                        }))
                .then(Commands.literal("info")
                        .executes(context -> {
                            // Variable
                            CommandSender sender = context.getSource().getSender();
                            // Check if executer of the command is a player
                            if (!(sender instanceof Player player)) {
                                Component message = Component.text("Only a player can execute this command.", NamedTextColor.RED);
                                sender.sendMessage(message);
                                return 0;
                            }
                            // Execute Command
                            Component message = Component.text("LIST OF COMMANDS", NamedTextColor.YELLOW)
                                    .decorate(TextDecoration.BOLD)
                                    .append(Component.text("\n/kf create <color>", NamedTextColor.YELLOW)
                                            .decorate(TextDecoration.BOLD))
                                    .append(Component.text("\nCreates a faction with a specific color", NamedTextColor.WHITE))
                                    .append(Component.text("\n/kf color <color>", NamedTextColor.YELLOW)
                                            .decorate(TextDecoration.BOLD))
                                    .append(Component.text("\nRecolors your faction", NamedTextColor.WHITE))
                                    .append(Component.text("\n/kf leader <player>", NamedTextColor.YELLOW)
                                            .decorate(TextDecoration.BOLD))
                                    .append(Component.text("\nTransfers leadership of your faction", NamedTextColor.WHITE))
                                    .append(Component.text("\n/kf invite <player>", NamedTextColor.YELLOW)
                                            .decorate(TextDecoration.BOLD))
                                    .append(Component.text("\nInvites a player to your faction.", NamedTextColor.WHITE))
                                    .append(Component.text("\n/kf kick <player>", NamedTextColor.YELLOW)
                                            .decorate(TextDecoration.BOLD))
                                    .append(Component.text("\nKicks a player from your faction.", NamedTextColor.WHITE))
                                    .append(Component.text("\n/kf disband", NamedTextColor.YELLOW)
                                            .decorate(TextDecoration.BOLD))
                                    .append(Component.text("\nDisbands the faction.", NamedTextColor.WHITE))
                                    .append(Component.text("\n/kf leave", NamedTextColor.YELLOW)
                                            .decorate(TextDecoration.BOLD))
                                    .append(Component.text("\nLeaves the faction you are currently in", NamedTextColor.WHITE))
                                    .append(Component.text("\n/kf info", NamedTextColor.YELLOW)
                                            .decorate(TextDecoration.BOLD))
                                    .append(Component.text("\nProvides a list of every Karyiiis Factions command", NamedTextColor.WHITE))
                                    .append(Component.text("\n/kf colors", NamedTextColor.YELLOW)
                                            .decorate(TextDecoration.BOLD))
                                    .append(Component.text("\nProvides a list of colors", NamedTextColor.WHITE));
                            sender.sendMessage(message);
                            return 1;
                        }))
                .then(Commands.literal("colors")
                        .executes(context -> {
                            // Variable
                            CommandSender sender = context.getSource().getSender();
                            // Check if executer of the command is a player
                            if (!(sender instanceof Player player)) {
                                Component message = Component.text("Only a player can execute this command.", NamedTextColor.RED);
                                sender.sendMessage(message);
                                return 0;
                            }
                            Component message = Component.text("LIST OF COLORS", NamedTextColor.YELLOW)
                                    .decorate(TextDecoration.BOLD)
                                    .append(Component.text("\nMaroon", NamedTextColor.DARK_RED))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(1)), NamedTextColor.WHITE))
                                    .append(Component.text("\nRed", NamedTextColor.RED))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(2)), NamedTextColor.WHITE))
                                    .append(Component.text("\nOrange", NamedTextColor.GOLD))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(3)), NamedTextColor.WHITE))
                                    .append(Component.text("\nYellow", NamedTextColor.YELLOW))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(4)), NamedTextColor.WHITE))
                                    .append(Component.text("\nLime", NamedTextColor.GREEN))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(5)), NamedTextColor.WHITE))
                                    .append(Component.text("\nGreen", NamedTextColor.DARK_GREEN))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(6)), NamedTextColor.WHITE))
                                    .append(Component.text("\nAqua", NamedTextColor.AQUA))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(7)), NamedTextColor.WHITE))
                                    .append(Component.text("\nTeal", NamedTextColor.DARK_AQUA))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(8)), NamedTextColor.WHITE))
                                    .append(Component.text("\nBlue", NamedTextColor.BLUE))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(9)), NamedTextColor.WHITE))
                                    .append(Component.text("\nNavy", NamedTextColor.DARK_BLUE))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(10)), NamedTextColor.WHITE))
                                    .append(Component.text("\nPurple", NamedTextColor.DARK_PURPLE))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(11)), NamedTextColor.WHITE))
                                    .append(Component.text("\nPink", NamedTextColor.LIGHT_PURPLE))
                                    .append(Component.text(" - " + boolToWord(factionsManager.isActive(12)), NamedTextColor.WHITE));
                            sender.sendMessage(message);
                            return 1;
                        }))
                .build();
    }

    private String boolToWord(boolean bool) {
        if (bool) {
            return "Taken";
        } else {
            return "Avaliable";
        }
    }

    private ChatColor wordToChatolor(String word) {
        return switch (word.toLowerCase()) {
            case "maroon" -> ChatColor.DARK_RED;
            case "red" -> ChatColor.RED;
            case "orange" -> ChatColor.GOLD;
            case "yellow" -> ChatColor.YELLOW;
            case "lime" -> ChatColor.GREEN;
            case "green" -> ChatColor.DARK_GREEN;
            case "aqua" -> ChatColor.AQUA;
            case "teal" -> ChatColor.DARK_AQUA;
            case "blue" -> ChatColor.BLUE;
            case "navy" -> ChatColor.DARK_BLUE;
            case "purple" -> ChatColor.DARK_PURPLE;
            case "pink" -> ChatColor.LIGHT_PURPLE;
            default -> null;
        };
    }

    private NamedTextColor CCtoNTC(ChatColor color) {
        if (color == ChatColor.DARK_RED) {
            return NamedTextColor.DARK_RED;
        } else if (color == ChatColor.RED) {
            return NamedTextColor.RED;
        } else if (color == ChatColor.GOLD) {
            return NamedTextColor.GOLD;
        } else if (color == ChatColor.YELLOW) {
            return NamedTextColor.YELLOW;
        } else if (color == ChatColor.GREEN) {
            return NamedTextColor.GREEN;
        } else if (color == ChatColor.DARK_GREEN) {
            return NamedTextColor.DARK_GREEN;
        } else if (color == ChatColor.AQUA) {
            return NamedTextColor.AQUA;
        } else if (color == ChatColor.DARK_AQUA) {
            return NamedTextColor.DARK_AQUA;
        } else if (color == ChatColor.BLUE) {
            return NamedTextColor.BLUE;
        } else if (color == ChatColor.DARK_BLUE) {
            return NamedTextColor.DARK_BLUE;
        } else if (color == ChatColor.DARK_PURPLE) {
            return NamedTextColor.DARK_PURPLE;
        } else if (color == ChatColor.LIGHT_PURPLE) {
            return NamedTextColor.LIGHT_PURPLE;
        } else {
            return null;
        }
    }

}
