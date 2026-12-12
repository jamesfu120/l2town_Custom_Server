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
package quests.Q11029_WindOfDestinyPromise;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.xml.CategoryData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.classchange.ExRequestClassChangeUi;

import quests.Q11036_ChangedSpirits.Q11036_ChangedSpirits;
import quests.Q11037_WhyAreTheRatelHere.Q11037_WhyAreTheRatelHere;
import quests.Q11038_GrowlersTurnedViolent.Q11038_GrowlersTurnedViolent;
import quests.Q11039_CommunicationBreakdown.Q11039_CommunicationBreakdown;
import quests.Q11040_AttackOfTheEnragedForest.Q11040_AttackOfTheEnragedForest;

/**
 * Wind of Destiny - Promise (11029)
 * @author Altur
 */
public class Q11029_WindOfDestinyPromise extends Quest
{
	// NPCs
	private static final int TARTI = 34505;
	private static final int PIO = 33963;
	private static final int RAYMOND = 30289;
	private static final int KAIN = 33979;
	private static final int WIZARD = 33980;
	private static final int SOBBING_WINDRA = 24391;
	private static final int WHISPERING_WINDRA = 24392;
	private static final int GIGGLING_WINDRA = 24393;
	private static final int FEAR_RATEL = 24394;
	private static final int FEAR_RATEL_ROBUST = 24395;
	private static final int FEAR_SHRIEGER = 24396;
	private static final int FEAR_SHRIEGER_EVOLVE = 24397;
	private static final int FEAR_SHRIEGER_ROBUST = 24398;
	private static final int FUSSY_LEAF = 24399;
	private static final int FUSSY_ARBOR = 24400;
	private static final int TINY_WINDIMA = 24401;
	private static final int GIANT_WINDIMA = 24402;
	
	// Items
	private static final int ERTHEIA_PROPHECY_DEVICE_PIECE = 39537;
	private static final int PROPHECY_DEVICE_PIECE_KAIN = 39538;
	private static final int SPOIL_ENERGY = 80952;
	private static final int STUCK_SHARD = 80953;
	private static final ItemHolder SOE_PIO = new ItemHolder(80681, 1);
	private static final ItemHolder SOE_TARTI = new ItemHolder(80677, 1);
	
	// Locations
	private static final Location WINDRA_TELEPORT = new Location(-74631, 94630, -3736);
	private static final Location RATEL_TELEPORT = new Location(-80777, 91995, -3720);
	private static final Location SHRIEGER_TELEPORT = new Location(-84963, 80967, -3144);
	private static final Location LEAF_TELEPORT = new Location(-87808, 87292, -3424);
	private static final Location WINDIMA_TELEPORT = new Location(-91374, 92270, -3360);
	
	// Misc
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final String WIZARD_OBJECT_ID_VAR = "WizardObjectId";
	private static final int MIN_LEVEL = 40;
	private static final int LEVEL_76 = 76;
	private static final int FORTRESS_OF_THE_DEAD_INSTANCE = 254;
	
	public Q11029_WindOfDestinyPromise()
	{
		super(11029);
		addStartNpc(TARTI);
		addTalkId(TARTI, PIO, RAYMOND, KAIN, WIZARD);
		addKillId(SOBBING_WINDRA, WHISPERING_WINDRA, GIGGLING_WINDRA, FEAR_RATEL, FEAR_RATEL_ROBUST, FEAR_SHRIEGER, FEAR_SHRIEGER_EVOLVE, FEAR_SHRIEGER_ROBUST, FUSSY_LEAF, FUSSY_ARBOR, TINY_WINDIMA, GIANT_WINDIMA);
		registerQuestItems(ERTHEIA_PROPHECY_DEVICE_PIECE, PROPHECY_DEVICE_PIECE_KAIN /* , SPOIL_ENERGY */ /* , STUCK_SHARD */, SOE_PIO.getId(), SOE_TARTI.getId());
		addCondMinLevel(MIN_LEVEL, "tarti_q11029_02.htm");
		addCondRace(Race.ERTHEIA, "tarti_q11029_02.htm");
		addCondCompletedQuest("Q11028_WindOfDestinyEncounter", "tarti_q11029_02.htm");
		setQuestNameNpcStringId(NpcStringId.LV_40_WIND_OF_DESTINY_PROMISE);
	}
	
