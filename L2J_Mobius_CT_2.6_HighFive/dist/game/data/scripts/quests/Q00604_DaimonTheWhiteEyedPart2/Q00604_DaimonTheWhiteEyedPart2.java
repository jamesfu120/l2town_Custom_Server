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
package quests.Q00604_DaimonTheWhiteEyedPart2;

import org.l2jmobius.gameserver.config.NpcConfig;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Daimon the White-Eyed - Part 2 (604)
 * @author Mobius
 */
public class Q00604_DaimonTheWhiteEyedPart2 extends Quest
{
	// NPCs
	private static final int DAIMONS_ALTAR = 31541;
	private static final int EYE_OF_ARGOS = 31683;
	
	// Raid Boss
	private static final int DAIMON_THE_WHITE_EYED = 25290;
	
	// Items
	private static final int UNFINISHED_SUMMON_CRYSTAL = 7192;
	private static final int SUMMON_CRYSTAL = 7193;
	private static final int ESSENCE_OF_DAIMON = 7194;
	
	// Rewards
	private static final int DYE_I2M2_C = 4595; // Greater Dye of INT <Int+2 Men-2>
	private static final int DYE_I2W2_C = 4596; // Greater Dye of INT <Int+2 Wit-2>
	private static final int DYE_M2I2_C = 4597; // Greater Dye of MEN <Men+2 Int-2>
	private static final int DYE_M2W2_C = 4598; // Greater Dye of MEN <Men+2 Wit-2>
	private static final int DYE_W2I2_C = 4599; // Greater Dye of WIT <Wit+2 Int-2>
	private static final int DYE_W2M2_C = 4600; // Greater Dye of WIT <Wit+2 Men-2>
	
	// Location
	private static final Location DAIMON_THE_WHITE_EYED_LOC = new Location(186320, -43904, -3175);
	
	// Misc
	private static final String DAIMON_THE_WHITE_EYED_RESPAWN_TIME = "DAIMON_THE_WHITE_EYED_RESPAWN_TIME";
	private static final int MIN_LEVEL = 73;
	
	public Q00604_DaimonTheWhiteEyedPart2()
	{
		super(604);
		addStartNpc(EYE_OF_ARGOS);
		addTalkId(EYE_OF_ARGOS, DAIMONS_ALTAR);
		addSpawnId(DAIMON_THE_WHITE_EYED);
		addKillId(DAIMON_THE_WHITE_EYED);
		registerQuestItems(SUMMON_CRYSTAL, ESSENCE_OF_DAIMON);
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
			case "31683-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !hasQuestItems(player, UNFINISHED_SUMMON_CRYSTAL))
				{
					break;
				}
				
				takeItems(player, UNFINISHED_SUMMON_CRYSTAL, 1);
				qs.startQuest();
				qs.setMemoState(11);
				giveItems(player, SUMMON_CRYSTAL, 1);
				htmltext = event;
				break;
			}
			case "31683-07.html":
			{
				if (!qs.isStarted() || !hasQuestItems(player, ESSENCE_OF_DAIMON))
				{
					htmltext = "31683-08.html";
					break;
				}
				
				final int reward;
				final int random = getRandom(1000);
				takeItems(player, ESSENCE_OF_DAIMON, -1);
				if (random < 167)
				{
					reward = DYE_I2M2_C;
				}
				else if (random < 334)
				{
					reward = DYE_I2W2_C;
				}
				else if (random < 501)
				{
					reward = DYE_M2I2_C;
				}
				else if (random < 668)
				{
					reward = DYE_M2W2_C;
				}
				else if (random < 835)
				{
					reward = DYE_W2I2_C;
				}
				else
				{
					reward = DYE_W2M2_C;
				}
				
				rewardItems(player, reward, 5);
				qs.exitQuest(true, true);
				htmltext = event;
				break;
			}
			case "31541-02.html":
			{
				if (!qs.isMemoState(11))
				{
					break;
				}
				
				if (!hasQuestItems(player, SUMMON_CRYSTAL))
				{
					htmltext = "31541-04.html";
					break;
				}
				
				if (isDaimonSpawned())
				{
					htmltext = "31541-03.html";
					break;
				}
				
				takeItems(player, SUMMON_CRYSTAL, -1);
				addSpawn(DAIMON_THE_WHITE_EYED, DAIMON_THE_WHITE_EYED_LOC);
				qs.setMemoState(21);
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ("DESPAWN".equals(event))
		{
			if (isDaimonSpawned())
			{
				npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getTemplate().getDisplayId(), NpcStringId.CAN_LIGHT_EXIST_WITHOUT_DARKNESS));
				npc.deleteMe();
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			if (player.getLevel() < MIN_LEVEL)
			{
				htmltext = "31683-01.htm";
			}
			else if (!hasQuestItems(player, UNFINISHED_SUMMON_CRYSTAL))
			{
				htmltext = "31683-02.htm";
			}
			else
			{
				htmltext = "31683-03.htm";
			}
		}
		else if (qs.isStarted())
		{
			if (npc.getId() == EYE_OF_ARGOS)
			{
				if (qs.isMemoState(11))
				{
					htmltext = "31683-05.html";
				}
				else if ((qs.getMemoState() >= 22) && hasQuestItems(player, ESSENCE_OF_DAIMON))
				{
					htmltext = "31683-06.html";
				}
				else
				{
					htmltext = "31683-09.html";
				}
			}
			else // DAIMONS_ALTAR
			{
				if (qs.isMemoState(11))
				{
					if (isDaimonSpawned())
					{
						htmltext = "31541-05.html";
					}
					else if (hasQuestItems(player, SUMMON_CRYSTAL))
					{
						htmltext = "31541-01.html";
					}
					else
					{
						htmltext = "31541-04.html";
					}
				}
				else if (qs.isMemoState(21))
				{
					// The crystal was already spent, so retail re-summons free of charge.
					if (isDaimonSpawned())
					{
						htmltext = "31541-03.html";
					}
					else
					{
						addSpawn(DAIMON_THE_WHITE_EYED, DAIMON_THE_WHITE_EYED_LOC);
						htmltext = "31541-02.html";
					}
				}
				else if (qs.getMemoState() >= 22)
				{
					htmltext = "31541-05.html";
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("DESPAWN", 1200000, npc);
		npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getTemplate().getDisplayId(), NpcStringId.WHO_IS_CALLING_ME));
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		executeForEachPlayer(killer, npc, isSummon, true, false);
		
		GlobalVariablesManager.getInstance().set(DAIMON_THE_WHITE_EYED_RESPAWN_TIME, System.currentTimeMillis() + getRandom((int) (43200000 * NpcConfig.RAID_MIN_RESPAWN_MULTIPLIER), (int) (129600000 * NpcConfig.RAID_MAX_RESPAWN_MULTIPLIER)));
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return;
		}
		
		final int memoState = qs.getMemoState();
		if ((memoState >= 11) && (memoState <= 21) && LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, false))
		{
			qs.setCond(3, true);
			qs.setMemoState(22);
			giveItems(player, ESSENCE_OF_DAIMON, 1);
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	private static boolean isDaimonSpawned()
	{
		if (System.currentTimeMillis() <= GlobalVariablesManager.getInstance().getLong(DAIMON_THE_WHITE_EYED_RESPAWN_TIME, 0))
		{
			return true;
		}
		
		for (WorldObject object : World.getVisibleObjects())
		{
			if (object.getId() == DAIMON_THE_WHITE_EYED)
			{
				return true;
			}
		}
		
		return false;
	}
}
