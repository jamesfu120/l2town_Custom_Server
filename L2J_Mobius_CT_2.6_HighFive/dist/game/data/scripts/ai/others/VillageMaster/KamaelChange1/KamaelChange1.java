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
package ai.others.VillageMaster.KamaelChange1;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.xml.CategoryData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;

import quests.Q00062_PathOfTheTrooper.Q00062_PathOfTheTrooper;
import quests.Q00063_PathOfTheWarder.Q00063_PathOfTheWarder;

/**
 * This class handles the AI logic for the {@code Kamael} class transfer.<br>
 * It manages the script execution required to transition a player's character class.
 * @author Adry_85, Mobius
 */
public class KamaelChange1 extends Script
{
	// NPCs
	private static int[] NPCS =
	{
		32191, // Hanarin
		32193, // Yeniche
		32196, // Gershwin
		32199, // Holst
		32202, // Khadava
	};
	
	// Items
	private static final int SHADOW_ITEM_EXCHANGE_COUPON_D_GRADE = 8869;
	private static final int GWAINS_RECOMMENDATION = 9753;
	private static final int STEELRAZOR_EVALUATION = 9772;
	
	/**
	 * Initializes the {@code KamaelChange1} script.<br>
	 * Registers the required NPCs and talk IDs for this quest.
	 */
	private KamaelChange1()
	{
		addStartNpc(NPCS);
		addTalkId(NPCS);
	}
	
	/**
	 * Handles specific events for the Kamael class change script.<br>
	 * It processes HTML text requests and class change logic based on the event name.
	 * @param event The unique identifier or filename of the triggered event.
	 * @param npc The {@code Npc} entity that triggered the event.
	 * @param player The {@code Player} entity interacting with the NPC.
	 * @return A {@code String} containing the HTML text to display or a null value.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "32191-02.htm": // master_all_kamael003m
			case "32191-03.htm": // master_all_kamael006ma
			case "32191-04.htm": // master_all_kamael007ma
			case "32191-05.htm": // master_all_kamael007mait
			case "32191-06.htm": // master_all_kamael003f
			case "32191-07.htm": // master_all_kamael006fa
			case "32191-08.htm": // master_all_kamael007fa
			case "32191-09.htm": // master_all_kamael007fa
			{
				htmltext = event;
				break;
			}
			case "125":
			case "126":
			{
				htmltext = ClassChangeRequested(player, Integer.parseInt(event));
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the logic for a player requesting a class change.<br>
	 * It checks the player's current category and requirements.<br>
	 * It updates the player's class if all conditions are met.
	 * @param player The {@code Player} object of the user making the request.
	 * @param classId The {@code int} ID of the target class being requested.
	 * @return A {@code String} containing the HTML text for the response message.
	 */
	private String ClassChangeRequested(Player player, int classId)
	{
		String htmltext = null;
		if (CategoryData.getInstance().isInCategory(CategoryType.KAMAEL_SECOND_CLASS_GROUP, classId))
		{
			if (player.isInCategory(CategoryType.KAMAEL_SECOND_CLASS_GROUP))
			{
				htmltext = "32191-10.htm"; // master_all_kamael004a
			}
			else if (player.isInCategory(CategoryType.KAMAEL_THIRD_CLASS_GROUP))
			{
				htmltext = "32191-11.htm"; // master_all_kamael005a
			}
			else if (player.isInCategory(CategoryType.KAMAEL_FOURTH_CLASS_GROUP))
			{
				htmltext = "32191-12.htm"; // master_all_kamael100a
			}
			else if ((classId == PlayerClass.TROOPER.getId()) && (player.getPlayerClass() == PlayerClass.MALE_SOLDIER))
			{
				final QuestState qs = player.getQuestState(Q00062_PathOfTheTrooper.class.getSimpleName());
				if (player.getLevel() < 20)
				{
					if ((qs != null) && qs.isCompleted())
					{
						htmltext = "32191-13.htm"; // master_all_kamael009ma
					}
					else
					{
						htmltext = "32191-14.htm"; // master_all_kamael008ma
					}
				}
				else if ((qs == null) || !qs.isCompleted())
				{
					htmltext = "32191-15.htm"; // master_all_kamael010ma
				}
				else
				{
					takeItems(player, GWAINS_RECOMMENDATION, -1);
					player.setPlayerClass(PlayerClass.TROOPER.getId());
					player.setBaseClass(PlayerClass.TROOPER.getId());
					
					// SystemMessage and cast skill is done by setClassId
					player.broadcastUserInfo();
					giveItems(player, SHADOW_ITEM_EXCHANGE_COUPON_D_GRADE, 15);
					htmltext = "32191-16.htm"; // master_all_kamael011ma
				}
			}
			else if ((classId == PlayerClass.WARDER.getId()) && (player.getPlayerClass() == PlayerClass.FEMALE_SOLDIER))
			{
				final QuestState qs = player.getQuestState(Q00063_PathOfTheWarder.class.getSimpleName());
				if (player.getLevel() < 20)
				{
					if ((qs != null) && qs.isCompleted())
					{
						htmltext = "32191-17.htm"; // master_all_kamael008fa
					}
					else
					{
						htmltext = "32191-18.htm"; // master_all_kamael009fa
					}
				}
				else if ((qs == null) || !qs.isCompleted())
				{
					htmltext = "32191-19.htm"; // master_all_kamael010fa
				}
				else
				{
					takeItems(player, STEELRAZOR_EVALUATION, -1);
					player.setPlayerClass(PlayerClass.WARDER.getId());
					player.setBaseClass(PlayerClass.WARDER.getId());
					
					// SystemMessage and cast skill is done by setClassId
					player.broadcastUserInfo();
					giveItems(player, SHADOW_ITEM_EXCHANGE_COUPON_D_GRADE, 15);
					htmltext = "32191-20.htm"; // master_all_kamael011fa
				}
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Determines which dialogue file to display based on the player's status.<br>
	 * It checks the {@code Race}, {@code PlayerClass}, and category of the {@code Player}.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = null;
		if (player.getRace() != Race.KAMAEL)
		{
			htmltext = "32191-01.htm"; // master_all_kamael002a
		}
		else if (player.isInCategory(CategoryType.KAMAEL_FIRST_CLASS_GROUP))
		{
			final PlayerClass playerClass = player.getPlayerClass();
			if (playerClass == PlayerClass.MALE_SOLDIER)
			{
				htmltext = "32191-02.htm"; // master_all_kamael003m
			}
			else if (playerClass == PlayerClass.FEMALE_SOLDIER)
			{
				htmltext = "32191-06.htm"; // master_all_kamael003f
			}
		}
		else if (player.isInCategory(CategoryType.KAMAEL_SECOND_CLASS_GROUP))
		{
			htmltext = "32191-10.htm"; // master_all_kamael004a
		}
		else if (player.isInCategory(CategoryType.KAMAEL_THIRD_CLASS_GROUP))
		{
			htmltext = "32191-11.htm"; // master_all_kamael005a
		}
		else
		{
			htmltext = "32191-12.htm"; // master_all_kamael100a
		}
		
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code KamaelChange1} class.<br>
	 * It initializes a new instance of the script to start the program.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new KamaelChange1();
	}
}