	private boolean isThirdClassEligible(Player player)
	{
		return CategoryData.getInstance().isInCategory(CategoryType.THIRD_CLASS_GROUP, player.getPlayerClass().getId());
	}
	
	private boolean isAlreadyRewarded(Player player, String questName)
	{
		return player.hasQuestState(questName) && player.getQuestState(questName).isCompleted();
	}
	
	// Own QuestState guard, no exact retail precedent.
	// The retail block (off_11029_block.txt, lines 864-880) guards this spawn.
	// It checks GetCreatureFromID and IsNullCreature/.alive on a shared variable before CreateOnePrivateEx.
	// Our engine has no equivalent shared creature slot.
	// We track the spawned instance's object id per player in QuestState instead.
	private Npc getStoredWizard(QuestState qs)
	{
		final WorldObject object = World.findObject(qs.getInt(WIZARD_OBJECT_ID_VAR));
		if ((object == null) || !object.isNpc())
		{
			return null;
		}
		
		final Npc npc = object.asNpc();
		return (npc.getId() == WIZARD) ? npc : null;
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			// Tarti - offer / acceptance.
			case "tarti_q11029_03.htm":
			{
				if (!qs.isCreated() || !isThirdClassEligible(player))
				{
					break;
				}
				
				htmltext = event;
				break;
			}
			case "tarti_q11029_04.htm":
			{
				if (!qs.isCreated() || !isThirdClassEligible(player))
				{
					break;
				}
				
				htmltext = event;
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated() || !isThirdClassEligible(player))
				{
					break;
				}
				
				qs.startQuest();
				giveStoryBuffReward(npc, player);
				htmltext = "tarti_q11029_05.htm";
				break;
			}
			
			// Tarti / Pio - teleports to the training zones.
			case "teleport_windra":
			{
				if (qs.isCond(1))
				{
					player.teleToLocation(WINDRA_TELEPORT);
				}
				break;
			}
			case "teleport_ratel":
			{
				if (qs.isCond(4))
				{
					player.teleToLocation(RATEL_TELEPORT);
				}
				break;
			}
			case "teleport_shrieger":
			{
				if (qs.isCond(7))
				{
					player.teleToLocation(SHRIEGER_TELEPORT);
				}
				break;
			}
			case "teleport_leaf":
			{
				if (qs.isCond(10))
				{
					player.teleToLocation(LEAF_TELEPORT);
				}
				break;
			}
			case "teleport_windima":
			{
				if (qs.isCond(13))
				{
					player.teleToLocation(WINDIMA_TELEPORT);
				}
				break;
			}
			
