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
package quests.Q00929_SeekerRescue;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Faction;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.ArrayUtil;

import quests.Q00836_RequestFromTheBlackbirdClan.Q00836_RequestFromTheBlackbirdClan;
import quests.Q10456_OperationRescue.Q10456_OperationRescue;

/**
 * Seeker Rescue (929)
 * @author Altur
 */
public class Q00929_SeekerRescue extends Quest
{
	// NPCs
	private static final int SPORCHA = 34230;
	private static final int MASA = 34257;
	private static final int MALE_SEEKER = 34231;
	private static final int FEMALE_SEEKER = 34232;
	
	// Monsters
	private static final int[][] MISSION_MONSTERS =
	{
		{
			23364, // Amos Master
			23363, // Amos Officer
			23361, // Mutated Fly
			23373 // Red Mutated Fly
		},
		{
			23354, // Decay Hannibal
			23363, // Amos Officer
			23355, // Armor Beast
			23367 // Red Armor Beast
		},
		{
			23364, // Amos Master
			23362, // Amos Soldier
			23361, // Mutated Fly
			23373 // Red Mutated Fly
		},
		{
			23354, // Decay Hannibal
			23362, // Amos Soldier
			23360, // Bizuard
			23372 // Red Bizuard
		},
		{
			23356, // Klein Soldier
			23368, // Red Klein Soldier
			23365, // Ailith Hunter
			23357, // Disorder Warrior
			23369 // Red Disorder Warrior
		},
		{
			23365, // Ailith Hunter
			23354, // Decay Hannibal
			23358, // Blow Archer
			23370 // Red Blow Archer
		}
	};
	private static final int[] MONSTERS =
	{
		23354, // Decay Hannibal
		23355, // Armor Beast
		23356, // Klein Soldier
		23357, // Disorder Warrior
		23358, // Blow Archer
		23360, // Bizuard
		23361, // Mutated Fly
		23362, // Amos Soldier
		23363, // Amos Officer
		23364, // Amos Master
		23365, // Ailith Hunter
		23367, // Red Armor Beast
		23368, // Red Klein Soldier
		23369, // Red Disorder Warrior
		23370, // Red Blow Archer
		23372, // Red Bizuard
		23373 // Red Mutated Fly
	};
	
	// Items
	private static final int FACTION_AMITY_TOKEN = 48030;
	private static final int BASIC_SUPPLY_BOX = 47172;
	private static final int INTERMEDIATE_SUPPLY_BOX = 47173;
	private static final int ADVANCED_SUPPLY_BOX = 47174;
	
	// Misc
	private static final int MIN_LEVEL = 99;
	private static final int MIN_FACTION_LEVEL = 2;
	private static final int INTERMEDIATE_FACTION_LEVEL = 3;
	private static final int BASIC_SEEKERS = 10;
	private static final int INTERMEDIATE_SEEKERS = 20;
	private static final int RESCUE_CHANCE = 50;
	private static final int SEEKERS_LOG_ID = 92912;
	private static final String MISSION_VAR = "mission";
	private static final String RESCUED_VAR = "rescued";
	private static final String BONUS_VAR = "bonus";
	
