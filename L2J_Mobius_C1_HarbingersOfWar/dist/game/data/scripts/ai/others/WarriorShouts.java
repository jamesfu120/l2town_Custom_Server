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
package ai.others;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Monsters with ShoutMsg parameters shout like the retail warrior AI: on spawn, now and then while idle or fighting, and when they die.
 * @author Mobius
 */
public class WarriorShouts extends Script
{
	private static final int[] NPCS =
	{
		306, // Gargoyle Lord Sirocco
		315, // Giant Wasteland Basilisk
		332, // Patriarch Kuroboros
		344, // Malex Herald Of Dagoniel
		366, // Madness Beast
		384, // Discarded Guardian
		397, // Brae Orc Chief
		409, // Soul Scavenger
		414, // Sukar Wererat Chief
		452, // Kaysha Herald Of Ikaros
		459, // Zombie Lord Farakelsus
		467, // Tracker Sharuk
		485, // Priest Of Kuroboros
		493, // Tiger Hornet
		687, // Revenant of Sir Calibus
		689, // Demon Tempest
		691, // Red Eye Leader Trakia
		693, // Nurka's Messenger
		695, // Stakato Queen Zyrnna
		697, // Titan's Creation, Premo Prime
		699, // Archon Susceptor
		701, // Eye of Beleth
		703, // Adherent of Antharas, Skyla
		705, // Corsair Captain Kylon
		707, // Cave Servant Lord Ishka
		709, // Scavenger Leader, Rinoket
		711, // Necrosentinel Guard
		713, // Envoy of Antharas, Nakondas
		715, // Dread Avenger Kraven
		717, // Handmaiden of Orfen
		719, // Fairy Queen Timiniel
		721, // Betrayer of Urutu Freki
		740, // Rampage Golem Leader, Talos
		20376, // Varikan Brigand Leader
		20398, // Vrykolakas
		20520, // Pirate Captain Uthanka
		20522, // White Fang
		20738, // Kobold Looter Bepook
	};
	private static final String TIMER = "SHOUT";
	private static final Map<Integer, String> TEXTS = new HashMap<>();
	static
	{
		TEXTS.put(1000032, "I will definitely reclaim my honor which has been tarnished!");
		TEXTS.put(1000033, "Receive the hatred of a lonely knight that is nothing but trampled honor!");
		TEXTS.put(1000034, "Death to the hypocrite!");
		TEXTS.put(1000035, "I'll never sleep until I've shed my dishonor!");
		TEXTS.put(1000036, "I'm here for the ones that are cursing the world!");
		TEXTS.put(1000037, "I'll turn you into a malignant spirit!");
		TEXTS.put(1000038, "I'll curse you with the power of revenge and hate!");
		TEXTS.put(1000039, "For the glory of Gracia!");
		TEXTS.put(1000040, "Do you dare pit your power against me?");
		TEXTS.put(1000041, "I... I am defeated!!!");
		TEXTS.put(1000042, "I am conveying the will of Nurka! Everybody get out of my way!");
		TEXTS.put(1000043, "The people who are blocking my way won't all get out of here safely!");
		TEXTS.put(1000044, "Do you dare to block my way?!");
		TEXTS.put(1000045, "My comrades will get revenge!");
		TEXTS.put(1000046, "Those that drench our sacred land in blood will not be forgiven!...");
		TEXTS.put(1000047, "Step forward, you worthless ones that challenge my authority!");
		TEXTS.put(1000048, "My creator... The unchanging faithfulness to my master... ");
		TEXTS.put(1000049, "Master of the tower... My master... master... Where is he?");
		TEXTS.put(1000050, "I am the one carrying out the will of Core.");
		TEXTS.put(1000051, "Destroy the invader.");
		TEXTS.put(1000052, "Strange condition - Doesn't work");
		TEXTS.put(1000053, "According to the command of Beleth... I'm going to observe you guys!");
		TEXTS.put(1000054, "Looking at a stupid group like yours that doesn't know anything but betrayal, scheming and killing makes me really frustrated.");
		TEXTS.put(1000055, "A challenge against me is the same as a challenge against Beleth...");
		TEXTS.put(1000056, "Beleth is always watching over you guys!");
		TEXTS.put(1000057, "That was really close! Antharas opened its eyes!");
		TEXTS.put(1000058, "You who disobey the will of Antharas! Die!");
		TEXTS.put(1000059, "Antharas has taken my life!");
		TEXTS.put(1000060, "I crossed back over the marshlands of death to reclaim the treasure!");
		TEXTS.put(1000061, "Bring over and surrender your precious gold treasure to me!");
		TEXTS.put(1000062, "I'll kill you in an instant!");
		TEXTS.put(1000063, "No! The treasure is still..!");
		TEXTS.put(1000064, "Invaders of Dragon Valley will never live to return!");
		TEXTS.put(1000065, "I am the guardian that honors the command of Antharas to watch over this place!");
		TEXTS.put(1000066, "You've set foot in Dragon Valley without permission! The penalty is death!");
		TEXTS.put(1000067, "Antharas has taken my life!");
		TEXTS.put(1000068, "The joy of slaughter! The enjoyment of depredation! Children, let's do some more of that today!");
		TEXTS.put(1000069, "There really are still lots of folks in the world without fear! I'll teach you a lesson!");
		TEXTS.put(1000070, "If you hand over everything you've got, I'll at least spare your life!");
		TEXTS.put(1000071, "Kneel down before one such as this!");
		TEXTS.put(1000072, "Honor the master's wishes and punish all the invaders!");
		TEXTS.put(1000073, "Follow the master's wishes and punish the invaders!");
		TEXTS.put(1000074, "Death is nothing more than a momentary rest...");
		TEXTS.put(1000075, "Listen! This is the end of the human era! Antharas has awoken!");
		TEXTS.put(1000076, "Present the lives of four people to Antharas!");
		TEXTS.put(1000077, "I...I...You say I belong to an uncivilized group?");
		TEXTS.put(1000078, "I carry the power of darkness and have returned from the abyss.");
		TEXTS.put(1000079, "It's detestable.");
		TEXTS.put(1000080, "I finally find rest...");
		TEXTS.put(1000081, "Glory to Orfen!");
		TEXTS.put(1000082, "In the name of Orfen, I can never forgive you who are invading this place!");
		TEXTS.put(1000083, "I'll make you pay the price for fearlessly entering Orfen's land!");
		TEXTS.put(1000084, "Even if you disappear into nothing like this... You will still face the life-long suffering of the curse that I have given you.");
		TEXTS.put(1000085, "I'll stand against anyone that makes light of the sacred place of the Elves!");
		TEXTS.put(1000086, "I will kill with my own hands anyone that defiles our home!");
		TEXTS.put(1000087, "My brothers and sisters will never rest until we drive you and your gang from this valley!");
		TEXTS.put(1000088, "Until the day of destruction of Hestui!");
		TEXTS.put(1000089, "If any intrepid Orcs remain, attack them!");
		TEXTS.put(1000090, "I'll break your windpipe!");
		TEXTS.put(1000091, "Is revenge a failure?!");
		TEXTS.put(1000092, "The sparkling mithril of the midget Dwarfs and their pretty treasures! I'll get them all!");
		TEXTS.put(1000093, "Where are all the fearful midgets and sparkling things?");
		TEXTS.put(1000094, "Hand over your pretty treasures!");
		TEXTS.put(1000095, "Hey! You should have run away!");
		TEXTS.put(1000096, "Destruction - Extinction - Slaughter - Collapse! Destruction - Extinction - Slaughter - Collapse!");
		TEXTS.put(1000097, "Destruction! Destruction! Destruction! Destruction!");
		TEXTS.put(1000098, "Destruction! Destruction! Destruction. . .");
		TEXTS.put(1000099, "Ta-da! Utanka has returned!");
		TEXTS.put(1000100, "Wah, ha, ha, ha! Utanka has taken over this island today!");
		TEXTS.put(1000101, "Whew! He's quite a guy!");
		TEXTS.put(1000102, "How exasperating and unfair to have things happen in such a meaningless way like this...");
		TEXTS.put(1000103, "This world should be filled with fear and sadness...");
		TEXTS.put(1000104, "I won't forgive the world that cursed me!");
		TEXTS.put(1000105, "I'll make everyone feel the same suffering as me!");
		TEXTS.put(1000106, "I'll give you a curse that you'll never be able to remove forever!");
		TEXTS.put(1000107, "I'll get revenge on you who slaughtered my compatriots!");
		TEXTS.put(1000108, "Those who are afraid should get away and those who are brave should fight!");
		TEXTS.put(1000109, "I've got power from Beleth so do you think I'll be easily defeated?!");
		TEXTS.put(1000110, "I'll disappear like this... but another one of me will appear to punish you!");
		TEXTS.put(1000111, "Hey guys! Let's take a look around the place!");
		TEXTS.put(1000112, "Recently, I've seen some ugly things flying around in my area...");
		TEXTS.put(1000113, "Do you know who I am?! I am Sirocco! Attack, guys!");
		TEXTS.put(1000114, "What's just happened?! The invincible Sirocco was defeated by someone like you?!");
		TEXTS.put(1000115, "Oh, I'm really hungry...");
		TEXTS.put(1000116, "I smell food. Ooh...");
		TEXTS.put(1000117, "Ooh...");
		TEXTS.put(1000118, "What does honey of this place taste like?!");
		TEXTS.put(1000119, "Give me some sweet, delicious golden honey!");
		TEXTS.put(1000120, "If you give me some honey, I'll at least spare your life...");
		TEXTS.put(1000121, "If I could have just found some honey... I wouldn't have lost to someone like you.");
		TEXTS.put(1000122, "Where is the traitor Kuroboros!?");
		TEXTS.put(1000123, "Look in every nook and cranny around here!");
		TEXTS.put(1000124, "Are you Lackey of Kuroboros?! I'll knock you out in one shot!");
		TEXTS.put(1000125, "He just closed his eyes without disposing of the traitor... How unfair!");
		TEXTS.put(1000126, "Hell for unbelievers in Kuroboros!");
		TEXTS.put(1000127, "The person that doesn't trust this Kuroboros... His life will be hell!");
		TEXTS.put(1000128, "The lackey of the devil that serves a false god! I'll send that guy straight to nirvana!");
		TEXTS.put(1000129, "Uh... I'm not dying; I'm just disappearing for a moment... I'll resurrect again!");
		TEXTS.put(1000130, "Hail to Kuroboros, the founder of our religion!");
		TEXTS.put(1000131, "Salvation comes only to those that believe in Kuroboros!!");
		TEXTS.put(1000132, "Are you the ones that Sharuk has incited?! You also should trust in Kuroboros and be saved!");
		TEXTS.put(1000133, "Kuroboros will punish you.");
		TEXTS.put(1000134, "You who have beautiful spirits that shine brightly! I have returned!");
		TEXTS.put(1000135, "You who live in difficulty and are tired! Entrust your souls to me!");
		TEXTS.put(1000136, "The color of your soul is very desirable.");
		TEXTS.put(1000137, "Those of you who live! Do you know how beautiful your souls are?!");
		TEXTS.put(1000138, "It... will... kill... everyone...");
		TEXTS.put(1000139, "I'm... so... lonely...");
		TEXTS.put(1000140, "My... enemy...!");
		TEXTS.put(1000141, "... Now... I'M NOT LONELY!");
		TEXTS.put(1000142, "I will never forgive the Pixy Murika... that is trying to... kill us!");
		TEXTS.put(1000143, "Attack all the dull and stupid followers of Murika!");
		TEXTS.put(1000144, "I didn't have any idea about such ambitions!");
		TEXTS.put(1000145, "This is not the end... It's just the beginning.");
		TEXTS.put(1000146, "Hey... Shall we have some fun for the first time in a long while?...");
		TEXTS.put(1000147, "There've been some things going around like crazy here recently...");
		TEXTS.put(1000148, "Hey you! Do you know who I am?! I am Malex! Attack!");
		TEXTS.put(1000149, "What's just happened?! The invincible Malex just lost to the likes of you?!");
		TEXTS.put(1000150, "It's something repeated in a vain life...");
		TEXTS.put(1000151, "Shake in fear, all you who value your lives!");
		TEXTS.put(1000152, "I'll make you feel suffering like a flame that is never extinguished!");
		TEXTS.put(1000153, "Back to the dirt...");
		TEXTS.put(1000154, "Hail Varika!!");
		TEXTS.put(1000155, "Nobody can stop us!");
		TEXTS.put(1000156, "You move slowly!");
		TEXTS.put(1000157, "Varika! Go first!");
		TEXTS.put(1000158, "Where am I? Who am I?");
		TEXTS.put(1000159, "Uh... My head hurts like it's going to burst! Who am I?");
		TEXTS.put(1000160, "You jerk. You're a devil! You're a devil to have made me like this!");
		TEXTS.put(1000161, "Uh... Oh, I'm starting to return to my senses... Thanks. Now I can rest comfortably.");
		TEXTS.put(1000162, "Ukru Master!");
		TEXTS.put(1000163, "Are you Matu?");
		TEXTS.put(1000164, "Marak! Tubarin! Sabaracha!");
		TEXTS.put(1000165, "Paagrio Tama!");
		TEXTS.put(1000166, "Accept the will of Icarus!");
		TEXTS.put(1000167, "The people who are blocking my way will not be forgiven...");
		TEXTS.put(1000168, "Superficial things...");
	}
	
