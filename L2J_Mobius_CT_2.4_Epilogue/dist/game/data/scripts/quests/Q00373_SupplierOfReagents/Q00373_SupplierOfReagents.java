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
package quests.Q00373_SupplierOfReagents;

import java.util.HashMap;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00235_MimirsElixir.Q00235_MimirsElixir;

/**
 * Supplier of Reagents (373)
 * @author Joxit, Mobius
 */
public class Q00373_SupplierOfReagents extends Quest
{
	// NPCs
	private static final int WESLEY = 30166;
	private static final int ALCHEMIST_MIXING_URN = 31149;
	
	// Mobs
	private static final int HALLATE_MAID = 20822;
	private static final int HALLATE_GUARDIAN = 21061;
	private static final int HAMES_ORC_SHAMAN = 21115;
	private static final int LAVA_WYRM = 21111;
	private static final int CRENDION = 20813;
	private static final int PLATINUM_TRIBE_SHAMAN = 20828;
	private static final int PLATINUM_GUARDIAN_SHAMAN = 21066;
	
	// Items
	private static final int REAGENT_POUNCH1 = 6007;
	private static final int REAGENT_POUNCH2 = 6008;
	private static final int REAGENT_POUNCH3 = 6009;
	private static final int REAGENT_BOX = 6010;
	private static final int WYRM_BLOOD = 6011;
	private static final int LAVA_STONE = 6012;
	private static final int MOONSTONE_SHARD = 6013;
	private static final int ROTTEN_BONE = 6014;
	private static final int DEMONS_BLOOD = 6015;
	private static final int INFERNIUM_ORE = 6016;
	private static final int BLOOD_ROOT = 6017;
	private static final int VOLCANIC_ASH = 6018;
	private static final int QUICKSILVER = 6019;
	private static final int SULFUR = 6020;
	private static final int DRACOPLASM = 6021;
	private static final int MAGMA_DUST = 6022;
	private static final int MOON_DUST = 6023;
	private static final int NECROPLASM = 6024;
	private static final int DEMONPLASM = 6025;
	private static final int INFERNO_DUST = 6026;
	private static final int DRACONIC_ESSENCE = 6027;
	private static final int FIRE_ESSENCE = 6028;
	private static final int LUNARGENT = 6029;
	private static final int MIDNIGHT_OIL = 6030;
	private static final int DEMONIC_ESSENCE = 6031;
	private static final int ABYSS_OIL = 6032;
	private static final int HELLFIRE_OIL = 6033;
	private static final int NIGHTMARE_OIL = 6034;
	private static final int PURE_SILVER = 6320;
	private static final int MIXING_MANUAL = 6317;
	private static final int WESLEYS_MIXING_STONE = 5904;
	
