# Karyiii's Factions
This is a factions and territory server plugin using custom beacons. It is built for NoNameSMP season 2 as an attempt to support builders and PvPers in one server (not the popular NoNameSMP). 

## Features
A nether ingot creates an artificial nether star.
3 obsidian, 5 glass, and one artificial nether star creates a faction beacon. Its like a regular beacon but red. The territory border and beacon beam are colored with the team color. 

The territory size given by placing the beacon beacon depends on the material used to create the base and the amount of levels.\
(Iron < Gold < Emerald < Diamond < Netherite) (1 < 2 < 3 < 4 levels)

If a faction member dies in their own territory, the radius shrinks temporarily. 
In wilderness, normal Minecraft rules apply. In other’s territory, any block you break or place (including explosions) will return to its original state after some time. Additionally you can't open containers or hurt mobs.

## Commands
/kf create color \
Creates a faction with a specific color

/kf color color \
Recolors your faction

/kf leader player\
Makes another player faction leader

/kf invite player\
Invites a player to your faction

/kf kick player\
Kicks a player from your faction

/kf disband\
Deletes the faction

/kf leave\
Leaves the factions you are currently in

/kf info\
Explains every command to the player

/kf listofcolors\
Lists every color to the player

## Progress
In case anyone from the server helps with this or wants to see how close to finishing the plugin is.
- Finished factions.yml and FactionsManager class.