			// Pio - windra confirmation (cond 2 -> 3).
			case "q_pio_q11029_03.htm":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "q_lowlevel.htm";
					break;
				}
				
				if (!isAlreadyRewarded(player, Q11036_ChangedSpirits.class.getSimpleName()))
				{
					addExpAndSp(player, 14281098, 12852);
				}
				
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			case "q_pio_q11029_05.htm":
			case "q_pio_q11029_06.htm":
			{
				if (qs.isCond(3))
				{
					htmltext = event;
				}
				break;
			}
			case "q_pio_q11029_07.htm":
			{
				if (!qs.isCond(3))
				{
					break;
				}
				
				qs.setCond(4, true);
				giveStoryBuffReward(npc, player);
				htmltext = event;
				break;
			}
			
			// Pio - ratel confirmation (cond 5 -> 6).
			case "q_pio_q11029_10.htm":
			{
				if (!qs.isCond(5))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "q_lowlevel.htm";
					break;
				}
				
				if (!isAlreadyRewarded(player, Q11037_WhyAreTheRatelHere.class.getSimpleName()))
				{
					addExpAndSp(player, 30949789, 27854);
				}
				
				qs.setCond(6, true);
				htmltext = event;
				break;
			}
			case "q_pio_q11029_12.htm":
			case "q_pio_q11029_13.htm":
			{
				if (qs.isCond(6))
				{
					htmltext = event;
				}
				break;
			}
			case "q_pio_q11029_14.htm":
			{
				if (!qs.isCond(6))
				{
					break;
				}
				
				qs.setCond(7, true);
				giveStoryBuffReward(npc, player);
				htmltext = event;
				break;
			}
			
			// Pio - shrieger confirmation (cond 8 -> 9).
			case "q_pio_q11029_17.htm":
			{
				if (!qs.isCond(8))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "q_lowlevel.htm";
					break;
				}
				
				if (!isAlreadyRewarded(player, Q11038_GrowlersTurnedViolent.class.getSimpleName()))
				{
					addExpAndSp(player, 76142825, 68528);
				}
				
				takeItems(player, SPOIL_ENERGY, -1);
				qs.setCond(9, true);
				htmltext = event;
				break;
			}
			case "q_pio_q11029_19.htm":
			case "q_pio_q11029_20.htm":
			{
				if (qs.isCond(9))
				{
					htmltext = event;
				}
				break;
			}
			case "q_pio_q11029_21.htm":
			{
				if (!qs.isCond(9))
				{
					break;
				}
				
				qs.setCond(10, true);
				giveStoryBuffReward(npc, player);
				htmltext = event;
				break;
			}
			
			// Pio - fussy leaf / arbor confirmation (cond 11 -> 12).
			case "q_pio_q11029_24.htm":
			{
				if (!qs.isCond(11))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "q_lowlevel.htm";
					break;
				}
				
				if (!isAlreadyRewarded(player, Q11039_CommunicationBreakdown.class.getSimpleName()))
				{
					addExpAndSp(player, 174520303, 157068);
				}
				
				takeItems(player, STUCK_SHARD, -1);
				qs.setCond(12, true);
				htmltext = event;
				break;
			}
			case "q_pio_q11029_26.htm":
			case "q_pio_q11029_27.htm":
			{
				if (qs.isCond(12))
				{
					htmltext = event;
				}
				break;
			}
			case "q_pio_q11029_28.htm":
			{
				if (!qs.isCond(12))
				{
					break;
				}
				
				qs.setCond(13, true);
				giveStoryBuffReward(npc, player);
				htmltext = event;
				break;
			}
			
			// Tarti - windima confirmation (cond 14 -> 15).
			case "tarti_q11029_09.htm":
			{
				if (!qs.isCond(14))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "q_lowlevel.htm";
					break;
				}
				
				if (!isAlreadyRewarded(player, Q11040_AttackOfTheEnragedForest.class.getSimpleName()))
				{
					addExpAndSp(player, 661158442, 595042);
					giveAdena(player, 240000, true);
				}
				
				qs.setCond(15, true);
				htmltext = event;
				break;
			}
			case "tarti_q11029_13.htm":
			case "tarti_q11029_14.htm":
			{
				if (qs.isCond(15))
				{
					htmltext = event;
				}
				break;
			}
			case "tarti_q11029_15.htm":
			{
				if (qs.isCond(15))
				{
					htmltext = getHtm(player, event).replace("%name%", player.getName());
				}
				break;
			}
			case "tarti_wind_of_destiny_choice":
			{
				if (!qs.isCond(15))
				{
					break;
				}
				
				if (player.getLevel() >= LEVEL_76)
				{
					qs.setCond(17, true);
					htmltext = "tarti_q11027_16.htm";
				}
				else
				{
					qs.setCond(16, true);
					htmltext = "tarti_q11027_15.htm";
				}
				break;
			}
			
			// Tarti - waiting for Kain's news (cond 19, no state change).
			case "tarti_q11029_21.htm":
			case "tarti_q11029_22.htm":
			case "tarti_q11029_23.htm":
			case "tarti_q11029_24.htm":
			{
				if (qs.isCond(19))
				{
					htmltext = event;
				}
				break;
			}
			
			// Tarti - final talk, class change is available (cond 19).
			case "tarti_q11029_25.htm":
			{
				if (!qs.isCond(19))
				{
					break;
				}
				
				if (player.getLevel() < LEVEL_76)
				{
					htmltext = "q_lowlevel.htm";
					break;
				}
				
				takeItems(player, ERTHEIA_PROPHECY_DEVICE_PIECE, -1);
				takeItems(player, PROPHECY_DEVICE_PIECE_KAIN, -1);
				qs.exitQuest(false, true);
				if (isThirdClassEligible(player) || (CategoryData.getInstance().isInCategory(CategoryType.SECOND_CLASS_GROUP, player.getPlayerClass().getId()) && (player.getRace() == Race.ERTHEIA)))
				{
					player.sendPacket(ExRequestClassChangeUi.STATIC_PACKET);
				}
				
				htmltext = event;
				break;
			}
			
			// Raymond.
			case "bishop_raimund_q11029_05.htm":
			{
				if (qs.isCond(17))
				{
					htmltext = event;
				}
				break;
			}
			case "bishop_raimund_q11029_03.htm":
			{
				if (!qs.isCond(17))
				{
					break;
				}
				
				qs.setCond(18, true);
				htmltext = event;
				break;
			}
			case "enter_fortress_of_the_dead":
			{
				if (qs.isCond(18))
				{
					InstanceManager.getInstance().createInstance(FORTRESS_OF_THE_DEAD_INSTANCE, player);
				}
				break;
			}
			
			// Kain van Halter (cond 18, dialogue chain).
			case "q_kain_van_holter_q11029_02.htm":
			case "q_kain_van_holter_q11029_03.htm":
			case "q_kain_van_holter_q11029_04.htm":
			case "q_kain_van_holter_q11029_05.htm":
			case "q_kain_van_holter_q11029_06.htm":
			case "q_kain_van_holter_q11029_07.htm":
			case "q_kain_van_holter_q11029_08.htm":
			case "q_kain_van_holter_q11029_09.htm":
			{
				if (qs.isCond(18))
				{
					htmltext = event;
				}
				break;
			}
			case "q_kain_van_holter_q11029_10.htm":
			{
				if (!qs.isCond(18))
				{
					break;
				}
				
				giveItems(player, PROPHECY_DEVICE_PIECE_KAIN, 1);
				htmltext = event;
				break;
			}
			case "q_kain_van_holter_q11029_11.htm":
			{
				if (!qs.isCond(18))
				{
					break;
				}
				
				final Npc storedWizard = getStoredWizard(qs);
				if ((storedWizard == null) || storedWizard.isDead())
				{
					qs.set(WIZARD_OBJECT_ID_VAR, addSpawn(WIZARD, player, true, 0).getObjectId());
				}
				
				htmltext = event;
				break;
			}
			
			// Mysterious Wizard (cond 18 -> 19).
			case "q_wizard_of_mystery_q11029_02.htm":
			{
				if (qs.isCond(18))
				{
					htmltext = event;
				}
				break;
			}
			case "wizard_farewell":
			{
				// Own QuestState despawn, no exact retail precedent.
				// The retail block despawns the wizard via SendScriptEvent(myself.boss, @SCE_DESPAWN, 0).
				// We call deleteMe() on the QuestState-tracked wizard instead (off_11029_block.txt, lines 918-925).
				// GetGlobalMap, the cutscene SendScriptEvent and AddTimerEx match no resolved symbol.
				// That part of the cutscene stays a documented gap; see the delivery notes.
				if (qs.isCond(18))
				{
					final Npc storedWizard = getStoredWizard(qs);
					if (storedWizard != null)
					{
						storedWizard.deleteMe();
					}
					
					qs.unset(WIZARD_OBJECT_ID_VAR);
					qs.setCond(19, true);
				}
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
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == TARTI)
				{
					if (isThirdClassEligible(player))
					{
						htmltext = "tarti_q11029_01.htm";
					}
					else if (CategoryData.getInstance().isInCategory(CategoryType.SECOND_CLASS_GROUP, player.getPlayerClass().getId()))
					{
						htmltext = "tarti_q11029_02.htm";
					}
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case TARTI:
					{
						if (qs.isCond(1))
						{
							htmltext = "tarti_q11029_06.htm";
						}
						else if (qs.isCond(13))
						{
							htmltext = "tarti_q11029_07.htm";
						}
						else if (qs.isCond(14))
						{
							htmltext = "tarti_q11029_08.htm";
						}
						else if (qs.isCond(15))
						{
							htmltext = "tarti_q11029_10.htm";
						}
						else if (qs.isCond(16))
						{
							htmltext = "tarti_q11029_18.htm";
						}
						else if (qs.isCond(17))
						{
							htmltext = "tarti_q11029_19.htm";
						}
						else if (qs.isCond(19))
						{
							htmltext = "tarti_q11029_20.htm";
						}
						break;
					}
					case PIO:
					{
						if (qs.isCond(1))
						{
							htmltext = "q_pio_q11029_01.htm";
						}
						else if (qs.isCond(2))
						{
							htmltext = "q_pio_q11029_02.htm";
						}
						else if (qs.isCond(3))
						{
							htmltext = "q_pio_q11029_04.htm";
						}
						else if (qs.isCond(4))
						{
							htmltext = "q_pio_q11029_08.htm";
						}
						else if (qs.isCond(5))
						{
							htmltext = "q_pio_q11029_09.htm";
						}
						else if (qs.isCond(6))
						{
							htmltext = "q_pio_q11029_11.htm";
						}
						else if (qs.isCond(7))
						{
							htmltext = "q_pio_q11029_15.htm";
						}
						else if (qs.isCond(8))
						{
							htmltext = "q_pio_q11029_16.htm";
						}
						else if (qs.isCond(9))
						{
							htmltext = "q_pio_q11029_18.htm";
						}
						else if (qs.isCond(10))
						{
							htmltext = "q_pio_q11029_22.htm";
						}
						else if (qs.isCond(11))
						{
							htmltext = "q_pio_q11029_23.htm";
						}
						else if (qs.isCond(12))
						{
							htmltext = "q_pio_q11029_25.htm";
						}
						else if (qs.isCond(13))
						{
							htmltext = "q_pio_q11029_29.htm";
						}
						break;
					}
					case RAYMOND:
					{
						if (qs.isCond(16))
						{
							if (player.getLevel() >= LEVEL_76)
							{
								qs.setCond(17, true);
								htmltext = "bishop_raimund_q11029_02.htm";
							}
							else
							{
								htmltext = "bishop_raimund_q11029_01.htm";
							}
						}
						else if (qs.isCond(17))
						{
							htmltext = "bishop_raimund_q11029_02.htm";
						}
						else if (qs.isCond(18))
						{
							htmltext = "bishop_raimund_q11029_04.htm";
						}
						break;
					}
					case KAIN:
					{
						if (qs.isCond(18))
						{
							htmltext = "q_kain_van_holter_q11029_01.htm";
						}
						break;
					}
					case WIZARD:
					{
						if (qs.isCond(18))
						{
							htmltext = "q_wizard_of_mystery_q11029_01.htm";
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
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if (qs == null)
		{
			return;
		}
		
		switch (npc.getId())
		{
			case SOBBING_WINDRA:
			case WHISPERING_WINDRA:
			case GIGGLING_WINDRA:
			{
				if (qs.isCond(1))
				{
					final int killCount = qs.getInt(KILL_COUNT_VAR) + 1;
					if (killCount < 30)
					{
						qs.set(KILL_COUNT_VAR, killCount);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						sendNpcLogList(killer);
					}
					else
					{
						qs.setCond(2, true);
						qs.unset(KILL_COUNT_VAR);
						giveItems(killer, SOE_PIO);
						showOnScreenMsg(killer, NpcStringId.USE_SCROLL_OF_ESCAPE_PIO_IN_YOUR_INVENTORY_NTALK_TO_PIO_TO_COMPLETE_THE_QUEST, ExShowScreenMessage.TOP_CENTER, 10000);
					}
				}
				break;
			}
			case FEAR_RATEL:
			case FEAR_RATEL_ROBUST:
			{
				if (qs.isCond(4))
				{
					final int killCount = qs.getInt(KILL_COUNT_VAR) + 1;
					if (killCount < 30)
					{
						qs.set(KILL_COUNT_VAR, killCount);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						sendNpcLogList(killer);
					}
					else
					{
						qs.setCond(5, true);
						qs.unset(KILL_COUNT_VAR);
						giveItems(killer, SOE_PIO);
						showOnScreenMsg(killer, NpcStringId.USE_SCROLL_OF_ESCAPE_PIO_IN_YOUR_INVENTORY_NTALK_TO_PIO_TO_COMPLETE_THE_QUEST, ExShowScreenMessage.TOP_CENTER, 10000);
					}
				}
				break;
			}
			case FEAR_SHRIEGER:
			case FEAR_SHRIEGER_EVOLVE:
			case FEAR_SHRIEGER_ROBUST:
			{
				if (qs.isCond(7) && giveItemRandomly(killer, SPOIL_ENERGY, 1, 15, 0.75, true))
				{
					qs.setCond(8, true);
					giveItems(killer, SOE_PIO);
					showOnScreenMsg(killer, NpcStringId.USE_SCROLL_OF_ESCAPE_PIO_IN_YOUR_INVENTORY_NTALK_TO_PIO_TO_COMPLETE_THE_QUEST, ExShowScreenMessage.TOP_CENTER, 10000);
				}
				break;
			}
			case FUSSY_LEAF:
			case FUSSY_ARBOR:
			{
				if (qs.isCond(10) && giveItemRandomly(killer, STUCK_SHARD, 1, 15, 0.75, true))
				{
					qs.setCond(11, true);
					giveItems(killer, SOE_PIO);
					showOnScreenMsg(killer, NpcStringId.USE_SCROLL_OF_ESCAPE_PIO_IN_YOUR_INVENTORY_NTALK_TO_PIO_TO_COMPLETE_THE_QUEST, ExShowScreenMessage.TOP_CENTER, 10000);
				}
				break;
			}
			case TINY_WINDIMA:
			case GIANT_WINDIMA:
			{
				if (qs.isCond(13))
				{
					final int killCount = qs.getInt(KILL_COUNT_VAR) + 1;
					if (killCount < 30)
					{
						qs.set(KILL_COUNT_VAR, killCount);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						sendNpcLogList(killer);
					}
					else
					{
						qs.setCond(14, true);
						qs.unset(KILL_COUNT_VAR);
						giveItems(killer, SOE_TARTI);
						showOnScreenMsg(killer, NpcStringId.USE_SCROLL_OF_ESCAPE_TARTI_IN_YOUR_INVENTORY_NTALK_TO_TARTI_TO_COMPLETE_THE_QUEST, ExShowScreenMessage.TOP_CENTER, 10000);
					}
				}
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs != null)
		{
			if (qs.isCond(1))
			{
				final Set<NpcLogListHolder> holder = new HashSet<>();
				holder.add(new NpcLogListHolder(NpcStringId.DEFEAT_THE_PACK_OF_WINDRA_2.getId(), true, qs.getInt(KILL_COUNT_VAR)));
				return holder;
			}
			else if (qs.isCond(4))
			{
				final Set<NpcLogListHolder> holder = new HashSet<>();
				holder.add(new NpcLogListHolder(NpcStringId.ERADICATE_THE_FEAR_RATEL_2.getId(), true, qs.getInt(KILL_COUNT_VAR)));
				return holder;
			}
			else if (qs.isCond(13))
			{
				final Set<NpcLogListHolder> holder = new HashSet<>();
				holder.add(new NpcLogListHolder(NpcStringId.DEFEAT_THE_PACK_OF_WINDIMA_2.getId(), true, qs.getInt(KILL_COUNT_VAR)));
				return holder;
			}
		}
		
		return super.getNpcLogList(player);
	}
	
	// Mirrors Q11026_PathOfDestinyConviction's own login reminder.
	// Needed so a graduate of this quest still gets the class change popup on later logins.
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		final Player player = event.getPlayer();
		if ((player == null) || (player.getRace() != Race.ERTHEIA) || !CategoryData.getInstance().isInCategory(CategoryType.SECOND_CLASS_GROUP, player.getPlayerClass().getId()))
		{
			return;
		}
		
		final QuestState qs = getQuestState(player, false);
		if (PlayerConfig.DISABLE_TUTORIAL || ((qs != null) && qs.isCompleted()))
		{
			player.sendPacket(ExRequestClassChangeUi.STATIC_PACKET);
		}
	}
}
