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
package quests.Q10870_UnfinishedDevice;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.ArrayUtil;

/**
 * Unfinished Device (10870)
 * @author Altur
 */
public class Q10870_UnfinishedDevice extends Quest
{
	// NPCs
	private static final int GAROM = 34021;
	private static final int EILIS_EIN = 34017; // this branch's own npc data spells it "Eilis Ein" (title Captain), not the "Eigis Ein" spelling used elsewhere
	private static final int SIR_KRISTOF_RODEMAI = 30756;
	private static final int KAIENA = 30720;
	
	// Items
	private static final int UNFINISHED_TRACKING_DEVICE = 90749;
	private static final int VANOR_SILENOS_TOTEM = 90750;
	private static final int MONSTER_BLOOD = 90751;
	private static final int ZAKEN_TRACKING_DEVICE = 90752;
	private static final int PIRATES_EYEPATCH = 6845;
	
	// Misc
	private static final int MIN_LEVEL = 70;
	private static final int TOTEM_COUNT = 50;
	private static final int BLOOD_COUNT = 50;
	private static final long REWARD_EXP = 450000;
	private static final int REWARD_SP = 13500;
	
	// Monsters at the War-Torn Plains, drop the totem count toward Vanor Silenos Totem
	private static final int[] WAR_TORN_PLAINS_MONSTERS =
	{
		20659, // Graveyard Wanderer
		20660, // Archer of Greed
		20661, // Hatar Ratman Thief
		20662, // Hatar Ratman Boss
		20663, // Hatar Hanishee
		20664, // Deprive
		20665, // Taik Orc Supply
		20667, // Farcran
	};
	
	// Monsters at the Plains of Glory, drop toward Monster Blood
	private static final int[] PLAINS_OF_GLORY_MONSTERS =
	{
		20681, // Vanor Silenos
		20682, // Vanor Silenos Solider
		20683, // Vanor Silenos Scout
		20684, // Vanor Silenos Warrior
		20685, // Vanor Silenos Shaman
		20686, // Vanor Silenos Chieftain
		24014, // Vanor
	};
	
