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
package ai.others.VillageMaster.KamaelChange2;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.xml.CategoryData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.util.ArrayUtil;

import quests.Q00064_CertifiedBerserker.Q00064_CertifiedBerserker;
import quests.Q00065_CertifiedSoulBreaker.Q00065_CertifiedSoulBreaker;
import quests.Q00066_CertifiedArbalester.Q00066_CertifiedArbalester;

/**
 * This class handles the artificial intelligence for the {@code Kamael} class transfer.<br>
 * It manages the logic required when a player initiates a class change.
 * @author Adry_85, Mobius
 */
public class KamaelChange2 extends Script
{
	// NPCs
	private static int[] NPCS_MALE =
	{
		32146, // Valpor
		32205, // Aetonic
		32209, // Ferdinand
		32213, // Vitus
		32217, // Barta
		32221, // Brome
		32225, // Taine
		32229, // Hagel
		32233, // Zoldart
	};
	private static int[] NPCS_FEMALE =
	{
		32145, // Maynard
		32206, // Pieche
		32210, // Eddy
		32214, // Meldina
		32218, // Miya
		32222, // Liane
		32226, // Raula
		32230, // Ceci
		32234, // Nizer
	};
	
	// Items
	private static final int SHADOW_ITEM_EXCHANGE_COUPON_C_GRADE = 8870;
	private static final int ORKURUS_RECOMMENDATION = 9760;
	private static final int KAMAEL_INQUISITOR_MARK = 9782;
	private static final int SOUL_BREAKER_CERTIFICATE = 9806;
	
	/**
	 * Initializes the {@code KamaelChange2} script.<br>
	 * Registers all male and female NPCs for this quest.<br>
	 * Sets up the required talk IDs for these NPCs.
	 */
	private KamaelChange2()
	{
		addStartNpc(NPCS_MALE);
		addStartNpc(NPCS_FEMALE);
		addTalkId(NPCS_MALE);
		addTalkId(NPCS_FEMALE);
	}
	
