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
package instances.UndergroundMilitaryCompound;

import java.util.List;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowHtml;

import quests.Q10323_TrainLikeItsReal.Q10323_TrainLikeItsReal;

/**
 * Defines the logic and behavior for the {@code UndergroundMilitaryCompound} instance zone.<br>
 * This class handles the script execution for players entering this specific area.
 * @author Trevor The Third
 */
public class UndergroundMilitaryCompound extends InstanceScript
{
	// NPCs
	private static final int GUARD = 33021;
	private static final int AYMEN = 33193;
	
	// Monsters
	private static final int CRAWLER = 23113;
	
	// Misc
	private static final int TEMPLATE_ID = 176;
	
	// Rewards
	private static final int NG_SPIRITSHOTS_REWARD = 2509;
	private static final int NG_SOULSHOTS_REWARD = 1835;
	
	/**
	 * Initializes the {@code UndergroundMilitaryCompound} instance.<br>
	 * Sets up the required NPCs and monsters for this zone.
	 */
	public UndergroundMilitaryCompound()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(GUARD, AYMEN);
		addTalkId(GUARD, AYMEN);
		addKillId(CRAWLER);
	}
	
	/**
	 * Handles specific events for the Underground Military Compound instance.<br>
	 * This method processes logic for entering, exiting, and interacting with NPCs.<br>
	 * It also manages quest progress and rewards based on player actions.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} performing the action.
	 * @return The HTML text to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = player.getQuestState(Q10323_TrainLikeItsReal.class.getSimpleName());
		String htmltext = null;
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			case "enterInstance":
			{
				if (qs.isCond(1))
				{
					enterInstance(player, npc, TEMPLATE_ID);
					qs.setCond(2, true);
				}
				else
				{
					enterInstance(player, npc, TEMPLATE_ID);
				}
				break;
			}
			case "exitInstance":
			{
				finishInstance(player, 0);
				break;
			}
			case "33021-01.html":
			case "33021-05.html":
			case "33193-01.html":
			case "33193-02.html":
			{
				htmltext = event;
				break;
			}
			case "33021-02.html":
			{
				if (qs.isCond(3))
				{
					player.sendPacket(new TutorialShowHtml(npc.getObjectId(), "..\\L2Text\\QT_003_bullet_01.htm", TutorialShowHtml.LARGE_WINDOW));
					if (player.isMageClass())
					{
						giveItems(player, NG_SPIRITSHOTS_REWARD, 500);
						showOnScreenMsg(player, NpcStringId.SPIRITSHOT_HAVE_BEEN_ADDED_TO_YOUR_INVENTORY, ExShowScreenMessage.TOP_CENTER, 10000);
						startScriptTimer("SHOW_SPIRITSHOT_SCREENMSG", 4500, player);
						qs.setCond(5, true);
					}
					else
					{
						giveItems(player, NG_SOULSHOTS_REWARD, 500);
						showOnScreenMsg(player, NpcStringId.SOULSHOT_HAVE_BEEN_ADDED_TO_YOUR_INVENTORY, ExShowScreenMessage.TOP_CENTER, 10000);
						startScriptTimer("SHOW_SOULSHOT_SCREENMSG", 4500, player);
						qs.setCond(4, true);
					}
					htmltext = event;
				}
				break;
			}
			case "33021-03.html":
			{
				if (player.isMageClass())
				{
					giveItems(player, NG_SPIRITSHOTS_REWARD, 500);
					showOnScreenMsg(player, NpcStringId.SPIRITSHOT_HAVE_BEEN_ADDED_TO_YOUR_INVENTORY, ExShowScreenMessage.TOP_CENTER, 10000);
					qs.setCond(5, true);
				}
				else
				{
					giveItems(player, NG_SOULSHOTS_REWARD, 500);
					showOnScreenMsg(player, NpcStringId.SOULSHOT_HAVE_BEEN_ADDED_TO_YOUR_INVENTORY, ExShowScreenMessage.TOP_CENTER, 10000);
					qs.setCond(4, true);
				}
				htmltext = event;
				break;
			}
			case "33021-04.html":
			{
				final Instance world = player.getInstanceWorld();
				if (qs.isCond(4))
				{
					qs.setCond(6, true);
				}
				else if (qs.isCond(5))
				{
					qs.setCond(7, true);
				}
				world.spawnGroup("second_wave");
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "SHOW_SPIRITSHOT_SCREENMSG":
			{
				showOnScreenMsg(player, NpcStringId.AUTOMATE_SPIRITSHOT_AS_SHOWN_IN_THE_TUTORIAL, ExShowScreenMessage.TOP_CENTER, 4500);
				break;
			}
			case "SHOW_SOULSHOT_SCREENMSG":
			{
				showOnScreenMsg(player, NpcStringId.AUTOMATE_SOULSHOT_AS_SHOWN_IN_THE_TUTORIAL, ExShowScreenMessage.TOP_CENTER, 4500);
				break;
			}
		}
	}
	
	/**
	 * This method handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * It determines which HTML file to display based on the NPC's ID.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * Handles the dialogue for specific NPCs based on the player's quest progress.<br>
	 * It checks if the player has started the required quest.<br>
	 * The method returns different HTML files depending on the NPC ID and current quest condition.
	 * @param npc The {@code Npc} that the player is interacting with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the path to the HTML file to be displayed.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = player.getQuestState(Q10323_TrainLikeItsReal.class.getSimpleName());
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		String htmltext = getNoQuestMsg(player);
		final Instance world = player.getInstanceWorld();
		
		final int npcId = npc.getId();
		if (npcId == GUARD)
		{
			if (world != null)
			{
				switch (qs.getCond())
				{
					case 1:
					case 2:
					{
						htmltext = "33021-06.html";
						break;
					}
					case 3:
					{
						htmltext = "33021-01.html";
						break;
					}
					case 4:
					case 5:
					case 6:
					case 7:
					{
						htmltext = "33021-03.html";
						break;
					}
					case 8:
					{
						htmltext = "33021-05.html";
						break;
					}
				}
			}
			else
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "33021-07.html";
						break;
					}
					case 2:
					case 3:
					case 4:
					case 5:
					case 6:
					case 7:
					{
						htmltext = "33021-08.html";
						break;
					}
					case 8:
					{
						htmltext = "33021-09.html";
						break;
					}
				}
			}
		}
		else if (npcId == AYMEN)
		{
			switch (qs.getCond())
			{
				case 1:
				case 2:
				case 3:
				case 4:
				case 5:
				case 6:
				case 7:
				{
					htmltext = "33193-01.html";
					break;
				}
				case 8:
				{
					htmltext = "33193-02.html";
					break;
				}
			}
		}
		return htmltext;
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method updates the quest state based on the remaining monsters in the world.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the killed entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world == null)
		{
			return;
		}
		
		final QuestState qs = player.getQuestState(Q10323_TrainLikeItsReal.class.getSimpleName());
		if (qs == null)
		{
			return;
		}
		
		switch (qs.getCond())
		{
			case 2:
			{
				final List<Monster> monsters = world.getAliveNpcs(Monster.class);
				world.setParameter("monstersCount", monsters.size());
				final int killCount = world.getParameters().getInt("monstersCount");
				if (killCount <= 0)
				{
					qs.setCond(3, true);
				}
				break;
			}
			case 6:
			case 7:
			{
				final List<Monster> monsters = world.getAliveNpcs(Monster.class);
				world.setParameter("monstersCount", monsters.size());
				final int killCount = world.getParameters().getInt("monstersCount");
				if (killCount <= 0)
				{
					qs.setCond(8, true);
				}
				break;
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code UndergroundMilitaryCompound} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new UndergroundMilitaryCompound();
	}
}
