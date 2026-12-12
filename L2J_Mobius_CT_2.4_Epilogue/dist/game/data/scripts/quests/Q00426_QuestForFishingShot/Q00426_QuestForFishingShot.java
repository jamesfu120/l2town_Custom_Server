/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package quests.Q00426_QuestForFishingShot;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Quest for Fishing Shot (426)
 * @author Zealar, Mobius
 */
public class Q00426_QuestForFishingShot extends Quest
{
	private static final int[] NPC =
	{
		31562, // Klufe
		31563, // Perelin
		31564, // Mishini
		31565, // Ogord
		31566, // Ropfi
		31567, // Bleaker
		31568, // Pamfus
		31569, // Cyano
		31570, // Lanosco
		31571, // Hufs
		31572, // O'Fulle
		31573, // Monakan
		31574, // Willie
		31575, // Litulon
		31576, // Berix
		31577, // Linnaeus
		31578, // Hilgendorf
		31579, // Klaus
		31696, // Platis
		31697, // Eindarkner
		31989, // Batidae
		32007, // Galba
		32348, // Burang
	};
	private static final Map<Integer, ChanceReward> MOBS = new HashMap<>(240);
	static
	{
		MOBS.put(20005, new ChanceReward(45, 1, 0)); // Imp Elder
		MOBS.put(20013, new ChanceReward(100, 1, 0)); // Dryad
		MOBS.put(20016, new ChanceReward(100, 1, 0)); // Stone Golem
		MOBS.put(20017, new ChanceReward(115, 1, 0)); // Vuku Orc Fighter
		MOBS.put(20030, new ChanceReward(105, 1, 0)); // Langk Lizardman
		MOBS.put(20044, new ChanceReward(125, 1, 0)); // Lirein Elder
		MOBS.put(20046, new ChanceReward(100, 1, 0)); // Stink Zombie
		MOBS.put(20047, new ChanceReward(100, 1, 0)); // Sukar Wererat Leader
		MOBS.put(20050, new ChanceReward(140, 1, 0)); // Arachnid Predator
		MOBS.put(20058, new ChanceReward(140, 1, 0)); // Ol Mahum Guard
		MOBS.put(20063, new ChanceReward(160, 1, 0)); // Ol Mahum Shooter
		MOBS.put(20066, new ChanceReward(170, 1, 0)); // Ol Mahum Captain
		MOBS.put(20070, new ChanceReward(180, 1, 0)); // Lesser Basilisk
		MOBS.put(20074, new ChanceReward(195, 1, 0)); // Androscorpio
		MOBS.put(20077, new ChanceReward(205, 1, 0)); // Androscorpio Hunter
		MOBS.put(20078, new ChanceReward(205, 1, 0)); // Whispering Wind
		MOBS.put(20079, new ChanceReward(205, 1, 0)); // Ant
		MOBS.put(20080, new ChanceReward(220, 1, 0)); // Ant Captain
		MOBS.put(20081, new ChanceReward(370, 1, 0)); // Ant Overseer
		MOBS.put(20083, new ChanceReward(245, 1, 0)); // Granite Golem
		MOBS.put(20084, new ChanceReward(255, 1, 0)); // Ant Patrol
		MOBS.put(20085, new ChanceReward(265, 1, 0)); // Puncher
		MOBS.put(20087, new ChanceReward(565, 1, 0)); // Ant Soldier
		MOBS.put(20088, new ChanceReward(605, 1, 0)); // Ant Warrior Captain
		MOBS.put(20089, new ChanceReward(250, 1, 0)); // Noble Ant
		MOBS.put(20100, new ChanceReward(85, 1, 0)); // Skeleton Archer
		MOBS.put(20105, new ChanceReward(110, 1, 0)); // Dark Horror
		MOBS.put(20115, new ChanceReward(190, 1, 0)); // Undine Noble
		MOBS.put(20120, new ChanceReward(20, 1, 0)); // Wolf
		MOBS.put(20131, new ChanceReward(45, 1, 0)); // Orc Grunt
		MOBS.put(20132, new ChanceReward(70, 1, 0)); // Werewolf
		MOBS.put(20135, new ChanceReward(360, 1, 0)); // Alligator
		MOBS.put(20157, new ChanceReward(235, 1, 0)); // Marsh Stakato
		MOBS.put(20162, new ChanceReward(195, 1, 0)); // Ogre
		MOBS.put(20176, new ChanceReward(280, 1, 0)); // Wyrm
		MOBS.put(20225, new ChanceReward(160, 1, 0)); // Giant Mist Leech
		MOBS.put(20227, new ChanceReward(180, 1, 0)); // Horror Mist Ripper
		MOBS.put(20230, new ChanceReward(260, 1, 0)); // Marsh Stakato Worker
		MOBS.put(20232, new ChanceReward(245, 1, 0)); // Marsh Stakato Soldier
		MOBS.put(20234, new ChanceReward(1000, 1, 0)); // Marsh Stakato Drone
		MOBS.put(20241, new ChanceReward(700, 1, 0)); // Hunter Gargoyle
		MOBS.put(20267, new ChanceReward(215, 1, 0)); // Breka Orc
		MOBS.put(20268, new ChanceReward(295, 1, 0)); // Breka Orc Archer
		MOBS.put(20269, new ChanceReward(255, 1, 0)); // Breka Orc Shaman
		MOBS.put(20270, new ChanceReward(365, 1, 0)); // Breka Orc Overlord
		MOBS.put(20271, new ChanceReward(295, 1, 0)); // Breka Orc Warrior
		MOBS.put(20286, new ChanceReward(700, 1, 0)); // Hunter Gargoyle
		MOBS.put(20308, new ChanceReward(110, 1, 0)); // Hook Spider
		MOBS.put(20312, new ChanceReward(45, 1, 0)); // Rakeclaw Imp Hunter
		MOBS.put(20317, new ChanceReward(20, 1, 0)); // Black Wolf
		MOBS.put(20324, new ChanceReward(85, 1, 0)); // Goblin Brigand Lieutenant
		MOBS.put(20333, new ChanceReward(100, 1, 0)); // Greystone Golem
		MOBS.put(20341, new ChanceReward(100, 1, 0)); // Undead Slave
		MOBS.put(20346, new ChanceReward(85, 1, 0)); // Darkstone Golem
		MOBS.put(20349, new ChanceReward(85, 1, 0)); // Cave Bat
		MOBS.put(20356, new ChanceReward(165, 1, 0)); // Langk Lizardman Leader
		MOBS.put(20357, new ChanceReward(140, 1, 0)); // Langk Lizardman Lieutenant
		MOBS.put(20363, new ChanceReward(70, 1, 0)); // Maraku Werewolf
		MOBS.put(20368, new ChanceReward(85, 1, 0)); // Grave Keeper
		MOBS.put(20386, new ChanceReward(85, 1, 0)); // Balor Orc Fighter
		MOBS.put(20389, new ChanceReward(90, 1, 0)); // Boogle Ratman
		MOBS.put(20403, new ChanceReward(110, 1, 0)); // Hunter Tarantula
		MOBS.put(20404, new ChanceReward(95, 1, 0)); // Silent Horror
		MOBS.put(20433, new ChanceReward(100, 1, 0)); // Festering Bat
		MOBS.put(20448, new ChanceReward(45, 1, 0)); // Utuku Orc Grunt
		MOBS.put(20456, new ChanceReward(20, 1, 0)); // Ashen Wolf
		MOBS.put(20463, new ChanceReward(85, 1, 0)); // Dungeon Skeleton Archer
		MOBS.put(20470, new ChanceReward(45, 1, 0)); // Kaboo Orc Grunt
		MOBS.put(20471, new ChanceReward(85, 1, 0)); // Kaboo Orc Fighter
		MOBS.put(20475, new ChanceReward(20, 1, 0)); // Kasha Wolf
		MOBS.put(20487, new ChanceReward(90, 1, 0)); // Kuruka Ratman
		MOBS.put(20511, new ChanceReward(100, 1, 0)); // Pitchstone Golem
		MOBS.put(20525, new ChanceReward(20, 1, 0)); // Gray Wolf
		MOBS.put(20528, new ChanceReward(100, 1, 0)); // Goblin Lord
		MOBS.put(20536, new ChanceReward(15, 1, 0)); // Elder Brown Keltir
		MOBS.put(20537, new ChanceReward(15, 1, 0)); // Elder Red Keltir
		MOBS.put(20538, new ChanceReward(15, 1, 0)); // Elder Prairie Keltir
		MOBS.put(20539, new ChanceReward(15, 1, 0)); // Elder Longtail Keltir
		MOBS.put(20544, new ChanceReward(15, 1, 0)); // Elder Keltir
		MOBS.put(20550, new ChanceReward(300, 1, 0)); // Guardian Basilisk
		MOBS.put(20551, new ChanceReward(300, 1, 0)); // Road Scavenger
		MOBS.put(20552, new ChanceReward(650, 1, 0)); // Fettered Soul
		MOBS.put(20553, new ChanceReward(335, 1, 0)); // Windsus
		MOBS.put(20554, new ChanceReward(390, 1, 0)); // Grandis
		MOBS.put(20555, new ChanceReward(350, 1, 0)); // Giant Fungus
		MOBS.put(20557, new ChanceReward(390, 1, 0)); // Dire Wyrm
		MOBS.put(20559, new ChanceReward(420, 1, 0)); // Rotting Golem
		MOBS.put(20560, new ChanceReward(440, 1, 0)); // Trisalim Spider
		MOBS.put(20562, new ChanceReward(485, 1, 0)); // Spore Zombie
		MOBS.put(20573, new ChanceReward(545, 1, 0)); // Tarlk Basilisk
		MOBS.put(20575, new ChanceReward(645, 1, 0)); // Oel Mahum Warrior
		MOBS.put(20630, new ChanceReward(350, 1, 0)); // Taik Orc
		MOBS.put(20632, new ChanceReward(475, 1, 0)); // Taik Orc Warrior
		MOBS.put(20634, new ChanceReward(960, 1, 0)); // Taik Orc Captain
		MOBS.put(20636, new ChanceReward(495, 1, 0)); // Forest of Mirrors Ghost
		MOBS.put(20638, new ChanceReward(540, 1, 0)); // Forest of Mirrors Ghost
		MOBS.put(20639, new ChanceReward(280, 2, 1)); // Mirror
		MOBS.put(20641, new ChanceReward(680, 1, 0)); // Harit Lizardman Grunt
		MOBS.put(20643, new ChanceReward(660, 1, 0)); // Harit Lizardman Warrior
		MOBS.put(20644, new ChanceReward(645, 1, 0)); // Harit Lizardman Shaman
		MOBS.put(20648, new ChanceReward(120, 2, 1)); // Paliote
		MOBS.put(20650, new ChanceReward(460, 2, 1)); // Kranrot
		MOBS.put(20651, new ChanceReward(260, 2, 1)); // Gamlin
		MOBS.put(20652, new ChanceReward(335, 2, 1)); // Leogul
		MOBS.put(20655, new ChanceReward(110, 3, 2)); // Lesser Giant Shooter
		MOBS.put(20656, new ChanceReward(150, 3, 2)); // Lesser Giant Scout
		MOBS.put(20657, new ChanceReward(630, 2, 1)); // Lesser Giant Mage
		MOBS.put(20658, new ChanceReward(570, 2, 1)); // Lesser Giant Elder
		MOBS.put(20659, new ChanceReward(440, 1, 0)); // Grave Wanderer
		MOBS.put(20661, new ChanceReward(575, 1, 0)); // Hatar Ratman Thief
		MOBS.put(20663, new ChanceReward(525, 1, 0)); // Hatar Hanishee
		MOBS.put(20665, new ChanceReward(680, 1, 0)); // Taik Orc Supply
		MOBS.put(20667, new ChanceReward(730, 1, 0)); // Farcran
		MOBS.put(20772, new ChanceReward(105, 3, 2)); // Barif's Pet
		MOBS.put(20781, new ChanceReward(270, 1, 0)); // Delu Lizardman Shaman
		MOBS.put(20783, new ChanceReward(140, 1, 0)); // Dread Wolf
		MOBS.put(20784, new ChanceReward(155, 1, 0)); // Tasaba Lizardman
		MOBS.put(20786, new ChanceReward(170, 1, 0)); // Lienrik
		MOBS.put(20788, new ChanceReward(325, 1, 0)); // Rakul
		MOBS.put(20790, new ChanceReward(390, 1, 0)); // Dailaon
		MOBS.put(20792, new ChanceReward(620, 1, 0)); // Farhite
		MOBS.put(20794, new ChanceReward(635, 1, 0)); // Blade Stakato
		MOBS.put(20796, new ChanceReward(640, 1, 0)); // Blade Stakato Warrior
		MOBS.put(20798, new ChanceReward(850, 1, 0)); // Water Giant
		MOBS.put(20800, new ChanceReward(740, 1, 0)); // Eva's Seeker
		MOBS.put(20802, new ChanceReward(900, 1, 0)); // Theeder Mage
		MOBS.put(20804, new ChanceReward(775, 1, 0)); // Crokian Lad
		MOBS.put(20806, new ChanceReward(805, 1, 0)); // Crokian Lad Warrior
		MOBS.put(20808, new ChanceReward(50, 2, 1)); // Nos Lad
		MOBS.put(20809, new ChanceReward(865, 2, 1)); // Ghost of the Tower
		MOBS.put(20810, new ChanceReward(50, 3, 2)); // Hallate's Seer
		MOBS.put(20812, new ChanceReward(490, 3, 2)); // Archer of Despair
		MOBS.put(20814, new ChanceReward(775, 3, 2)); // Blader of Despair
		MOBS.put(20815, new ChanceReward(205, 4, 3)); // Hound Dog of Hallate
		MOBS.put(20816, new ChanceReward(875, 3, 2)); // Hallate's Royal Guard
		MOBS.put(20819, new ChanceReward(280, 3, 2)); // Archer of Abyss
		MOBS.put(20822, new ChanceReward(100, 4, 3)); // Hallate's Maid
		MOBS.put(20824, new ChanceReward(665, 4, 3)); // Hallate's Commander
		MOBS.put(20825, new ChanceReward(620, 4, 3)); // Hallate's Inspector
		MOBS.put(20828, new ChanceReward(935, 5, 4)); // Platinum Tribe Shaman
		MOBS.put(20829, new ChanceReward(115, 7, 6)); // Platinum Tribe Overlord
		MOBS.put(20833, new ChanceReward(455, 1, 0)); // Zaken's Archer
		MOBS.put(20834, new ChanceReward(680, 1, 0)); // Mardian
		MOBS.put(20836, new ChanceReward(785, 1, 0)); // Pirate Zombie
		MOBS.put(20837, new ChanceReward(835, 1, 0)); // Tainted Ogre
		MOBS.put(20839, new ChanceReward(430, 1, 0)); // Unpleasant Humming
		MOBS.put(20841, new ChanceReward(460, 1, 0)); // Fiend Archer
		MOBS.put(20845, new ChanceReward(605, 1, 0)); // Pirate Zombie Captain
		MOBS.put(20847, new ChanceReward(570, 1, 0)); // Veil Master
		MOBS.put(20849, new ChanceReward(585, 1, 0)); // Light Worm
		MOBS.put(20859, new ChanceReward(890, 9, 8)); // Guardian Angel
		MOBS.put(20936, new ChanceReward(290, 1, 0)); // Tanor Silenos
		MOBS.put(20937, new ChanceReward(315, 1, 0)); // Tanor Silenos Grunt
		MOBS.put(20939, new ChanceReward(385, 1, 0)); // Tanor Silenos Warrior
		MOBS.put(20940, new ChanceReward(500, 1, 0)); // Tanor Silenos Shaman
		MOBS.put(20941, new ChanceReward(460, 1, 0)); // Tanor Silenos Chieftain
		MOBS.put(20943, new ChanceReward(345, 1, 0)); // Nightmare Keeper
		MOBS.put(20944, new ChanceReward(335, 1, 0)); // Nightmare Lord
		MOBS.put(20978, new ChanceReward(555, 3, 2)); // Elmoradan's Archer Escort
		MOBS.put(20979, new ChanceReward(980, 2, 1)); // Elmoradan's Maid
		MOBS.put(20983, new ChanceReward(205, 4, 3)); // Binder
		MOBS.put(20991, new ChanceReward(665, 2, 1)); // Swamp Tribe
		MOBS.put(20994, new ChanceReward(590, 2, 1)); // Garden Guard Leader
		MOBS.put(21023, new ChanceReward(170, 1, 0)); // Sobbing Wind
		MOBS.put(21024, new ChanceReward(175, 1, 0)); // Babbling Wind
		MOBS.put(21025, new ChanceReward(185, 1, 0)); // Giggling Wind
		MOBS.put(21026, new ChanceReward(200, 1, 0)); // Singing Wind
		MOBS.put(21034, new ChanceReward(195, 1, 0)); // Ogre
		MOBS.put(21058, new ChanceReward(355, 3, 2)); // Beast Lord
		MOBS.put(21060, new ChanceReward(45, 3, 2)); // Beast Seer
		MOBS.put(21061, new ChanceReward(530, 5, 4)); // Hallate's Guardian
		MOBS.put(21066, new ChanceReward(5, 6, 5)); // Platinum Guardian Shaman
		MOBS.put(21068, new ChanceReward(565, 12, 11)); // Guardian Archangel
		MOBS.put(21071, new ChanceReward(400, 13, 12)); // Seal Archangel
		MOBS.put(21075, new ChanceReward(110, 3, 2)); // Slaughter Bathin
		MOBS.put(21078, new ChanceReward(610, 3, 2)); // Magus Valac
		MOBS.put(21081, new ChanceReward(955, 3, 2)); // Power Angel Amon
		MOBS.put(21100, new ChanceReward(125, 1, 0)); // Langk Lizardman Sentinel
		MOBS.put(21101, new ChanceReward(155, 1, 0)); // Langk Lizardman Shaman
		MOBS.put(21103, new ChanceReward(215, 1, 0)); // Roughly Hewn Rock Golem
		MOBS.put(21105, new ChanceReward(310, 1, 0)); // Delu Lizardman Special Agent
		MOBS.put(21107, new ChanceReward(600, 1, 0)); // Delu Lizardman Commander
		MOBS.put(21117, new ChanceReward(120, 1, 0)); // Kasha Imp
		MOBS.put(21125, new ChanceReward(120, 1, 0)); // Northern Trimden
		MOBS.put(21261, new ChanceReward(650, 1, 0)); // Ol Mahum Transcender
		MOBS.put(21263, new ChanceReward(795, 2, 1)); // Ol Mahum Transcender
		MOBS.put(21264, new ChanceReward(920, 3, 2)); // Ol Mahum Transcender
		MOBS.put(21314, new ChanceReward(145, 4, 3)); // Hot Springs Bandersnatchling
		MOBS.put(21316, new ChanceReward(235, 4, 3)); // Hot Springs Flava
		MOBS.put(21318, new ChanceReward(280, 4, 3)); // Hot Springs Antelope
		MOBS.put(21320, new ChanceReward(355, 4, 3)); // Hot Springs Yeti
		MOBS.put(21322, new ChanceReward(430, 4, 3)); // Hot Springs Bandersnatch
		MOBS.put(21376, new ChanceReward(280, 4, 3)); // Scarlet Stakato Worker
		MOBS.put(21378, new ChanceReward(375, 4, 3)); // Scarlet Stakato Noble
		MOBS.put(21380, new ChanceReward(375, 4, 3)); // Tepra Scarab
		MOBS.put(21382, new ChanceReward(125, 5, 4)); // Mercenary of Destruction
		MOBS.put(21384, new ChanceReward(400, 5, 4)); // Necromancer of Destruction
		MOBS.put(21387, new ChanceReward(640, 4, 3)); // Arimanes of Destruction
		MOBS.put(21390, new ChanceReward(750, 5, 4)); // Ashuras of Destruction
		MOBS.put(21393, new ChanceReward(935, 4, 3)); // Magma Drake
		MOBS.put(21395, new ChanceReward(855, 4, 3)); // Elder Lavasaurus
		MOBS.put(21508, new ChanceReward(10, 2, 1)); // Splinter Stakato
		MOBS.put(21510, new ChanceReward(280, 2, 1)); // Splinter Stakato Soldier
		MOBS.put(21511, new ChanceReward(995, 2, 1)); // Splinter Stakato Drone
		MOBS.put(21512, new ChanceReward(995, 2, 1)); // Splinter Stakato Drone
		MOBS.put(21514, new ChanceReward(185, 2, 1)); // Needle Stakato Worker
		MOBS.put(21516, new ChanceReward(495, 2, 1)); // Needle Stakato Drone
		MOBS.put(21517, new ChanceReward(495, 2, 1)); // Needle Stakato Drone
		MOBS.put(21518, new ChanceReward(255, 2, 1)); // Frenzy Stakato Soldier
		MOBS.put(21520, new ChanceReward(880, 1, 0)); // Eye of Splendor
		MOBS.put(21526, new ChanceReward(970, 1, 0)); // Wisdom of Splendor
		MOBS.put(21536, new ChanceReward(985, 1, 0)); // Crown of Splendor
		MOBS.put(21605, new ChanceReward(620, 1, 0)); // Zaken's Archer
		MOBS.put(21606, new ChanceReward(875, 1, 0)); // Zaken's Archer
		MOBS.put(21611, new ChanceReward(590, 1, 0)); // Unpleasant Humming
		MOBS.put(21612, new ChanceReward(835, 1, 0)); // Unpleasant Humming
		MOBS.put(21617, new ChanceReward(615, 1, 0)); // Fiend Archer
		MOBS.put(21618, new ChanceReward(875, 1, 0)); // Fiend Archer
		MOBS.put(21635, new ChanceReward(775, 1, 0)); // Veil Master
		MOBS.put(21636, new ChanceReward(95, 2, 1)); // Veil Master
		MOBS.put(21638, new ChanceReward(165, 1, 0)); // Dread Wolf
		MOBS.put(21639, new ChanceReward(185, 1, 0)); // Tasaba Lizardman
		MOBS.put(21641, new ChanceReward(195, 1, 0)); // Ogre
		MOBS.put(21644, new ChanceReward(170, 1, 0)); // Lienrik
		MOBS.put(21652, new ChanceReward(375, 4, 3)); // Scarlet Stakato Noble
		MOBS.put(21654, new ChanceReward(400, 5, 4)); // Necromancer of Destruction
		MOBS.put(21655, new ChanceReward(640, 4, 3)); // Arimanes of Destruction
		MOBS.put(21656, new ChanceReward(750, 5, 4)); // Ashuras of Destruction
		MOBS.put(21657, new ChanceReward(935, 4, 3)); // Magma Drake
		MOBS.put(22231, new ChanceReward(10, 1, 0)); // Dominant Grey Keltir
		MOBS.put(22233, new ChanceReward(20, 1, 0)); // Dominant Black Wolf
		MOBS.put(22234, new ChanceReward(30, 1, 0)); // Green Goblin
		MOBS.put(22235, new ChanceReward(35, 1, 0)); // Mountain Werewolf
		MOBS.put(22237, new ChanceReward(55, 1, 0)); // Mountain Fungus
		MOBS.put(22238, new ChanceReward(70, 1, 0)); // Mountain Werewolf Chief
		MOBS.put(22241, new ChanceReward(80, 1, 0)); // Colossus
		MOBS.put(22244, new ChanceReward(90, 1, 0)); // Crimson Spider
		MOBS.put(22247, new ChanceReward(90, 1, 0)); // Grotto Golem
		MOBS.put(22250, new ChanceReward(90, 1, 0)); // Grotto Leopard
		MOBS.put(22252, new ChanceReward(95, 1, 0)); // Grotto Grizzly
	}
	
