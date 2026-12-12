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
package quests.Q00416_PathOfTheOrcShaman;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.item.holders.ItemChanceHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Path of the Orc Shaman (416)
 * @author Adry_85, Mobius
 */
public class Q00416_PathOfTheOrcShaman extends Quest
{
	// NPCs
	private static final int UMOS = 30502;
	private static final int TATARU_ZU_HESTUI = 30585;
	private static final int HESTUI_TOTEM_SPIRIT = 30592;
	private static final int DUDA_MARA_TOTEM_SPIRIT = 30593;
	private static final int MOIRA = 31979;
	private static final int TOTEM_SPIRIT_OF_GANDI = 32057;
	private static final int DEAD_LEOPARDS_CARCASS = 32090;
	
	// Items
	private static final int FIRE_CHARM = 1616;
	private static final int KASHA_BEAR_PELT = 1617;
	private static final int KASHA_BLADE_SPIDER_HUSK = 1618;
	private static final int FIRST_FIERY_EGG = 1619;
	private static final int HESTUI_MASK = 1620;
	private static final int SECOND_FIERY_EGG = 1621;
	private static final int TOTEM_SPIRIT_CLAW = 1622;
	private static final int TATARUS_LETTER = 1623;
	private static final int FLAME_CHARM = 1624;
	private static final int GRIZZLY_BLOOD = 1625;
	private static final int BLOOD_CAULDRON = 1626;
	private static final int SPIRIT_NET = 1627;
	private static final int BOUND_DURKA_SPIRIT = 1628;
	private static final int DURKA_PARASITE = 1629;
	private static final int TOTEM_SPIRIT_BLOOD = 1630;
	private static final int MASK_OF_MEDIUM = 1631;
	
	// Quest Monsters
	private static final int DURKA_SPIRIT = 27056;
	private static final int BLACK_LEOPARD = 27319;
	
	// Misc
	private static final int MIN_LEVEL = 18;
	
	// Mobs
	private static final Map<Integer, ItemChanceHolder> MOBS = new HashMap<>();
	static
	{
		MOBS.put(20415, new ItemChanceHolder(FIRST_FIERY_EGG, 1, 1)); // scarlet_salamander
		MOBS.put(20478, new ItemChanceHolder(KASHA_BLADE_SPIDER_HUSK, 1, 1)); // kasha_blade_spider
		MOBS.put(20479, new ItemChanceHolder(KASHA_BEAR_PELT, 1, 1)); // kasha_bear
		MOBS.put(20335, new ItemChanceHolder(GRIZZLY_BLOOD, 1, 6)); // grizzly_bear
		MOBS.put(20038, new ItemChanceHolder(DURKA_PARASITE, 1, 9)); // poison_spider
		MOBS.put(20043, new ItemChanceHolder(DURKA_PARASITE, 1, 9)); // bind_poison_spider
		MOBS.put(27056, new ItemChanceHolder(DURKA_PARASITE, 1, 9)); // durka_spirit
	}
	