	public Q00929_SeekerRescue()
	{
		super(929);
		addStartNpc(SPORCHA);
		addTalkId(SPORCHA, MASA);
		addKillId(MONSTERS);
		addCondMinLevel(MIN_LEVEL, "blackbird_sporcha_q0929_02.htm");
		addCondCompletedQuest(Q10456_OperationRescue.class.getSimpleName(), "blackbird_sporcha_q0929_02.htm");
		addFactionLevel(Faction.BLACKBIRD_CLAN, MIN_FACTION_LEVEL, "blackbird_sporcha_q0929_02a.htm");
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "blackbird_sporcha_q0929_03.htm":
			case "blackbird_sporcha_q0929_04.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "blackbird_sporcha_q0929_05.htm":
			{
				final QuestState previous = player.getQuestState(Q10456_OperationRescue.class.getSimpleName());
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || (previous == null) || !previous.isCompleted() || (player.getFactionLevel(Faction.BLACKBIRD_CLAN) < MIN_FACTION_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				// Sporcha assigns one of the six seeker groups at random when the mission is taken.
				qs.set(MISSION_VAR, getRandom(MISSION_MONSTERS.length) + 1);
				htmltext = event;
				break;
			}
			case "blackbird_sporcha_q0929_08.htm":
			{
				if (!qs.isCond(14))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				addExpAndSp(player, 12113489880L, 12113460);
				addFactionPoints(player, Faction.BLACKBIRD_CLAN, 100);
				giveSupplyBox(player, false);
				qs.exitQuest(QuestFinishType.DAILY, true);
				
				final Quest qs836 = ScriptManager.getInstance().getScript(Q00836_RequestFromTheBlackbirdClan.class.getSimpleName());
				if (qs836 != null)
				{
					qs836.notifyEvent("NOTIFY_QUEST_DONE", npc, player);
				}
				
				htmltext = event;
				break;
			}
			case "blackbird_sporcha_q0929_09.htm":
			{
				if (!qs.isCond(14))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				if (!hasQuestItems(player, FACTION_AMITY_TOKEN))
				{
					htmltext = event;
					break;
				}
				
				takeItems(player, FACTION_AMITY_TOKEN, 1);
				addExpAndSp(player, 18170234820L, 18170190);
				addFactionPoints(player, Faction.BLACKBIRD_CLAN, 125);
				giveSupplyBox(player, false);
				qs.exitQuest(QuestFinishType.DAILY, true);
				
				final Quest qs836 = ScriptManager.getInstance().getScript(Q00836_RequestFromTheBlackbirdClan.class.getSimpleName());
				if (qs836 != null)
				{
					qs836.notifyEvent("NOTIFY_QUEST_DONE", npc, player);
				}
				
				htmltext = "blackbird_sporcha_q0929_08.htm";
				break;
			}
			case "blackbird_sporcha_q0929_08a.htm":
			{
				if (!qs.isCond(15))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				addExpAndSp(player, 24226979760L, 24226920);
				addFactionPoints(player, Faction.BLACKBIRD_CLAN, 200);
				giveSupplyBox(player, true);
				qs.exitQuest(QuestFinishType.DAILY, true);
				
				final Quest qs836 = ScriptManager.getInstance().getScript(Q00836_RequestFromTheBlackbirdClan.class.getSimpleName());
				if (qs836 != null)
				{
					qs836.notifyEvent("NOTIFY_QUEST_DONE", npc, player);
				}
				
				htmltext = event;
				break;
			}
			case "blackbird_sporcha_q0929_09a.htm":
			{
				if (!qs.isCond(15))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				if (!hasQuestItems(player, FACTION_AMITY_TOKEN))
				{
					htmltext = event;
					break;
				}
				
				takeItems(player, FACTION_AMITY_TOKEN, 1);
				addExpAndSp(player, 36340469640L, 36340380);
				addFactionPoints(player, Faction.BLACKBIRD_CLAN, 250);
				giveSupplyBox(player, true);
				qs.exitQuest(QuestFinishType.DAILY, true);
				
				final Quest qs836 = ScriptManager.getInstance().getScript(Q00836_RequestFromTheBlackbirdClan.class.getSimpleName());
				if (qs836 != null)
				{
					qs836.notifyEvent("NOTIFY_QUEST_DONE", npc, player);
				}
				
				htmltext = "blackbird_sporcha_q0929_08a.htm";
				break;
			}
			case "m_masa_explain_q0929_02.htm":
			case "m_masa_explain_q0929_07.htm":
			case "m_masa_explain_q0929_08.htm":
			{
				if (qs.isCond(1) && (player.getFactionLevel(Faction.BLACKBIRD_CLAN) >= MIN_FACTION_LEVEL))
				{
					htmltext = event;
				}
				break;
			}
			case "m_masa_explain_q0929_09.htm":
			{
				if (qs.isCond(1) && (player.getFactionLevel(Faction.BLACKBIRD_CLAN) >= INTERMEDIATE_FACTION_LEVEL))
				{
					htmltext = event;
				}
				break;
			}
			case "m_masa_explain_q0929_03.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				final int factionLevel = player.getFactionLevel(Faction.BLACKBIRD_CLAN);
				if (factionLevel >= INTERMEDIATE_FACTION_LEVEL)
				{
					htmltext = "m_masa_explain_q0929_04.htm";
				}
				else if (factionLevel >= MIN_FACTION_LEVEL)
				{
					htmltext = event;
				}
				break;
			}
			case "m_masa_explain_q0929_05.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				final int factionLevel = player.getFactionLevel(Faction.BLACKBIRD_CLAN);
				if (factionLevel >= INTERMEDIATE_FACTION_LEVEL)
				{
					htmltext = "m_masa_explain_q0929_06.htm";
				}
				else if (factionLevel >= MIN_FACTION_LEVEL)
				{
					htmltext = event;
				}
				break;
			}
			case "m_masa_explain_q0929_10.htm":
			{
				final int mission = qs.getInt(MISSION_VAR);
				if (!qs.isCond(1) || (player.getFactionLevel(Faction.BLACKBIRD_CLAN) < MIN_FACTION_LEVEL) || (mission < 1) || (mission > MISSION_MONSTERS.length))
				{
					break;
				}
				
				qs.setCond(mission + 1, true);
				htmltext = "m_masa_explain_q0929_" + (mission + 9) + ".htm";
				break;
			}
			case "m_masa_explain_q0929_10a.htm":
			{
				final int mission = qs.getInt(MISSION_VAR);
				if (!qs.isCond(1) || (player.getFactionLevel(Faction.BLACKBIRD_CLAN) < INTERMEDIATE_FACTION_LEVEL) || (mission < 1) || (mission > MISSION_MONSTERS.length))
				{
					break;
				}
				
				qs.setCond(mission + 7, true);
				htmltext = "m_masa_explain_q0929_" + (mission + 9) + "a.htm";
				break;
			}
			case "m_masa_explain_q0929_17.htm":
			{
				final int cond = qs.getCond();
				final int mission = qs.getInt(MISSION_VAR);
				if ((cond < 2) || (cond > 7) || (mission < 1) || (mission > MISSION_MONSTERS.length))
				{
					break;
				}
				
				htmltext = "m_masa_explain_q0929_" + (mission + 16) + ".htm";
				break;
			}
			case "m_masa_explain_q0929_17a.htm":
			{
				final int cond = qs.getCond();
				final int mission = qs.getInt(MISSION_VAR);
				if ((cond < 8) || (cond > 13) || (mission < 1) || (mission > MISSION_MONSTERS.length))
				{
					break;
				}
				
				htmltext = "m_masa_explain_q0929_" + (mission + 16) + "a.htm";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if (qs == null)
		{
			return;
		}
		
		// Retail hands the credit to one random party member in range, here it goes to the killer.
		final int cond = qs.getCond();
		if ((cond < 2) || (cond > 13) || !killer.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		final int mission = qs.getInt(MISSION_VAR);
		if ((mission < 1) || (mission > MISSION_MONSTERS.length) || !ArrayUtil.contains(MISSION_MONSTERS[mission - 1], npc.getId()))
		{
			return;
		}
		
		// Only some of the captors let a seeker loose, but every failed attempt makes the next one likelier.
		final int bonus = qs.getInt(BONUS_VAR);
		if (getRandom(1000) >= (RESCUE_CHANCE + bonus))
		{
			qs.set(BONUS_VAR, bonus + RESCUE_CHANCE);
			return;
		}
		
		// A seeker breaks free: the accumulated bonus goes back to zero and retail spawns the rescued seeker beside the credited player with no despawn timer (off_929_block.txt:530-532, GetRandomPosInCreature/CreateOnePrivateEx with a final argument of 0).
		qs.set(BONUS_VAR, 0);
		addSpawn(getRandomBoolean() ? MALE_SEEKER : FEMALE_SEEKER, killer.getX(), killer.getY(), killer.getZ(), killer.getHeading(), true, 0);
		
		final int rescued = qs.getInt(RESCUED_VAR) + 1;
		qs.set(RESCUED_VAR, rescued);
		if (cond < 8)
		{
			if (rescued >= BASIC_SEEKERS)
			{
				qs.setCond(14, true);
			}
			else
			{
				playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
		}
		else if (rescued >= INTERMEDIATE_SEEKERS)
		{
			qs.setCond(15, true);
		}
		else
		{
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == SPORCHA)
				{
					htmltext = "blackbird_sporcha_q0929_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = qs.getCond();
				if (npc.getId() == SPORCHA)
				{
					switch (cond)
					{
						case 1:
						{
							htmltext = "blackbird_sporcha_q0929_06.htm";
							break;
						}
						case 14:
						{
							htmltext = "blackbird_sporcha_q0929_07.htm";
							break;
						}
						case 15:
						{
							htmltext = "blackbird_sporcha_q0929_07a.htm";
							break;
						}
					}
					break;
				}
				
				if (cond == 1)
				{
					if (player.getFactionLevel(Faction.BLACKBIRD_CLAN) >= MIN_FACTION_LEVEL)
					{
						htmltext = "m_masa_explain_q0929_01.htm";
					}
				}
				else if (cond < 8)
				{
					htmltext = "m_masa_explain_q0929_16.htm";
				}
				else if (cond < 14)
				{
					htmltext = "m_masa_explain_q0929_16a.htm";
				}
				else
				{
					htmltext = "m_masa_explain_q0929_23.htm";
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npc.getId() != SPORCHA)
				{
					break;
				}
				
				if (!qs.isNowAvailable())
				{
					htmltext = getAlreadyCompletedMsg(player, QuestFinishType.DAILY);
					break;
				}
				
				qs.setState(State.CREATED);
				
				// The engine only tests the start conditions while the state is CREATED, so the daily re-take has to test them here.
				final String startConditionHtml = getStartConditionHtml(player, npc);
				if (startConditionHtml != null)
				{
					htmltext = startConditionHtml;
					break;
				}
				
				htmltext = "blackbird_sporcha_q0929_01.htm";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return super.getNpcLogList(player);
		}
		
		final int cond = qs.getCond();
		if ((cond >= 2) && (cond <= 13))
		{
			final Set<NpcLogListHolder> holder = new HashSet<>(1);
			holder.add(new NpcLogListHolder(SEEKERS_LOG_ID, true, qs.getInt(RESCUED_VAR))); // Rescue the Seekers
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
	
	/**
	 * Rolls one of the three Blackbird Clan supply boxes and hands it to the player.
	 * @param player The player receiving the box.
	 * @param intermediate {@code true} for the intermediate mission table, {@code false} for the basic one.
	 */
	private void giveSupplyBox(Player player, boolean intermediate)
	{
		final int chance = getRandom(1000);
		if (chance < (intermediate ? 100 : 850))
		{
			giveItems(player, BASIC_SUPPLY_BOX, 1);
		}
		else if (chance < 950)
		{
			giveItems(player, INTERMEDIATE_SUPPLY_BOX, 1);
		}
		else
		{
			giveItems(player, ADVANCED_SUPPLY_BOX, 1);
		}
	}
}