	/**
	 * Handles specific events triggered by the NPC script.<br>
	 * It processes HTML text requests or class change requests based on the event ID.
	 * @param event The unique identifier for the event or HTML file name.
	 * @param npc The {@code Npc} object triggering the event.
	 * @param player The {@code Player} object interacting with the NPC.
	 * @return The resulting HTML text to display to the player.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "32145-05.htm": // master_all_kamael003t
			case "32145-06.htm": // master_all_kamael006ta
			case "32145-07.htm": // master_all_kamael007ta
			case "32145-08.htm": // master_all_kamael006msa
			case "32145-09.htm": // master_all_kamael007msa
			case "32145-11.htm": // master_all_kamael003w
			case "32145-12.htm": // master_all_kamael006wa
			case "32145-13.htm": // master_all_kamael007wa
			case "32145-14.htm": // master_all_kamael006fsa
			case "32145-15.htm": // master_all_kamael007fsa
			{
				htmltext = event;
				break;
			}
			case "127":
			case "128":
			case "129":
			case "130":
			{
				htmltext = ClassChangeRequested(player, npc, Integer.parseInt(event));
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the logic for a player requesting a class change.<br>
	 * It checks the player's current category and requirements.<br>
	 * The method updates the player's class if all conditions are met.<br>
	 * It returns the appropriate HTML text based on the result.
	 * @param player The {@code Player} attempting to change classes.
	 * @param npc The {@code Npc} interacting with the player.
	 * @param classId The {@code int} ID of the target class.
	 * @return A {@code String} containing the HTML response for the client.
	 */
	private String ClassChangeRequested(Player player, Npc npc, int classId)
	{
		String htmltext = null;
		if (CategoryData.getInstance().isInCategory(CategoryType.KAMAEL_THIRD_CLASS_GROUP, classId))
		{
			final int npcId = npc.getId();
			if (player.isInCategory(CategoryType.KAMAEL_FIRST_CLASS_GROUP))
			{
				if (ArrayUtil.contains(NPCS_MALE, npcId))
				{
					htmltext = "32145-02.htm"; // master_all_kamael012b
				}
				else
				{
					htmltext = "32145-03.htm"; // master_all_kamael012c
				}
			}
			else if (player.isInCategory(CategoryType.KAMAEL_THIRD_CLASS_GROUP))
			{
				if (ArrayUtil.contains(NPCS_MALE, npcId))
				{
					htmltext = "32145-16.htm"; // master_all_kamael005b
				}
				else
				{
					htmltext = "32145-17.htm"; // master_all_kamael005c
				}
			}
			else if (player.isInCategory(CategoryType.KAMAEL_FOURTH_CLASS_GROUP))
			{
				if (ArrayUtil.contains(NPCS_MALE, npcId))
				{
					htmltext = "32145-18.htm"; // master_all_kamael100b
				}
				else
				{
					htmltext = "32145-19.htm"; // master_all_kamael100c
				}
			}
			else if (player.getPlayerClass() == PlayerClass.TROOPER)
			{
				if (ArrayUtil.contains(NPCS_MALE, npcId))
				{
					if (classId == PlayerClass.BERSERKER.getId())
					{
						final QuestState qs = player.getQuestState(Q00064_CertifiedBerserker.class.getSimpleName());
						if (player.getLevel() < 40)
						{
							if ((qs != null) && qs.isCompleted())
							{
								htmltext = "32145-20.htm"; // master_all_kamael008ta
							}
							else
							{
								htmltext = "32145-21.htm"; // master_all_kamael009ta
							}
						}
						else if ((qs == null) || !qs.isCompleted())
						{
							htmltext = "32145-22.htm"; // master_all_kamael010ta
						}
						else
						{
							takeItems(player, ORKURUS_RECOMMENDATION, -1);
							player.setPlayerClass(PlayerClass.BERSERKER.getId());
							player.setBaseClass(PlayerClass.BERSERKER.getId());
							
							// SystemMessage and cast skill is done by setClassId
							player.broadcastUserInfo();
							giveItems(player, SHADOW_ITEM_EXCHANGE_COUPON_C_GRADE, 15);
							htmltext = "32145-23.htm"; // master_all_kamael011ta
						}
					}
					else if (classId == PlayerClass.MALE_SOULBREAKER.getId())
					{
						final QuestState qs = player.getQuestState(Q00065_CertifiedSoulBreaker.class.getSimpleName());
						if (player.getLevel() < 40)
						{
							if ((qs != null) && qs.isCompleted())
							{
								htmltext = "32145-24.htm"; // master_all_kamael008msa
							}
							else
							{
								htmltext = "32145-25.htm"; // master_all_kamael009msa
							}
						}
						else if ((qs == null) || !qs.isCompleted())
						{
							htmltext = "32145-26.htm"; // master_all_kamael010msa
						}
						else
						{
							takeItems(player, SOUL_BREAKER_CERTIFICATE, -1);
							player.setPlayerClass(PlayerClass.MALE_SOULBREAKER.getId());
							player.setBaseClass(PlayerClass.MALE_SOULBREAKER.getId());
							
							// SystemMessage and cast skill is done by setClassId
							player.broadcastUserInfo();
							giveItems(player, SHADOW_ITEM_EXCHANGE_COUPON_C_GRADE, 15);
							htmltext = "32145-27.htm"; // master_all_kamael011msa
						}
					}
				}
				else
				{
					htmltext = "32145-10.htm"; // master_all_kamael002c
				}
			}
			else if (player.getPlayerClass() == PlayerClass.WARDER)
			{
				if (ArrayUtil.contains(NPCS_MALE, npcId))
				{
					htmltext = "32145-04.htm"; // master_all_kamael002b
				}
				else
				{
					if (classId == PlayerClass.FEMALE_SOULBREAKER.getId())
					{
						final QuestState qs = player.getQuestState(Q00065_CertifiedSoulBreaker.class.getSimpleName());
						if (player.getLevel() < 40)
						{
							if ((qs != null) && qs.isCompleted())
							{
								htmltext = "32145-28.htm"; // master_all_kamael008fsa
							}
							else
							{
								htmltext = "32145-29.htm"; // master_all_kamael009fsa
							}
						}
						else if ((qs == null) || !qs.isCompleted())
						{
							htmltext = "32145-30.htm"; // master_all_kamael010fsa
						}
						else
						{
							takeItems(player, SOUL_BREAKER_CERTIFICATE, -1);
							player.setPlayerClass(PlayerClass.FEMALE_SOULBREAKER.getId());
							player.setBaseClass(PlayerClass.FEMALE_SOULBREAKER.getId());
							
							// SystemMessage and cast skill is done by setClassId
							player.broadcastUserInfo();
							giveItems(player, SHADOW_ITEM_EXCHANGE_COUPON_C_GRADE, 15);
							htmltext = "32145-31.htm"; // master_all_kamael011fsa
						}
					}
					else if (classId == PlayerClass.ARBALESTER.getId())
					{
						final QuestState qs = player.getQuestState(Q00066_CertifiedArbalester.class.getSimpleName());
						if (player.getLevel() < 40)
						{
							if ((qs != null) && qs.isCompleted())
							{
								htmltext = "32145-32.htm"; // master_all_kamael008wa
							}
							else
							{
								htmltext = "32145-33.htm"; // master_all_kamael009wa
							}
						}
						else if ((qs == null) || !qs.isCompleted())
						{
							htmltext = "32145-34.htm"; // master_all_kamael010wa
						}
						else
						{
							takeItems(player, KAMAEL_INQUISITOR_MARK, -1);
							player.setPlayerClass(PlayerClass.ARBALESTER.getId());
							player.setBaseClass(PlayerClass.ARBALESTER.getId());
							
							// SystemMessage and cast skill is done by setClassId
							player.broadcastUserInfo();
							giveItems(player, SHADOW_ITEM_EXCHANGE_COUPON_C_GRADE, 15);
							htmltext = "32145-35.htm"; // master_all_kamael011wa
						}
					}
				}
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the interaction when a player talks to an NPC.<br>
	 * This method determines which HTML dialogue file to display based on the player's race, class, and category.<br>
	 * It also checks the specific ID of the {@code Npc} to provide gender-specific responses.
	 * @param npc The {@code Npc} that the player is talking to.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = null;
		if (player.getRace() != Race.KAMAEL)
		{
			htmltext = "32145-01.htm"; // master_all_kamael002a
		}
		else if (player.isInCategory(CategoryType.KAMAEL_FIRST_CLASS_GROUP))
		{
			final PlayerClass playerClass = player.getPlayerClass();
			if (playerClass == PlayerClass.MALE_SOLDIER)
			{
				htmltext = "32145-02.htm"; // master_all_kamael012b
			}
			else if (playerClass == PlayerClass.FEMALE_SOLDIER)
			{
				htmltext = "32145-03.htm"; // master_all_kamael012c
			}
		}
		else if (player.isInCategory(CategoryType.KAMAEL_SECOND_CLASS_GROUP))
		{
			if (ArrayUtil.contains(NPCS_MALE, npc.getId()))
			{
				if (player.isInCategory(CategoryType.KAMAEL_FEMALE_MAIN_OCCUPATION))
				{
					htmltext = "32145-04.htm"; // master_all_kamael002b
					return htmltext;
				}
				
				final PlayerClass playerClass = player.getPlayerClass();
				if (playerClass == PlayerClass.TROOPER)
				{
					htmltext = "32145-05.htm"; // master_all_kamael003t
				}
				else if (playerClass == PlayerClass.WARDER)
				{
					htmltext = "32145-02.htm"; // master_all_kamael012b
				}
			}
			else
			{
				if (player.isInCategory(CategoryType.KAMAEL_MALE_MAIN_OCCUPATION))
				{
					htmltext = "32145-10.htm"; // master_all_kamael002c
					return htmltext;
				}
				
				final PlayerClass playerClass = player.getPlayerClass();
				if (playerClass == PlayerClass.TROOPER)
				{
					htmltext = "32145-03.htm"; // master_all_kamael012c
				}
				else if (playerClass == PlayerClass.WARDER)
				{
					htmltext = "32145-11.htm"; // master_all_kamael003w
				}
			}
		}
		else if (player.isInCategory(CategoryType.KAMAEL_THIRD_CLASS_GROUP))
		{
			if (ArrayUtil.contains(NPCS_MALE, npc.getId()))
			{
				if (player.isInCategory(CategoryType.KAMAEL_MALE_MAIN_OCCUPATION))
				{
					htmltext = "32145-16.htm"; // master_all_kamael005b
				}
				else
				{
					htmltext = "32145-04.htm"; // master_all_kamael002b
				}
			}
			else
			{
				if (player.isInCategory(CategoryType.KAMAEL_FEMALE_MAIN_OCCUPATION))
				{
					htmltext = "32145-17.htm"; // master_all_kamael005c
				}
				else
				{
					htmltext = "32145-10.htm"; // master_all_kamael002c
				}
			}
		}
		else if (player.isInCategory(CategoryType.KAMAEL_FOURTH_CLASS_GROUP))
		{
			if (ArrayUtil.contains(NPCS_MALE, npc.getId()))
			{
				if (player.isInCategory(CategoryType.KAMAEL_MALE_MAIN_OCCUPATION))
				{
					htmltext = "32145-18.htm"; // master_all_kamael100b
				}
				else
				{
					htmltext = "32145-04.htm"; // master_all_kamael002b
				}
			}
			else
			{
				if (player.isInCategory(CategoryType.KAMAEL_FEMALE_MAIN_OCCUPATION))
				{
					htmltext = "32145-19.htm"; // master_all_kamael100c
				}
				else
				{
					htmltext = "32145-10.htm"; // master_all_kamael002c
				}
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This is the main entry point for the {@code KamaelChange2} script.<br>
	 * It initializes a new instance of the class to start the program.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new KamaelChange2();
	}
}
