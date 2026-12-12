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
package ai.areas.Rune.AltarOfSacrifice;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

/**
 * Handles the artificial intelligence for the {@code AltarOfSacrifice} area.<br>
 * This class manages the behaviors and interactions of NPCs within this specific zone.
 * @author Gigi
 */
public class AltarOfSacrifice extends Script
{
	// NPCs
	private static final int IMMERIAL = 19478;
	private static final int JENNAS_GUARD = 33887;
	private static final int GIGGLE = 33812;
	
	private static Npc _immerial;
	private static Npc _jenas_guard;
	private static Npc _giggle;
	
	/**
	 * Initializes the {@code AltarOfSacrifice} script.<br>
	 * Registers the required NPC spawn IDs.<br>
	 * Configures which NPCs can see creatures.
	 */
	private AltarOfSacrifice()
	{
		addSpawnId(IMMERIAL, JENNAS_GUARD, GIGGLE);
		addCreatureSeeId(JENNAS_GUARD);
	}
	
	/**
	 * Handles specific events for the Altar of Sacrifice script.<br>
	 * This method processes the {@code msg_text} event to trigger a sequence of NPC dialogues.<br>
	 * It also manages quest timers and updates internal script values.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "msg_text":
			{
				startScriptTimer("SEND_MESSAGE_10000", 10000, _giggle);
				startScriptTimer("SEND_MESSAGE_25000", 25000, _immerial);
				startScriptTimer("SEND_MESSAGE_35000", 35000, _jenas_guard);
				startScriptTimer("SEND_MESSAGE_37000", 37000, _giggle);
				startScriptTimer("SEND_MESSAGE_42000", 42000, _giggle);
				startScriptTimer("SEND_MESSAGE_52000", 52000, _immerial);
				startScriptTimer("SEND_MESSAGE_57000", 57000, _immerial);
				startScriptTimer("SEND_MESSAGE_87000", 87000, _giggle);
				startScriptTimer("SEND_MESSAGE_97000", 97000, _jenas_guard);
				startScriptTimer("SEND_MESSAGE_99000", 99000, _immerial);
				startScriptTimer("SEND_MESSAGE_109000", 109000, _giggle);
				startScriptTimer("SEND_MESSAGE_119000", 119000, _immerial);
				startScriptTimer("SEND_MESSAGE_126000", 126000, _immerial);
				startScriptTimer("msg_text", 135000, npc);
				_jenas_guard.setScriptValue(0);
				break;
			}
			case "SEND_MESSAGE_10000":
			{
				sendMessage(npc, NpcStringId.IT_SURE_SEEMS_STURDY_BUT_WOULD_THIS_REALLY_BE_ABLE_TO_STOP_THE_SACRIFICES_HM); // It sure seems sturdy, but would this really be able to stop the sacrifices? Hm..
				break;
			}
			case "SEND_MESSAGE_25000":
			{
				sendMessage(npc, NpcStringId.WE_DID_MAKE_THIS_GENERATOR_AT_LADY_JENNA_S_SUGGESTION_BUT_I_M_STILL_NERVOUS); // We did make this Generator at Lady Jenna's suggestion, but...I'm still nervous.
				break;
			}
			case "SEND_MESSAGE_35000":
			case "SEND_MESSAGE_97000":
			{
				sendMessage(npc, NpcStringId.YOU_NEED_TO_USE_A_SKILL_JUST_RIGHT_ON_THE_GENERATOR_TO_OBTAIN_A_SCALE_TALK_TO_JENNA_ABOUT_IT); // You need to use a skill just right on the Generator to obtain a scale. Talk to Jenna about it.
				break;
			}
			case "SEND_MESSAGE_37000":
			{
				sendMessage(npc, NpcStringId.RUMORS_HAVE_IT_THAT_LINDVIOR_IS_HEADED_THIS_WAY); // Rumors have it that Lindvior is headed this way.
				break;
			}
			case "SEND_MESSAGE_42000":
			{
				sendMessage(npc, NpcStringId.DO_YOU_THINK_HE_CAN_BE_STOPPED); // Do you think he can be stopped?
				break;
			}
			case "SEND_MESSAGE_52000":
			{
				sendMessage(npc, NpcStringId.FOR_NOW_WE_HAVE_NO_CHOICE_BUT_TO_RELY_ON_THESE_CANNONS_PLACED_AROUND_THE_GENERATORS); // For now, we have no choice but to rely on these cannons placed around the Generators.
				break;
			}
			case "SEND_MESSAGE_57000":
			{
				sendMessage(npc, NpcStringId.MAY_THE_GODS_WATCH_OVER_US); // May the gods watch over us
				break;
			}
			case "SEND_MESSAGE_87000":
			{
				sendMessage(npc, NpcStringId.I_VE_NEVER_SEEN_SO_MANY_SCHOLARS_AND_WIZARDS_IN_MY_LIFE); // I've never seen so many scholars and wizards in my life.
				break;
			}
			case "SEND_MESSAGE_99000":
			{
				sendMessage(npc, NpcStringId.IT_S_NOT_EVERYDAY_YOU_GET_TO_SEE_SUCH_A_SIGHT_HUH); // It's not everyday you get to see such a sight, huh?
				break;
			}
			case "SEND_MESSAGE_109000":
			{
				sendMessage(npc, NpcStringId.IT_JUST_GOES_TO_SHOW_HOW_IMPORTANT_AND_DIFFICULT_IT_IS_TO_ACTIVATE_THE_SEAL_DEVICE); // It just goes to show how important and difficult it is to activate the Seal Device!
				break;
			}
			case "SEND_MESSAGE_119000":
			{
				sendMessage(npc, NpcStringId.THIS_HAS_BEEN_TOO_TAXING_ON_US_ALL); // This has been too taxing on us all.
				break;
			}
			case "SEND_MESSAGE_126000":
			{
				sendMessage(npc, NpcStringId.WE_NEED_A_NEW_SOUL_THAT_CAN_MAINTAIN_THE_SEAL); // We need a new soul that can maintain the seal.
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} sees a {@code Creature}.<br>
	 * It checks if the creature is a {@code Player}.<br>
	 * It triggers a quest timer and updates a script value for the guard.
	 * @param npc The {@code Npc} that performed the action.
	 * @param creature The {@code Creature} that was seen.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if ((creature != null) && creature.isPlayer() && _jenas_guard.isScriptValue(0))
		{
			startScriptTimer("msg_text", 3000, npc);
			_jenas_guard.setScriptValue(1);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It assigns the spawned entity to a static variable based on its ID.<br>
	 * This allows the script to track specific NPCs like {@code IMMERIAL}, {@code GIGGLE}, or {@code JENNAS_GUARD}.
	 * @param npc The {@code Npc} instance that was just created.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		switch (npc.getId())
		{
			case IMMERIAL:
			{
				_immerial = npc;
				break;
			}
			case GIGGLE:
			{
				_giggle = npc;
				break;
			}
			case JENNAS_GUARD:
			{
				_jenas_guard = npc;
				break;
			}
		}
	}
	
	/**
	 * Sends a text message from an {@code Npc}.
	 * @param npc The {@code Npc} that sends the message.
	 * @param npcString The unique identifier for the text to be displayed.
	 */
	private void sendMessage(Npc npc, NpcStringId npcString)
	{
		if (npc != null)
		{
			npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), npcString));
		}
	}
	
	/**
	 * This is the entry point for the {@code AltarOfSacrifice} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new AltarOfSacrifice();
	}
}
