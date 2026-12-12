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
package quests.Q00287_FiguringItOut;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00250_WatchWhatYouEat.Q00250_WatchWhatYouEat;

/**
 * Figuring It Out! (287)
 * @author malyelfik, Mobius
 */
public class Q00287_FiguringItOut extends Quest
{
	// NPCs
	private static final int LAKI = 32742;
	
	// Three of them hand over a vial outright before the roll for a second one.
	private static final Map<Integer, VialDrop> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(22768, new VialDrop(0, 509)); // Tanta Lizardman Scout
		MONSTERS.put(22769, new VialDrop(0, 689)); // Tanta Lizardman Warrior
		MONSTERS.put(22770, new VialDrop(1, 123)); // Tanta Lizardman Soldier
		MONSTERS.put(22771, new VialDrop(1, 159)); // Tanta Lizardman Berserker
		MONSTERS.put(22772, new VialDrop(0, 739)); // Tanta Lizardman Archer
		MONSTERS.put(22773, new VialDrop(0, 737)); // Tanta Lizardman Magician
		MONSTERS.put(22774, new VialDrop(1, 261)); // Tanta Lizardman Summoner
	}
	
	// Items
	private static final int VIAL_OF_TANTA_BLOOD = 15499;
	
	// Rewards
	// Retail rolls one bucket in ten, then splits four of those buckets again, so the whole table lands on hundredths.
	private static final MoiraiReward[] MOIRAI =
	{
		new MoiraiReward(10, new ItemHolder(15776, 1)),
		new MoiraiReward(20, new ItemHolder(15779, 1)),
		new MoiraiReward(30, new ItemHolder(15782, 1)),
		new MoiraiReward(35, new ItemHolder(15785, 1)),
		new MoiraiReward(40, new ItemHolder(15788, 1)),
		new MoiraiReward(44, new ItemHolder(15812, 1)),
		new MoiraiReward(48, new ItemHolder(15813, 1)),
		new MoiraiReward(50, new ItemHolder(15814, 1)),
		new MoiraiReward(60, new ItemHolder(15646, 5)),
		new MoiraiReward(70, new ItemHolder(15649, 5)),
		new MoiraiReward(80, new ItemHolder(15652, 5)),
		new MoiraiReward(85, new ItemHolder(15655, 5)),
		new MoiraiReward(90, new ItemHolder(15658, 5)),
		new MoiraiReward(94, new ItemHolder(15772, 1)),
		new MoiraiReward(97, new ItemHolder(15773, 1)),
		new MoiraiReward(100, new ItemHolder(15774, 1))
	};
	
	private static final ItemHolder[] ICARUS =
	{
		new ItemHolder(10381, 1),
		new ItemHolder(10405, 1),
		new ItemHolder(10405, 4),
		new ItemHolder(10405, 4),
		new ItemHolder(10405, 6)
	};
	
	// Misc
	private static final int MIN_LEVEL = 82;
	private static final int MOIRAI_PRICE = 100;
	private static final int ICARUS_PRICE = 500;
	
	public Q00287_FiguringItOut()
	{
		super(287);
		addStartNpc(LAKI);
		addTalkId(LAKI);
		addKillId(MONSTERS.keySet());
		registerQuestItems(VIAL_OF_TANTA_BLOOD);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "32742-02.htm":
			{
				if (!qs.isCreated() || !canStart(player))
				{
					break;
				}
				
				return event;
			}
			case "32742-03.htm":
			{
				if (!qs.isCreated() || !canStart(player))
				{
					break;
				}
				
				qs.startQuest();
				return event;
			}
			case "Icarus":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				if (getQuestItemsCount(player, VIAL_OF_TANTA_BLOOD) < ICARUS_PRICE)
				{
					return "32742-07.html";
				}
				
				giveItems(player, getRandomEntry(ICARUS));
				takeItems(player, VIAL_OF_TANTA_BLOOD, ICARUS_PRICE);
				playSound(player, QuestSound.ITEMSOUND_QUEST_FINISH);
				return "32742-06.html";
			}
			case "Moirai":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				if (getQuestItemsCount(player, VIAL_OF_TANTA_BLOOD) < MOIRAI_PRICE)
				{
					return "32742-09.html";
				}
				
				final int roll = getRandom(100);
				int index = 0;
				while (roll >= MOIRAI[index].getRollCeiling())
				{
					index++;
				}
				
				giveItems(player, MOIRAI[index].getItem());
				takeItems(player, VIAL_OF_TANTA_BLOOD, MOIRAI_PRICE);
				playSound(player, QuestSound.ITEMSOUND_QUEST_FINISH);
				return "32742-08.html";
			}
			case "32742-10.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				return event;
			}
			case "32742-11.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				if (hasQuestItems(player, VIAL_OF_TANTA_BLOOD))
				{
					return event;
				}
				
				qs.exitQuest(true, true);
				return "32742-12.html";
			}
			case "32742-13.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				qs.exitQuest(true, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return canStart(player) ? "32742-01.htm" : "32742-14.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		return (getQuestItemsCount(player, VIAL_OF_TANTA_BLOOD) < MOIRAI_PRICE) ? "32742-04.html" : "32742-05.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail registers the killer twice at the top of MY_DYING plus once in the party loop, then picks one within 1500.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		final VialDrop drop = MONSTERS.get(npc.getId());
		final Player member = qs.getPlayer();
		final int baseCount = drop.getBaseCount();
		if (baseCount > 0)
		{
			giveItems(member, VIAL_OF_TANTA_BLOOD, baseCount);
		}
		
		// Only the rolled vial carries the sound in retail, the outright one is silent.
		if (getRandom(1000) < drop.getRollCeiling())
		{
			giveItems(member, VIAL_OF_TANTA_BLOOD, 1);
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	private static boolean canStart(Player player)
	{
		if (player.getLevel() < MIN_LEVEL)
		{
			return false;
		}
		
		final QuestState prev = player.getQuestState(Q00250_WatchWhatYouEat.class.getSimpleName());
		return (prev != null) && prev.isCompleted();
	}
	
	private static class VialDrop
	{
		private final int _baseCount;
		private final int _rollCeiling;
		
		public VialDrop(int baseCount, int rollCeiling)
		{
			_baseCount = baseCount;
			_rollCeiling = rollCeiling;
		}
		
		public int getBaseCount()
		{
			return _baseCount;
		}
		
		public int getRollCeiling()
		{
			return _rollCeiling;
		}
	}
	
	private static class MoiraiReward
	{
		private final int _rollCeiling;
		private final ItemHolder _item;
		
		public MoiraiReward(int rollCeiling, ItemHolder item)
		{
			_rollCeiling = rollCeiling;
			_item = item;
		}
		
		public int getRollCeiling()
		{
			return _rollCeiling;
		}
		
		public ItemHolder getItem()
		{
			return _item;
		}
	}
}