	public Q00416_PathOfTheOrcShaman()
	{
		super(416);
		addStartNpc(TATARU_ZU_HESTUI);
		addTalkId(TATARU_ZU_HESTUI, UMOS, MOIRA, DEAD_LEOPARDS_CARCASS, DUDA_MARA_TOTEM_SPIRIT, HESTUI_TOTEM_SPIRIT, TOTEM_SPIRIT_OF_GANDI);
		addKillId(MOBS.keySet());
		addKillId(BLACK_LEOPARD);
		addAttackId(MOBS.keySet());
		registerQuestItems(FIRE_CHARM, KASHA_BEAR_PELT, KASHA_BLADE_SPIDER_HUSK, FIRST_FIERY_EGG, HESTUI_MASK, SECOND_FIERY_EGG, TOTEM_SPIRIT_CLAW, TATARUS_LETTER, FLAME_CHARM, GRIZZLY_BLOOD, BLOOD_CAULDRON, SPIRIT_NET, BOUND_DURKA_SPIRIT, DURKA_PARASITE, TOTEM_SPIRIT_BLOOD);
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
			case "START":
			{
				if (player.getPlayerClass() != PlayerClass.ORC_MAGE)
				{
					if (player.getPlayerClass() == PlayerClass.ORC_SHAMAN)
					{
						htmltext = "tataru_zu_hestui_q0416_02a.htm";
					}
					else
					{
						htmltext = "tataru_zu_hestui_q0416_02.htm";
					}
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "tataru_zu_hestui_q0416_03.htm";
				}
				else if (hasQuestItems(player, MASK_OF_MEDIUM))
				{
					htmltext = "tataru_zu_hestui_q0416_04.htm";
				}
				else
				{
					htmltext = "tataru_zu_hestui_q0416_05.htm";
				}
				break;
			}
			case "tataru_zu_hestui_q0416_06.htm":
			{
				qs.startQuest();
				qs.setMemoState(1);
				giveItems(player, FIRE_CHARM, 1);
				htmltext = event;
				break;
			}
			case "tataru_zu_hestui_q0416_11a.html":
			{
				if (hasQuestItems(player, TOTEM_SPIRIT_CLAW))
				{
					htmltext = event;
				}
				break;
			}
			case "tataru_zu_hestui_q0416_11b.html":
			{
				if (hasQuestItems(player, TOTEM_SPIRIT_CLAW))
				{
					takeItems(player, TOTEM_SPIRIT_CLAW, -1);
					giveItems(player, TATARUS_LETTER, 1);
					qs.setCond(5, true);
					htmltext = event;
				}
				break;
			}
			case "tataru_zu_hestui_q0416_11c.html":
			{
				if (hasQuestItems(player, TOTEM_SPIRIT_CLAW))
				{
					takeItems(player, TOTEM_SPIRIT_CLAW, -1);
					qs.setCond(12, true);
					qs.setMemoState(100);
					htmltext = event;
				}
				break;
			}
			case "seer_umos_q0416_07.html":
			{
				if (hasQuestItems(player, TOTEM_SPIRIT_BLOOD))
				{
					takeItems(player, TOTEM_SPIRIT_BLOOD, -1);
					giveItems(player, MASK_OF_MEDIUM, 1);
					final int level = player.getLevel();
					if (level >= 20)
					{
						addExpAndSp(player, 320534, 22992);
					}
					else if (level >= 19)
					{
						addExpAndSp(player, 456128, 29690);
					}
					else
					{
						addExpAndSp(player, 591724, 36388);
					}
					
					giveAdena(player, 163800, true);
					qs.exitQuest(false, true);
					player.sendPacket(new SocialAction(player.getObjectId(), 3));
					htmltext = event;
				}
				break;
			}
			case "dead_leopard_q0416_03.html":
			{
				if (qs.isMemoState(106))
				{
					htmltext = event;
				}
				break;
			}
			case "dead_leopard_q0416_04.html":
			{
				if (qs.isMemoState(106))
				{
					qs.setMemoState(107);
					qs.setCond(18, true);
					htmltext = event;
				}
				break;
			}
			case "dudamara_totem_spirit_q0416_02.html":
			{
				if (hasQuestItems(player, BLOOD_CAULDRON))
				{
					htmltext = event;
				}
				break;
			}
			case "dudamara_totem_spirit_q0416_03.html":
			{
				if (hasQuestItems(player, BLOOD_CAULDRON))
				{
					takeItems(player, BLOOD_CAULDRON, -1);
					giveItems(player, SPIRIT_NET, 1);
					qs.setCond(9, true);
					htmltext = event;
				}
				break;
			}
			case "hestui_totem_spirit_q0416_02.html":
			{
				if (hasQuestItems(player, HESTUI_MASK, SECOND_FIERY_EGG))
				{
					htmltext = event;
				}
				break;
			}
			case "hestui_totem_spirit_q0416_03.html":
			{
				if (hasQuestItems(player, HESTUI_MASK, SECOND_FIERY_EGG))
				{
					takeItems(player, -1, HESTUI_MASK, SECOND_FIERY_EGG);
					giveItems(player, TOTEM_SPIRIT_CLAW, 1);
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "totem_spirit_gandi_q0416_02.html":
			{
				if (qs.isMemoState(101))
				{
					qs.setMemoState(102);
					qs.setCond(14, true);
					htmltext = event;
				}
				break;
			}
			case "totem_spirit_gandi_q0416_05.html":
			{
				if (qs.isMemoState(109))
				{
					qs.setMemoState(110);
					qs.setCond(21, true);
					htmltext = event;
				}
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
		if (qs.isCreated())
		{
			if (npc.getId() == TATARU_ZU_HESTUI)
			{
				htmltext = "tataru_zu_hestui_q0416_01.htm";
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case TATARU_ZU_HESTUI:
				{
					if (qs.isMemoState(1))
					{
						if (hasQuestItems(player, FIRE_CHARM))
						{
							if (getQuestItemsCount(player, KASHA_BEAR_PELT, KASHA_BLADE_SPIDER_HUSK, FIRST_FIERY_EGG) < 3)
							{
								htmltext = "tataru_zu_hestui_q0416_07.html";
							}
							else
							{
								takeItems(player, -1, FIRE_CHARM, KASHA_BEAR_PELT, KASHA_BLADE_SPIDER_HUSK, FIRST_FIERY_EGG);
								giveItems(player, HESTUI_MASK, 1);
								giveItems(player, SECOND_FIERY_EGG, 1);
								qs.setCond(3, true);
								htmltext = "tataru_zu_hestui_q0416_08.html";
							}
						}
						else if (hasQuestItems(player, HESTUI_MASK, SECOND_FIERY_EGG))
						{
							htmltext = "tataru_zu_hestui_q0416_09.html";
						}
						else if (hasQuestItems(player, TOTEM_SPIRIT_CLAW))
						{
							htmltext = "tataru_zu_hestui_q0416_10.html";
						}
						else if (hasQuestItems(player, TATARUS_LETTER))
						{
							htmltext = "tataru_zu_hestui_q0416_12.html";
						}
						else if (hasAtLeastOneQuestItem(player, GRIZZLY_BLOOD, FLAME_CHARM, BLOOD_CAULDRON, SPIRIT_NET, BOUND_DURKA_SPIRIT, TOTEM_SPIRIT_BLOOD))
						{
							htmltext = "tataru_zu_hestui_q0416_13.html";
						}
					}
					else if (qs.isMemoState(100))
					{
						htmltext = "tataru_zu_hestui_q0416_11c.html";
					}
					break;
				}
				case UMOS:
				{
					if (qs.isMemoState(1))
					{
						if (hasQuestItems(player, TATARUS_LETTER))
						{
							giveItems(player, FLAME_CHARM, 1);
							takeItems(player, TATARUS_LETTER, -1);
							qs.setCond(6, true);
							htmltext = "seer_umos_q0416_01.html";
						}
						else if (hasQuestItems(player, FLAME_CHARM))
						{
							if (getQuestItemsCount(player, GRIZZLY_BLOOD) < 3)
							{
								htmltext = "seer_umos_q0416_02.html";
							}
							else
							{
								takeItems(player, -1, FLAME_CHARM, GRIZZLY_BLOOD);
								giveItems(player, BLOOD_CAULDRON, 1);
								qs.setCond(8, true);
								htmltext = "seer_umos_q0416_03.html";
							}
						}
						else if (hasQuestItems(player, BLOOD_CAULDRON))
						{
							htmltext = "seer_umos_q0416_04.html";
						}
						else if (hasAtLeastOneQuestItem(player, BOUND_DURKA_SPIRIT, SPIRIT_NET))
						{
							htmltext = "seer_umos_q0416_05.html";
						}
						else if (hasQuestItems(player, TOTEM_SPIRIT_BLOOD))
						{
							htmltext = "seer_umos_q0416_06.html";
						}
					}
					break;
				}
				case MOIRA:
				{
					final int memoState = qs.getMemoState();
					if (memoState == 100)
					{
						qs.setMemoState(101);
						qs.setCond(13, true);
						htmltext = "seer_moirase_q0416_01.html";
					}
					else if ((memoState >= 101) && (memoState < 108))
					{
						htmltext = "seer_moirase_q0416_02.html";
					}
					else if (memoState == 110)
					{
						giveItems(player, MASK_OF_MEDIUM, 1);
						final int level = player.getLevel();
						if (level >= 20)
						{
							addExpAndSp(player, 160267, 11496);
						}
						else if (level >= 19)
						{
							addExpAndSp(player, 228064, 14845);
						}
						else
						{
							addExpAndSp(player, 295862, 18194);
						}
						
						giveAdena(player, 81900, true);
						qs.exitQuest(false, true);
						player.sendPacket(new SocialAction(player.getObjectId(), 3));
						htmltext = "seer_moirase_q0416_03.html";
					}
					break;
				}
				case DEAD_LEOPARDS_CARCASS:
				{
					switch (qs.getMemoState())
					{
						case 102:
						case 103:
						{
							htmltext = "dead_leopard_q0416_01a.html";
							break;
						}
						case 104:
						{
							qs.setMemoState(105);
							qs.setCond(16, true);
							htmltext = "dead_leopard_q0416_01.html";
							break;
						}
						case 105:
						{
							htmltext = "dead_leopard_q0416_01a.html";
							break;
						}
						case 106:
						{
							htmltext = "dead_leopard_q0416_02.html";
							break;
						}
						case 107:
						{
							htmltext = "dead_leopard_q0416_05.html";
							break;
						}
						case 108:
						{
							qs.setMemoState(109);
							qs.setCond(20, true);
							htmltext = "dead_leopard_q0416_06.html";
							break;
						}
					}
					break;
				}
				case DUDA_MARA_TOTEM_SPIRIT:
				{
					if (qs.isMemoState(1))
					{
						if (hasQuestItems(player, BLOOD_CAULDRON))
						{
							htmltext = "dudamara_totem_spirit_q0416_01.html";
						}
						else if (hasQuestItems(player, SPIRIT_NET) && !hasQuestItems(player, BOUND_DURKA_SPIRIT))
						{
							htmltext = "dudamara_totem_spirit_q0416_04.html";
						}
						else if (!hasQuestItems(player, SPIRIT_NET) && hasQuestItems(player, BOUND_DURKA_SPIRIT))
						{
							takeItems(player, BOUND_DURKA_SPIRIT, -1);
							giveItems(player, TOTEM_SPIRIT_BLOOD, 1);
							qs.setCond(11, true);
							htmltext = "dudamara_totem_spirit_q0416_05.html";
						}
						else if (hasQuestItems(player, TOTEM_SPIRIT_BLOOD))
						{
							htmltext = "dudamara_totem_spirit_q0416_06.html";
						}
					}
					break;
				}
				case HESTUI_TOTEM_SPIRIT:
				{
					if (qs.isMemoState(1))
					{
						if (hasQuestItems(player, HESTUI_MASK, SECOND_FIERY_EGG))
						{
							htmltext = "hestui_totem_spirit_q0416_01.html";
						}
						else if (hasQuestItems(player, TOTEM_SPIRIT_CLAW))
						{
							htmltext = "hestui_totem_spirit_q0416_04.html";
						}
						else if (hasAtLeastOneQuestItem(player, GRIZZLY_BLOOD, FLAME_CHARM, BLOOD_CAULDRON, SPIRIT_NET, BOUND_DURKA_SPIRIT, TOTEM_SPIRIT_BLOOD, TATARUS_LETTER))
						{
							htmltext = "hestui_totem_spirit_q0416_05.html";
						}
					}
					break;
				}
				case TOTEM_SPIRIT_OF_GANDI:
				{
					switch (qs.getMemoState())
					{
						case 101:
						{
							htmltext = "totem_spirit_gandi_q0416_01.html";
							break;
						}
						case 102:
						{
							htmltext = "totem_spirit_gandi_q0416_03.html";
							break;
						}
						case 109:
						{
							htmltext = "totem_spirit_gandi_q0416_04.html";
							break;
						}
					}
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		// Retail marks the first attacker and voids the drop once anyone else joins in.
		if (getQuestState(attacker, false) == null)
		{
			return;
		}
		
		switch (npc.getScriptValue())
		{
			case 0:
			{
				npc.setScriptValue(1);
				npc.getVariables().set("firstAttacker", attacker.getObjectId());
				break;
			}
			case 1:
			{
				if (npc.getVariables().getInt("firstAttacker") != attacker.getObjectId())
				{
					npc.setScriptValue(2);
				}
				break;
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		if (npc.getId() == BLACK_LEOPARD)
		{
			final QuestState qs = getRandomPartyMemberState(player, -1, 3, npc);
			if (qs == null)
			{
				return;
			}
			
			switch (qs.getMemoState())
			{
				case 102:
				{
					qs.setMemoState(103);
					break;
				}
				case 103:
				{
					qs.setMemoState(104);
					qs.setCond(15, true);
					if (getRandom(100) < 66)
					{
						npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.MY_DEAR_FRIEND_OF_S1_WHO_HAS_GONE_ON_AHEAD_OF_ME).addStringParameter(qs.getPlayer().getName()));
					}
					break;
				}
				case 105:
				{
					qs.setMemoState(106);
					qs.setCond(17, true);
					if (getRandom(100) < 66)
					{
						npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.LISTEN_TO_TEJAKAR_GANDI_YOUNG_OROKA_THE_SPIRIT_OF_THE_SLAIN_LEOPARD_IS_CALLING_YOU_S1).addStringParameter(qs.getPlayer().getName()));
					}
					break;
				}
				case 107:
				{
					qs.setMemoState(108);
					qs.setCond(19, true);
					break;
				}
			}
			return;
		}
		
		// Retail hands these drops to the tagged first attacker, never to a drawn party member.
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !npc.isScriptValue(1) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, true))
		{
			return;
		}
		
		final int npcId = npc.getId();
		final ItemChanceHolder item = MOBS.get(npcId);
		if (item.getCount() != qs.getCond())
		{
			return;
		}
		
		if (qs.isCond(1) && hasQuestItems(player, FIRE_CHARM))
		{
			if (giveItemRandomly(player, npc, item.getId(), 1, 1, item.getChance(), true) //
				&& hasQuestItems(player, FIRST_FIERY_EGG, KASHA_BLADE_SPIDER_HUSK, KASHA_BEAR_PELT))
			{
				qs.setCond(2, true);
			}
		}
		else if (qs.isCond(6) && hasQuestItems(player, FLAME_CHARM))
		{
			if (giveItemRandomly(player, npc, item.getId(), 1, 3, item.getChance(), true))
			{
				qs.setCond(7);
			}
		}
		else if (qs.isCond(9) && hasQuestItems(player, SPIRIT_NET) //
			&& !hasQuestItems(player, BOUND_DURKA_SPIRIT) //
			&& (getQuestItemsCount(player, DURKA_PARASITE) <= 8))
		{
			if ((npcId == 20038) || (npcId == 20043))
			{
				final int random = getRandom(10);
				final long itemCount = getQuestItemsCount(player, DURKA_PARASITE);
				if (((itemCount == 5) && (random < 1)) //
					|| ((itemCount == 6) && (random < 2)) //
					|| ((itemCount == 7) && (random < 2)) //
					|| (itemCount >= 8))
				{
					takeItems(player, DURKA_PARASITE, -1);
					addSpawn(DURKA_SPIRIT, npc.getX(), npc.getY(), npc.getZ(), 0, true, 0, false);
					playSound(player, QuestSound.ITEMSOUND_QUEST_BEFORE_BATTLE);
				}
				else
				{
					giveItems(player, DURKA_PARASITE, 1);
					playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
			}
			else
			{
				giveItems(player, BOUND_DURKA_SPIRIT, 1);
				takeItems(player, -1, DURKA_PARASITE, SPIRIT_NET);
				qs.setCond(10, true);
			}
		}
	}
}
