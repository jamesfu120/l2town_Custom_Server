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
package quests.Q00104_SpiritOfMirrors;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Spirit of Mirrors (104)
 * @author Mobius
 */
public class Q00104_SpiritOfMirrors extends Quest
{
	// NPCs
	private static final int GALLINT = 30017;
	private static final int ARNOLD = 30041;
	private static final int JOHNSTONE = 30043;
	private static final int KENYOS = 30045;
	
	// Monsters
	private static final int SPIRIT_OF_MIRRORS_1 = 27003;
	private static final int SPIRIT_OF_MIRRORS_2 = 27004;
	private static final int SPIRIT_OF_MIRRORS_3 = 27005;
	
	// Items
	private static final int GALLINS_OAK_WAND = 748;
	private static final int WAND_SPIRITBOUND_1 = 1135;
	private static final int WAND_SPIRITBOUND_2 = 1136;
	private static final int WAND_SPIRITBOUND_3 = 1137;
	
	// Reward
	private static final int WAND_OF_ADEPT = 747;
	
	// Misc
	private static final int MIN_LEVEL = 10;
	
	public Q00104_SpiritOfMirrors()
	{
		super(104, "Spirit of Mirrors");
		registerQuestItems(GALLINS_OAK_WAND, WAND_SPIRITBOUND_1, WAND_SPIRITBOUND_2, WAND_SPIRITBOUND_3);
		addStartNpc(GALLINT);
		addTalkId(GALLINT, ARNOLD, JOHNSTONE, KENYOS);
		addKillId(SPIRIT_OF_MIRRORS_1, SPIRIT_OF_MIRRORS_2, SPIRIT_OF_MIRRORS_3);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !event.equals("30017-03.htm"))
		{
			return null;
		}
		
		if (!qs.isCreated() || (player.getRace() != Race.HUMAN) || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		qs.startQuest();
		giveItems(player, GALLINS_OAK_WAND, 3);
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (player.getRace() != Race.HUMAN)
				{
					htmltext = "30017-00.htm";
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "30017-01.htm";
				}
				else
				{
					htmltext = "30017-02.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case GALLINT:
					{
						if (hasQuestItems(player, WAND_SPIRITBOUND_1, WAND_SPIRITBOUND_2, WAND_SPIRITBOUND_3))
						{
							htmltext = "30017-05.htm";
							takeItems(player, WAND_SPIRITBOUND_1, -1);
							takeItems(player, WAND_SPIRITBOUND_2, -1);
							takeItems(player, WAND_SPIRITBOUND_3, -1);
							giveItems(player, WAND_OF_ADEPT, 1);
							qs.exitQuest(false, true);
						}
						else if (hasQuestItems(player, GALLINS_OAK_WAND))
						{
							htmltext = "30017-04.htm";
						}
						break;
					}
					case ARNOLD:
					case JOHNSTONE:
					case KENYOS:
					{
						htmltext = npc.getId() + "-01.htm";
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
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		
		// Retail only binds a spirit when the killing blow lands with one of Gallint's wands.
		if ((qs == null) || !qs.isStarted() || !hasQuestItems(killer, GALLINS_OAK_WAND) || (killer.getInventory().getPaperdollItemId(Inventory.PAPERDOLL_RHAND) != GALLINS_OAK_WAND))
		{
			return;
		}
		
		final int npcId = npc.getId();
		final int wandId;
		if (npcId == SPIRIT_OF_MIRRORS_1)
		{
			wandId = WAND_SPIRITBOUND_1;
		}
		else if (npcId == SPIRIT_OF_MIRRORS_2)
		{
			wandId = WAND_SPIRITBOUND_2;
		}
		else
		{
			wandId = WAND_SPIRITBOUND_3;
		}
		
		if (hasQuestItems(killer, wandId))
		{
			return;
		}
		
		takeItems(killer, GALLINS_OAK_WAND, 1);
		giveItems(killer, wandId, 1);
		playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
		qs.setCond(2, false);
	}
}