	public Q10870_UnfinishedDevice()
	{
		super(10870);
		addStartNpc(GAROM);
		addTalkId(GAROM, EILIS_EIN, SIR_KRISTOF_RODEMAI, KAIENA);
		addKillId(WAR_TORN_PLAINS_MONSTERS);
		addKillId(PLAINS_OF_GLORY_MONSTERS);
		registerQuestItems(UNFINISHED_TRACKING_DEVICE, VANOR_SILENOS_TOTEM, MONSTER_BLOOD, ZAKEN_TRACKING_DEVICE);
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
			case "investgator_garom_q10870_03.htm":
			{
				if (qs.isCreated() && canStart(player))
				{
					htmltext = event;
				}
				break;
			}
			case "investgator_garom_q10870_04.htm":
			{
				if (qs.isCreated() && canStart(player))
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated() || !canStart(player))
				{
					break;
				}
				
				giveItems(player, UNFINISHED_TRACKING_DEVICE, 1);
				qs.startQuest(); // sets cond to 1 and plays ITEMSOUND_QUEST_ACCEPT, matching the retail block
				htmltext = "investgator_garom_q10870_05.htm";
				break;
			}
			case "aegis_ain_q10870_02.htm":
			{
				if (qs.isCond(1))
				{
					htmltext = event;
				}
				break;
			}
			case "aegis_ain_q10870_03.htm":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true); // also plays ITEMSOUND_QUEST_MIDDLE, matching the retail block
					htmltext = event;
				}
				break;
			}
			case "sir_kristof_rodemai_q10870_02.htm":
			{
				if (qs.isCond(2))
				{
					htmltext = event;
				}
				break;
			}
			case "sir_kristof_rodemai_q10870_03.htm":
			{
				if (qs.isCond(2))
				{
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "magister_kaiena_q10870_02.htm":
			{
				if (qs.isCond(3))
				{
					htmltext = event;
				}
				break;
			}
			case "magister_kaiena_q10870_03.htm":
			{
				if (qs.isCond(3))
				{
					htmltext = event;
				}
				break;
			}
			case "magister_kaiena_q10870_04.htm":
			{
				if (qs.isCond(3))
				{
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "magister_kaiena_q10870_07.htm":
			{
				if (!qs.isCond(5))
				{
					break;
				}
				
				giveItems(player, ZAKEN_TRACKING_DEVICE, 1);
				takeItems(player, UNFINISHED_TRACKING_DEVICE, -1);
				takeItems(player, VANOR_SILENOS_TOTEM, -1);
				takeItems(player, MONSTER_BLOOD, -1);
				qs.setCond(6, true);
				htmltext = event;
				break;
			}
			case "aegis_ain_q10870_06.htm":
			{
				if (qs.isCond(6))
				{
					htmltext = event;
				}
				break;
			}
			case "aegis_ain_q10870_07.htm":
			{
				if (!qs.isCond(6) || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				addExpAndSp(player, REWARD_EXP, REWARD_SP);
				giveItems(player, PIRATES_EYEPATCH, 1);
				takeItems(player, ZAKEN_TRACKING_DEVICE, -1);
				qs.exitQuest(false, true); // one-time quest: keeps State.COMPLETED and plays ITEMSOUND_QUEST_FINISH
				htmltext = event;
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getId();
		if (ArrayUtil.contains(WAR_TORN_PLAINS_MONSTERS, npcId))
		{
			final QuestState qs = getRandomPartyMemberState(killer, 4, 3, npc);
			if (qs == null)
			{
				return;
			}
			
			final Player player = qs.getPlayer();
			final long totemCount = getQuestItemsCount(player, VANOR_SILENOS_TOTEM);
			final long bloodCount = getQuestItemsCount(player, MONSTER_BLOOD);
			if (((totemCount + 1) >= TOTEM_COUNT) && (bloodCount >= BLOOD_COUNT))
			{
				giveItems(player, VANOR_SILENOS_TOTEM, 1);
				qs.setCond(5, true);
			}
			else if (totemCount < TOTEM_COUNT)
			{
				giveItems(player, VANOR_SILENOS_TOTEM, 1, true);
			}
		}
		else if (ArrayUtil.contains(PLAINS_OF_GLORY_MONSTERS, npcId))
		{
			final QuestState qs = getRandomPartyMemberState(killer, 4, 3, npc);
			if (qs == null)
			{
				return;
			}
			
			final Player player = qs.getPlayer();
			final long totemCount = getQuestItemsCount(player, VANOR_SILENOS_TOTEM);
			final long bloodCount = getQuestItemsCount(player, MONSTER_BLOOD);
			if ((totemCount >= TOTEM_COUNT) && ((bloodCount + 1) >= BLOOD_COUNT))
			{
				giveItems(player, MONSTER_BLOOD, 1);
				qs.setCond(5, true);
			}
			else if (bloodCount < BLOOD_COUNT)
			{
				giveItems(player, MONSTER_BLOOD, 1, true);
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		final int npcId = npc.getId();
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npcId == GAROM)
				{
					htmltext = canStart(player) ? "investgator_garom_q10870_01.htm" : "investgator_garom_q10870_02.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = qs.getCond();
				switch (npcId)
				{
					case GAROM:
					{
						if (cond == 1)
						{
							htmltext = "investgator_garom_q10870_06.htm";
						}
						break;
					}
					case EILIS_EIN:
					{
						switch (cond)
						{
							case 1:
							{
								htmltext = "aegis_ain_q10870_01.htm";
								break;
							}
							case 2:
							{
								htmltext = "aegis_ain_q10870_04.htm";
								break;
							}
							case 6:
							{
								htmltext = "aegis_ain_q10870_05.htm";
								break;
							}
							default:
							{
								break;
							}
						}
						break;
					}
					case SIR_KRISTOF_RODEMAI:
					{
						if (cond == 2)
						{
							htmltext = "sir_kristof_rodemai_q10870_01.htm";
						}
						else if (cond == 3)
						{
							htmltext = "sir_kristof_rodemai_q10870_04.htm";
						}
						break;
					}
					case KAIENA:
					{
						switch (cond)
						{
							case 3:
							{
								htmltext = "magister_kaiena_q10870_01.htm";
								break;
							}
							case 4:
							{
								htmltext = "magister_kaiena_q10870_05.htm";
								break;
							}
							case 5:
							{
								htmltext = "magister_kaiena_q10870_06.htm";
								break;
							}
							case 6:
							{
								htmltext = "magister_kaiena_q10870_08.htm";
								break;
							}
							default:
							{
								break;
							}
						}
						break;
					}
					default:
					{
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	private boolean canStart(Player player)
	{
		return (player.getLevel() >= MIN_LEVEL) && hasCompletedDarkSideOfPower(player);
	}
	
	private boolean hasCompletedDarkSideOfPower(Player player)
	{
		// Retail gates this quest on completing Q10868 (The Dark Side of Power).
		// Q10868 ships together with this quest in this same branch.
		// It is looked up by name, package quests.Q10868_TheDarkSideOfPower.
		final QuestState prevQuest = player.getQuestState("Q10868_TheDarkSideOfPower");
		return (prevQuest != null) && prevQuest.isCompleted();
	}
}