	private WarriorShouts()
	{
		addSpawnId(NPCS);
		addKillId(NPCS);
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (!event.equals(TIMER) || (npc == null))
		{
			return;
		}
		
		if (npc.isDead() || !npc.isSpawned())
		{
			cancelScriptTimer(TIMER, npc);
			return;
		}
		
		if (npc.isInCombat())
		{
			if (Rnd.get(100) < 10)
			{
				shout(npc, "ShoutMsg3");
			}
		}
		else if (Rnd.get(1000) < 17)
		{
			shout(npc, "ShoutMsg2");
		}
	}
	
	@Override
	public void onSpawn(Npc npc)
	{
		shout(npc, "ShoutMsg1");
		final StatSet parameters = npc.getParameters();
		if ((parameters.getInt("ShoutMsg2", 0) > 0) || (parameters.getInt("ShoutMsg3", 0) > 0))
		{
			startScriptTimer(TIMER, 10000, npc, true);
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		cancelScriptTimer(TIMER, npc);
		if (Rnd.get(100) < 30)
		{
			shout(npc, "ShoutMsg4");
		}
	}
	
	/**
	 * Shouts the text of a ShoutMsg parameter to the players who see the {@code Npc}.
	 * @param npc The shouting {@code Npc}.
	 * @param parameter The ShoutMsg parameter name.
	 */
	private void shout(Npc npc, String parameter)
	{
		final String text = TEXTS.get(npc.getParameters().getInt(parameter, 0));
		if (text == null)
		{
			return;
		}
		
		World.broadcastToVisiblePlayers(npc, new NpcSay(npc, ChatType.NPC_SHOUT, text));
	}
	
	public static void main(String[] args)
	{
		new WarriorShouts();
	}
}