	// Misc
	private static final int MIN_LEVEL = 57;
	private static final HashMap<String, Integer> HTML_TO_MEMO_STATE = new HashMap<>(20);
	private static final HashMap<Integer, ItemHolder> MEMO_STATE_TO_ITEM = new HashMap<>(20);
	private static final HashMap<Integer, Entry> MEMO_STATE_TO_REWARD = new HashMap<>(15);
	static
	{
		// List of ingredients to mix
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_03.html", 11);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_04.html", 12);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_05.html", 13);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_06.html", 14);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_07.html", 15);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_08.html", 16);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_09.html", 17);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_10.html", 18);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_11.html", 19);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_12.html", 20);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_13.html", 21);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_14.html", 22);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_15.html", 23);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_16.html", 24);
		MEMO_STATE_TO_ITEM.put(11, new ItemHolder(WYRM_BLOOD, 10));
		MEMO_STATE_TO_ITEM.put(12, new ItemHolder(LAVA_STONE, 10));
		MEMO_STATE_TO_ITEM.put(13, new ItemHolder(MOONSTONE_SHARD, 10));
		MEMO_STATE_TO_ITEM.put(14, new ItemHolder(ROTTEN_BONE, 10));
		MEMO_STATE_TO_ITEM.put(15, new ItemHolder(DEMONS_BLOOD, 10));
		MEMO_STATE_TO_ITEM.put(16, new ItemHolder(INFERNIUM_ORE, 10));
		MEMO_STATE_TO_ITEM.put(17, new ItemHolder(DRACOPLASM, 10));
		MEMO_STATE_TO_ITEM.put(18, new ItemHolder(MAGMA_DUST, 10));
		MEMO_STATE_TO_ITEM.put(19, new ItemHolder(MOON_DUST, 10));
		MEMO_STATE_TO_ITEM.put(20, new ItemHolder(NECROPLASM, 10));
		MEMO_STATE_TO_ITEM.put(21, new ItemHolder(DEMONPLASM, 10));
		MEMO_STATE_TO_ITEM.put(22, new ItemHolder(INFERNO_DUST, 10));
		MEMO_STATE_TO_ITEM.put(23, new ItemHolder(FIRE_ESSENCE, 1));
		MEMO_STATE_TO_ITEM.put(24, new ItemHolder(LUNARGENT, 1));
		
		// List of catalysts to mix
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_19.html", 1100);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_20.html", 1200);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_21.html", 1300);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_22.html", 1400);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_23.html", 1500);
		HTML_TO_MEMO_STATE.put("alchemical_mixing_jar_q0373_24.html", 1600);
		MEMO_STATE_TO_ITEM.put(1100, new ItemHolder(BLOOD_ROOT, 1));
		MEMO_STATE_TO_ITEM.put(1200, new ItemHolder(VOLCANIC_ASH, 1));
		MEMO_STATE_TO_ITEM.put(1300, new ItemHolder(QUICKSILVER, 1));
		MEMO_STATE_TO_ITEM.put(1400, new ItemHolder(SULFUR, 1));
		MEMO_STATE_TO_ITEM.put(1500, new ItemHolder(DEMONIC_ESSENCE, 1));
		MEMO_STATE_TO_ITEM.put(1600, new ItemHolder(MIDNIGHT_OIL, 1));
		
		// The reward is the sum of ingredient and catalyst
		MEMO_STATE_TO_REWARD.put(1111, new Entry(DRACOPLASM, "alchemical_mixing_jar_q0373_30.html"));
		MEMO_STATE_TO_REWARD.put(1212, new Entry(MAGMA_DUST, "alchemical_mixing_jar_q0373_31.html"));
		MEMO_STATE_TO_REWARD.put(1213, new Entry(MOON_DUST, "alchemical_mixing_jar_q0373_32.html"));
		MEMO_STATE_TO_REWARD.put(1114, new Entry(NECROPLASM, "alchemical_mixing_jar_q0373_33.html"));
		MEMO_STATE_TO_REWARD.put(1115, new Entry(DEMONPLASM, "alchemical_mixing_jar_q0373_34.html"));
		MEMO_STATE_TO_REWARD.put(1216, new Entry(INFERNO_DUST, "alchemical_mixing_jar_q0373_35.html"));
		MEMO_STATE_TO_REWARD.put(1317, new Entry(DRACONIC_ESSENCE, "alchemical_mixing_jar_q0373_36.html"));
		MEMO_STATE_TO_REWARD.put(1418, new Entry(FIRE_ESSENCE, "alchemical_mixing_jar_q0373_37.html"));
		MEMO_STATE_TO_REWARD.put(1319, new Entry(LUNARGENT, "alchemical_mixing_jar_q0373_38.html"));
		MEMO_STATE_TO_REWARD.put(1320, new Entry(MIDNIGHT_OIL, "alchemical_mixing_jar_q0373_39.html"));
		MEMO_STATE_TO_REWARD.put(1421, new Entry(DEMONIC_ESSENCE, "alchemical_mixing_jar_q0373_40.html"));
		MEMO_STATE_TO_REWARD.put(1422, new Entry(ABYSS_OIL, "alchemical_mixing_jar_q0373_41.html"));
		MEMO_STATE_TO_REWARD.put(1523, new Entry(HELLFIRE_OIL, "alchemical_mixing_jar_q0373_42.html"));
		MEMO_STATE_TO_REWARD.put(1624, new Entry(NIGHTMARE_OIL, "alchemical_mixing_jar_q0373_43.html"));
		MEMO_STATE_TO_REWARD.put(1324, new Entry(PURE_SILVER, "alchemical_mixing_jar_q0373_46.html"));
	}
	
	public Q00373_SupplierOfReagents()
	{
		super(373, "Supplier of Reagents");
		addStartNpc(WESLEY);
		addKillId(HALLATE_GUARDIAN, HALLATE_MAID, HAMES_ORC_SHAMAN, LAVA_WYRM, CRENDION, PLATINUM_GUARDIAN_SHAMAN, PLATINUM_TRIBE_SHAMAN);
		addTalkId(WESLEY, ALCHEMIST_MIXING_URN);
		registerQuestItems(WESLEYS_MIXING_STONE, MIXING_MANUAL);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		String htmltext = null;
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			case "bandor_q0373_03.htm":
			case "bandor_q0373_08.html":
			case "bandor_q0373_04a.html":
			case "bandor_q0373_04b.html":
			case "bandor_q0373_04c.html":
			case "bandor_q0373_04d.html":
			case "alchemical_mixing_jar_q0373_18.html":
			{
				htmltext = event;
				break;
			}
			case "bandor_q0373_04.html":
			{
				if ((player.getLevel() >= MIN_LEVEL) && qs.isCreated())
				{
					giveItems(player, WESLEYS_MIXING_STONE, 1);
					giveItems(player, MIXING_MANUAL, 1);
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "bandor_q0373_09.html":
			{
				qs.exitQuest(true, true);
				htmltext = event;
				break;
			}
			case "alchemical_mixing_jar_q0373_02.html":
			{
				qs.setMemoState(0);
				qs.setMemoStateEx(1, 0);
				htmltext = event;
				break;
			}
			case "alchemical_mixing_jar_q0373_03.html":
			case "alchemical_mixing_jar_q0373_04.html":
			case "alchemical_mixing_jar_q0373_05.html":
			case "alchemical_mixing_jar_q0373_06.html":
			case "alchemical_mixing_jar_q0373_07.html":
			case "alchemical_mixing_jar_q0373_08.html":
			case "alchemical_mixing_jar_q0373_09.html":
			case "alchemical_mixing_jar_q0373_10.html":
			case "alchemical_mixing_jar_q0373_11.html":
			case "alchemical_mixing_jar_q0373_12.html":
			case "alchemical_mixing_jar_q0373_13.html":
			case "alchemical_mixing_jar_q0373_14.html":
			case "alchemical_mixing_jar_q0373_15.html":
			case "alchemical_mixing_jar_q0373_16.html":
			case "alchemical_mixing_jar_q0373_19.html":
			case "alchemical_mixing_jar_q0373_20.html":
			case "alchemical_mixing_jar_q0373_21.html":
			case "alchemical_mixing_jar_q0373_22.html":
			case "alchemical_mixing_jar_q0373_23.html":
			case "alchemical_mixing_jar_q0373_24.html":
			{
				final Integer memoState = HTML_TO_MEMO_STATE.get(event);
				if (hasItem(player, MEMO_STATE_TO_ITEM.get(memoState)))
				{
					// If the player has the chosen item (ingredient or catalyst), we save it (for the catalyst or the reward)
					qs.setMemoState(qs.getMemoState() + memoState);
					htmltext = event;
					playSound(player, QuestSound.SKILLSOUND_LIQUID_MIX);
				}
				else
				{
					// If the player has not the chosen catalyst, we take the ingredient previously saved (if not null)
					takeItem(player, MEMO_STATE_TO_ITEM.get(qs.getMemoState()));
					if (event.equals("alchemical_mixing_jar_q0373_19.html"))
					{
						htmltext = "alchemical_mixing_jar_q0373_25.html";
					}
					else
					{
						htmltext = "alchemical_mixing_jar_q0373_17.html";
					}
				}
				break;
			}
			case "alchemical_mixing_jar_q0373_26.html":
			{
				if (qs.isMemoState(1324))
				{
					htmltext = "alchemical_mixing_jar_q0373_26a.html";
				}
				else
				{
					htmltext = event;
				}
				break;
			}
			case "alchemical_mixing_jar_q0373_27.html":
			{
				qs.setMemoStateEx(1, 1); // Temperature Salamander
				htmltext = event;
				break;
			}
			case "alchemical_mixing_jar_q0373_28a.html":
			{
				if (getRandom(100) < 33)
				{
					qs.setMemoStateEx(1, 3); // Temperature Ifrit
				}
				else
				{
					qs.setMemoStateEx(1, 0);
				}
				
				htmltext = event;
				break;
			}
			case "alchemical_mixing_jar_q0373_29a.html":
			{
				if (getRandom(100) < 20)
				{
					qs.setMemoStateEx(1, 5); // Temperature Phoenix
				}
				else
				{
					qs.setMemoStateEx(1, 0);
				}
				
				htmltext = event;
				break;
			}
			case "mixitems":
			{
				final int memoState = qs.getMemoState();
				final ItemHolder item1 = MEMO_STATE_TO_ITEM.get(memoState % 100);
				final ItemHolder item2 = MEMO_STATE_TO_ITEM.get((memoState / 100) * 100);
				final Entry reward = MEMO_STATE_TO_REWARD.get(memoState);
				final QuestState q235 = player.getQuestState(Q00235_MimirsElixir.class.getSimpleName());
				if ((reward == null) || qs.isMemoStateEx(1, 0))
				{
					takeItem(player, item1);
					takeItem(player, item2);
					htmltext = (reward == null) ? "alchemical_mixing_jar_q0373_44.html" : "alchemical_mixing_jar_q0373_45.html";
					playSound(player, QuestSound.SKILLSOUND_LIQUID_FAIL);
				}
				else if ((memoState != 1324) || ((memoState == 1324) && (q235 != null) && q235.isStarted() && !hasQuestItems(player, reward.getItem())))
				{
					if ((item1 != null) && (item2 != null) && hasItem(player, item1) && hasItem(player, item2))
					{
						takeItem(player, item1);
						takeItem(player, item2);
						giveItems(player, reward.getItem(), (memoState == 1324) ? 1 : qs.getMemoStateEx(1));
						qs.setMemoState(0);
						qs.setMemoStateEx(1, 0);
						htmltext = reward.getHtml();
						playSound(player, QuestSound.SKILLSOUND_LIQUID_SUCCESS);
					}
					else
					{
						htmltext = "alchemical_mixing_jar_q0373_44.html";
						playSound(player, QuestSound.SKILLSOUND_LIQUID_FAIL);
					}
				}
				else
				{
					htmltext = "alchemical_mixing_jar_q0373_44.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		String htmltext = getNoQuestMsg(talker);
		if (qs.isCreated())
		{
			if (talker.getLevel() < MIN_LEVEL)
			{
				htmltext = "bandor_q0373_01.html";
			}
			else
			{
				htmltext = "bandor_q0373_02.htm";
			}
		}
		else if (qs.isStarted())
		{
			if (npc.getId() == WESLEY)
			{
				htmltext = "bandor_q0373_05.html";
			}
			else
			{
				htmltext = "alchemical_mixing_jar_q0373_01.html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(killer, -1, 3, npc);
		if (qs != null)
		{
			switch (npc.getId())
			{
				case HALLATE_GUARDIAN:
				{
					final int chance = getRandom(1000);
					if (chance < 766)
					{
						giveItemRandomly(qs.getPlayer(), npc, DEMONS_BLOOD, 3, 0, 1, true);
					}
					else if (chance < 876)
					{
						giveItemRandomly(qs.getPlayer(), npc, MOONSTONE_SHARD, 1, 0, 1, true);
					}
					break;
				}
				case HALLATE_MAID:
				{
					final int chance = getRandom(100);
					if (chance < 45)
					{
						giveItemRandomly(qs.getPlayer(), npc, REAGENT_POUNCH1, 1, 0, 1, true);
					}
					else if (chance < 65)
					{
						giveItemRandomly(qs.getPlayer(), npc, VOLCANIC_ASH, 1, 0, 1, true);
					}
					break;
				}
				case HAMES_ORC_SHAMAN:
				{
					if (getRandom(1000) < 616)
					{
						giveItemRandomly(qs.getPlayer(), npc, REAGENT_POUNCH3, 1, 0, 1, true);
					}
					break;
				}
				case LAVA_WYRM:
				{
					final int chance = getRandom(1000);
					if (chance < 666)
					{
						giveItemRandomly(qs.getPlayer(), npc, WYRM_BLOOD, 1, 0, 1, true);
					}
					else if (chance < 989)
					{
						giveItemRandomly(qs.getPlayer(), npc, LAVA_STONE, 1, 0, 1, true);
					}
					break;
				}
				case CRENDION:
				{
					if (getRandom(1000) < 618)
					{
						giveItemRandomly(qs.getPlayer(), npc, ROTTEN_BONE, 1, 0, 1, true);
					}
					else
					{
						giveItemRandomly(qs.getPlayer(), npc, QUICKSILVER, 1, 0, 1, true);
					}
					break;
				}
				case PLATINUM_GUARDIAN_SHAMAN:
				{
					if (getRandom(1000) < 444)
					{
						giveItemRandomly(qs.getPlayer(), npc, REAGENT_BOX, 1, 0, 1, true);
					}
					break;
				}
				case PLATINUM_TRIBE_SHAMAN:
				{
					if (getRandom(1000) < 658)
					{
						giveItemRandomly(qs.getPlayer(), npc, REAGENT_POUNCH2, 1, 0, 1, true);
					}
					else
					{
						giveItemRandomly(qs.getPlayer(), npc, QUICKSILVER, 2, 0, 1, true);
					}
					break;
				}
			}
		}
	}
	
	private static class Entry
	{
		private final int item;
		private final String html;
		
		public Entry(int item, String html)
		{
			this.item = item;
			this.html = html;
		}
		
		public int getItem()
		{
			return item;
		}
		
		public String getHtml()
		{
			return html;
		}
	}
}