	private static final int SWEET_FLUID = 7586;
	
	public Q00426_QuestForFishingShot()
	{
		super(426, "Quest for Fishing Shot");
		addStartNpc(NPC);
		addTalkId(NPC);
		addKillId(MOBS.keySet());
		registerQuestItems(SWEET_FLUID);
	}
	
	private static class ChanceReward
	{
		final int chance;
		final int reward;
		final int rewardMiss;
		
		ChanceReward(int chance, int reward, int rewardMiss)
		{
			this.chance = chance;
			this.reward = reward;
			this.rewardMiss = rewardMiss;
		}
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "QUEST_ACEPT":
			{
				qs.startQuest();
				return "03.htm";
			}
			case "1":
			{
				return "06.html";
			}
			case "2":
			{
				return "07.html";
			}
			case "3":
			{
				qs.exitQuest(true);
				return "08.html";
			}
		}
		
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				return "01.htm";
			}
			case State.STARTED:
			{
				if (!hasQuestItems(player, SWEET_FLUID))
				{
					return "04.html";
				}
				
				return "05.html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(killer, -1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		final ChanceReward drop = MOBS.get(npc.getId());
		final int count = (getRandom(1000) < drop.chance) ? drop.reward : drop.rewardMiss;
		if (count == 0)
		{
			return;
		}
		
		rewardItems(qs.getPlayer(), SWEET_FLUID, count);
		playSound(qs.getPlayer(), QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
